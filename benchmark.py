#!/usr/bin/env python3
from __future__ import annotations

import argparse
import pathlib
import re
import statistics
import subprocess
import sys
import time
from dataclasses import dataclass
from typing import TextIO
from typing import Callable, Iterable

ROOT = pathlib.Path(__file__).resolve().parent
CLOJURE_BENCH_CLASSPATH: str | None = None


@dataclass(frozen=True)
class FileMetrics:
    path: pathlib.Path
    day: int
    total_lines: int
    non_empty_lines: int
    tokens: int


@dataclass(frozen=True)
class DayRuntime:
    day: int
    runs_ms: list[float]
    error: str | None = None

    @property
    def ok(self) -> bool:
        return self.error is None

    @property
    def mean_ms(self) -> float:
        return statistics.mean(self.runs_ms)


@dataclass(frozen=True)
class LanguageSpec:
    name: str
    root: pathlib.Path
    source_glob: str
    day_parser: Callable[[pathlib.Path], int | None]
    prepare: Callable[[pathlib.Path], tuple[bool, str | None]]
    run_cmd: Callable[[int], list[str]]


def log_progress(message: str) -> None:
    print(f"[progress] {message}", file=sys.stderr, flush=True)


def parse_rust_day(path: pathlib.Path) -> int | None:
    m = re.fullmatch(r"day(\d+)\.rs", path.name)
    return int(m.group(1)) if m else None


def parse_day(path: pathlib.Path, extension: str) -> int | None:
    m = re.fullmatch(rf"day(\d+)\.{re.escape(extension)}", path.name)
    return int(m.group(1)) if m else None


def parse_clojure_day(path: pathlib.Path) -> int | None:
    m = re.fullmatch(r"day(\d{2})\.clj", path.name)
    return int(m.group(1)) if m else None


def maybe_count_tokens_tiktoken(text: str) -> int | None:
    try:
        import tiktoken  # type: ignore

        enc = tiktoken.get_encoding("cl100k_base")
        return len(enc.encode(text))
    except Exception:
        return None


def fallback_token_count(text: str) -> int:
    # Deterministic approximation when tiktoken is unavailable.
    return len(re.findall(r"\w+|[^\s\w]", text, flags=re.UNICODE))


def build_token_counter() -> tuple[str, Callable[[str], int]]:
    probe = maybe_count_tokens_tiktoken("probe")
    if probe is not None:
        return "tiktoken(cl100k_base)", lambda text: maybe_count_tokens_tiktoken(text) or 0
    return "regex-fallback", fallback_token_count


TOKENIZER_NAME, TOKEN_COUNTER = build_token_counter()


def count_tokens(text: str) -> int:
    return TOKEN_COUNTER(text)


def count_lines(text: str) -> tuple[int, int]:
    lines = text.splitlines()
    total = len(lines)
    non_empty = sum(1 for line in lines if line.strip())
    return total, non_empty


def gather_file_metrics(spec: LanguageSpec) -> list[FileMetrics]:
    files = sorted(spec.root.glob(spec.source_glob))
    rows: list[FileMetrics] = []
    for f in files:
        day = spec.day_parser(f)
        if day is None:
            continue
        text = f.read_text(encoding="utf-8")
        total, non_empty = count_lines(text)
        rows.append(
            FileMetrics(
                path=f,
                day=day,
                total_lines=total,
                non_empty_lines=non_empty,
                tokens=count_tokens(text),
            )
        )
    return sorted(rows, key=lambda r: r.day)


def run_subprocess(cmd: list[str], cwd: pathlib.Path) -> tuple[int, str, str, float]:
    start = time.perf_counter()
    proc = subprocess.run(
        cmd,
        cwd=str(cwd),
        text=True,
        capture_output=True,
        check=False,
    )
    elapsed_ms = (time.perf_counter() - start) * 1000
    return proc.returncode, proc.stdout, proc.stderr, elapsed_ms


def prepare_rust(cwd: pathlib.Path) -> tuple[bool, str | None]:
    cmd = ["cargo", "build", "--release"]
    rc, _out, err, _ms = run_subprocess(cmd, cwd)
    if rc != 0:
        return False, (err.strip() or "cargo build --release failed")
    return True, None


def prepare_cpp(cwd: pathlib.Path) -> tuple[bool, str | None]:
    configure_cmd = ["cmake", "-S", ".", "-B", "build", "-DCMAKE_BUILD_TYPE=Release"]
    rc, _out, err, _ms = run_subprocess(configure_cmd, cwd)
    if rc != 0:
        return False, (err.strip() or "cmake configure failed")

    build_cmd = ["cmake", "--build", "build"]
    rc, _out, err, _ms = run_subprocess(build_cmd, cwd)
    if rc != 0:
        return False, (err.strip() or "cmake --build failed")
    return True, None


def prepare_noop(_cwd: pathlib.Path) -> tuple[bool, str | None]:
    return True, None


def prepare_clojure(cwd: pathlib.Path) -> tuple[bool, str | None]:
    global CLOJURE_BENCH_CLASSPATH

    rc, out, err, _ms = run_subprocess(["clojure", "-Spath"], cwd)
    if rc != 0:
        return False, (err.strip() or "clojure -Spath failed")

    classpath = out.strip()
    if not classpath:
        return False, "clojure -Spath returned empty classpath"

    CLOJURE_BENCH_CLASSPATH = classpath
    return True, None


def clojure_run_cmd(day: int) -> list[str]:
    if CLOJURE_BENCH_CLASSPATH:
        return [
            "java",
            "-cp",
            CLOJURE_BENCH_CLASSPATH,
            "clojure.main",
            "-m",
            f"aoc2025.day{day:02d}",
            f"../resources/day{day}-input.txt",
        ]
    return ["clojure", "-M", "-m", f"aoc2025.day{day:02d}", f"../resources/day{day}-input.txt"]


def _safe_close(handle: TextIO | None) -> None:
    if handle is None:
        return
    try:
        handle.close()
    except Exception:
        pass


def run_clojure_persistent(
    spec: LanguageSpec,
    days: list[int],
    repeats: int,
) -> tuple[list[DayRuntime], str | None]:
    if not CLOJURE_BENCH_CLASSPATH:
        return [], "clojure classpath not prepared"

    cmd = [
        "java",
        "-cp",
        CLOJURE_BENCH_CLASSPATH,
        "clojure.main",
        "-m",
        "aoc2025.bench-worker",
    ]

    proc = subprocess.Popen(
        cmd,
        cwd=str(spec.root),
        text=True,
        stdin=subprocess.PIPE,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        bufsize=1,
    )

    assert proc.stdout is not None
    assert proc.stdin is not None
    assert proc.stderr is not None

    try:
        ready = proc.stdout.readline().strip()
        if ready != "READY":
            err = proc.stderr.read().strip()
            proc.kill()
            return [], (err or f"bench worker failed to start (got {ready!r})")

        results: list[DayRuntime] = []
        for idx, day in enumerate(days, start=1):
            log_progress(f"{spec.name}: benchmarking day {day} ({idx}/{len(days)})")
            times: list[float] = []
            error: str | None = None

            for _ in range(repeats):
                start = time.perf_counter()
                proc.stdin.write(f"{day}\n")
                proc.stdin.flush()

                response = proc.stdout.readline()
                elapsed_ms = (time.perf_counter() - start) * 1000
                if response == "":
                    stderr_tail = proc.stderr.read().strip()
                    error = stderr_tail or "bench worker exited unexpectedly"
                    break

                line = response.strip()
                if line != "OK":
                    error = line[4:] if line.startswith("ERR ") else f"invalid worker response: {line}"
                    break

                times.append(elapsed_ms)

            if error is not None:
                log_progress(f"{spec.name}: day {day} failed ({error})")
                results.append(DayRuntime(day=day, runs_ms=[], error=error))
            else:
                log_progress(f"{spec.name}: day {day} done (mean {statistics.mean(times):.3f} ms)")
                results.append(DayRuntime(day=day, runs_ms=times))

        proc.stdin.write("QUIT\n")
        proc.stdin.flush()
        _ = proc.stdout.readline()
        proc.wait(timeout=5)
        return results, None
    except Exception as exc:
        proc.kill()
        return [], f"clojure bench worker error: {exc}"
    finally:
        _safe_close(proc.stdin)
        _safe_close(proc.stdout)
        _safe_close(proc.stderr)


def run_language(spec: LanguageSpec, days: Iterable[int], repeats: int) -> tuple[list[DayRuntime], str | None]:
    days = list(days)
    log_progress(f"{spec.name}: preparing runtime")
    ok, prep_error = spec.prepare(spec.root)
    if not ok:
        log_progress(f"{spec.name}: preparation failed ({prep_error})")
        return [], prep_error

    if spec.name == "clojure":
        runtimes, error = run_clojure_persistent(spec, days, repeats)
        log_progress(f"{spec.name}: benchmarking complete")
        return runtimes, error

    results: list[DayRuntime] = []
    for idx, day in enumerate(days, start=1):
        log_progress(f"{spec.name}: benchmarking day {day} ({idx}/{len(days)})")
        times: list[float] = []
        error: str | None = None
        for _ in range(repeats):
            cmd = spec.run_cmd(day)
            rc, _out, err, elapsed_ms = run_subprocess(cmd, spec.root)
            if rc != 0:
                msg = err.strip().splitlines()
                error = msg[-1] if msg else f"command failed (exit {rc})"
                break
            times.append(elapsed_ms)

        if error is not None:
            log_progress(f"{spec.name}: day {day} failed ({error})")
            results.append(DayRuntime(day=day, runs_ms=[], error=error))
        else:
            log_progress(f"{spec.name}: day {day} done (mean {statistics.mean(times):.3f} ms)")
            results.append(DayRuntime(day=day, runs_ms=times))

    log_progress(f"{spec.name}: benchmarking complete")
    return results, None


def format_ms(ms: float) -> str:
    return f"{ms:9.3f}"


def print_language_report(
    name: str,
    files: list[FileMetrics],
    runtimes: list[DayRuntime],
    prep_error: str | None,
    repeats: int,
) -> None:
    print(f"\n=== {name.upper()} ===")

    if not files:
        print("No day solution files found.")
        return

    total_lines = sum(r.total_lines for r in files)
    total_non_empty = sum(r.non_empty_lines for r in files)
    total_tokens = sum(r.tokens for r in files)

    print("\nCode metrics by day file")
    print("day  file                                 total_lines  non_empty_lines  tokens")
    for row in files:
        rel = row.path.relative_to(ROOT)
        print(
            f"{row.day:>3}  {str(rel):<35} "
            f"{row.total_lines:>11}  {row.non_empty_lines:>15}  {row.tokens:>6}"
        )
    print(
        f"TOTAL {'':<32} {total_lines:>11}  {total_non_empty:>15}  {total_tokens:>6}"
    )

    print("\nRuntime performance (wall-clock ms)")
    if prep_error:
        print(f"Preparation failed: {prep_error}")
        return

    run_headers = [f"run{i + 1}" for i in range(repeats)]
    header = "day  " + "  ".join(f"{h:>9}" for h in run_headers) + "  " + f"{'mean':>9}  status"
    print(header)
    for row in runtimes:
        if not row.ok:
            blanks = "  ".join(f"{'-':>9}" for _ in range(repeats))
            print(f"{row.day:>3}  {blanks}  {'-':>9}  ERROR: {row.error}")
            continue

        padded = (row.runs_ms + [float("nan")] * repeats)[:repeats]
        rendered = [format_ms(v) if v == v else f"{'-':>9}" for v in padded]
        print(f"{row.day:>3}  " + "  ".join(rendered) + f"  {format_ms(row.mean_ms)}  ok")

    ok_rows = [r for r in runtimes if r.ok]
    if ok_rows:
        means = [r.mean_ms for r in ok_rows]
        print(
            f"RUNTIME TOTAL={sum(means):.3f} ms | AVG/DAY={statistics.mean(means):.3f} ms "
            f"| MEDIAN/DAY={statistics.median(means):.3f} ms"
        )


def summary_row(name: str, files: list[FileMetrics], runtimes: list[DayRuntime], prep_error: str | None) -> str:
    file_count = len(files)
    lines = sum(r.non_empty_lines for r in files)
    tokens = sum(r.tokens for r in files)

    if prep_error:
        return (
            f"{name:<10} {file_count:>5} {lines:>8} {tokens:>8} "
            f"{'0':>7} {'0':>8} {'-':>10} {'-':>10} {'-':>10} prep_error"
        )

    ok_rows = [r for r in runtimes if r.ok]
    err_rows = [r for r in runtimes if not r.ok]

    if ok_rows:
        means = [r.mean_ms for r in ok_rows]
        total_ms = sum(means)
        avg_ms = statistics.mean(means)
        med_ms = statistics.median(means)
        status = f"{len(err_rows)} errors" if err_rows else "ok"
        return (
            f"{name:<10} {file_count:>5} {lines:>8} {tokens:>8} "
            f"{len(ok_rows):>7} {len(err_rows):>8} {total_ms:>10.3f} {avg_ms:>10.3f} {med_ms:>10.3f} {status}"
        )

    return (
        f"{name:<10} {file_count:>5} {lines:>8} {tokens:>8} "
        f"{'0':>7} {len(err_rows):>8} {'-':>10} {'-':>10} {'-':>10} all_failed"
    )


def build_specs() -> dict[str, LanguageSpec]:
    return {
        "python": LanguageSpec(
            name="python",
            root=ROOT / "python",
            source_glob="src/aoc2025/days/day*.py",
            day_parser=lambda path: parse_day(path, "py"),
            prepare=prepare_noop,
            run_cmd=lambda day: [sys.executable, "run.py", "--day", str(day)],
        ),
        "javascript": LanguageSpec(
            name="javascript",
            root=ROOT / "javascript",
            source_glob="src/days/day*.js",
            day_parser=lambda path: parse_day(path, "js"),
            prepare=prepare_noop,
            run_cmd=lambda day: ["node", "run.js", "--day", str(day)],
        ),
        "ruby": LanguageSpec(
            name="ruby",
            root=ROOT / "ruby",
            source_glob="lib/aoc2025/days/day*.rb",
            day_parser=lambda path: parse_day(path, "rb"),
            prepare=prepare_noop,
            run_cmd=lambda day: ["ruby", "run.rb", "--day", str(day)],
        ),
        "cpp": LanguageSpec(
            name="cpp",
            root=ROOT / "cpp",
            source_glob="src/days/day*.cpp",
            day_parser=lambda path: parse_day(path, "cpp"),
            prepare=prepare_cpp,
            run_cmd=lambda day: [str(ROOT / "cpp" / "build" / "aoc2025"), "--day", str(day)],
        ),
        "rust": LanguageSpec(
            name="rust",
            root=ROOT / "rust",
            source_glob="src/days/day*.rs",
            day_parser=parse_rust_day,
            prepare=prepare_rust,
            run_cmd=lambda day: [str((ROOT / "rust" / "target" / "release" / "rust")), "--day", str(day)],
        ),
        "clojure": LanguageSpec(
            name="clojure",
            root=ROOT / "clojure",
            source_glob="src/aoc2025/day*.clj",
            day_parser=parse_clojure_day,
            prepare=prepare_clojure,
            run_cmd=clojure_run_cmd,
        ),
    }


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Benchmark Advent of Code solutions across languages.")
    parser.add_argument(
        "--languages",
        nargs="+",
        default=list(build_specs().keys()),
        help="Languages to benchmark (default: all implemented languages)",
    )
    parser.add_argument(
        "--repeats",
        type=int,
        default=1,
        help="Number of timed runs per day and language (default: 1)",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    if args.repeats < 1:
        print("--repeats must be >= 1", file=sys.stderr)
        return 2

    specs = build_specs()
    selected: list[LanguageSpec] = []
    for name in args.languages:
        key = name.lower()
        if key not in specs:
            print(f"Unknown language: {name}", file=sys.stderr)
            return 2
        selected.append(specs[key])

    language_data: dict[str, tuple[list[FileMetrics], list[DayRuntime], str | None]] = {}

    log_progress(f"starting benchmark for {len(selected)} language(s), repeats={args.repeats}")
    for spec in selected:
        log_progress(f"{spec.name}: collecting code metrics")
        files = gather_file_metrics(spec)
        days = [r.day for r in files]
        log_progress(f"{spec.name}: found {len(files)} day file(s)")
        runtimes, prep_error = run_language(spec, days, args.repeats)
        language_data[spec.name] = (files, runtimes, prep_error)
        log_progress(f"{spec.name}: results recorded")

    print("Advent of Codex Language Benchmark")
    print(f"Runs/day: {args.repeats}")
    print(f"Tokenizer: {TOKENIZER_NAME}")

    for spec in selected:
        files, runtimes, prep_error = language_data[spec.name]
        print_language_report(spec.name, files, runtimes, prep_error, args.repeats)

    print("\n=== SUMMARY ===")
    print("language   files  loc_nonempty   tokens ok_days   errors   total_ms     avg_ms  median_ms status")
    for spec in selected:
        files, runtimes, prep_error = language_data[spec.name]
        print(summary_row(spec.name, files, runtimes, prep_error))

    log_progress("benchmark finished")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
