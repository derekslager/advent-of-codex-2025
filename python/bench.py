from __future__ import annotations

import argparse
import sys
from pathlib import Path
from statistics import mean
from time import perf_counter

sys.path.insert(0, str(Path(__file__).resolve().parent / "src"))

from aoc2025.days import load_day


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser()
    parser.add_argument("--day", type=int)
    parser.add_argument("--repeats", type=int, default=5)
    return parser.parse_args()


def run_day(day: int, repeats: int) -> tuple[float, float]:
    input_path = Path("../resources") / f"day{day}-input.txt"
    puzzle_input = input_path.read_text(encoding="utf-8")
    module = load_day(day)

    part1_runs: list[float] = []
    part2_runs: list[float] = []

    for _ in range(repeats):
        start = perf_counter()
        module.solve_part1(puzzle_input)
        part1_runs.append((perf_counter() - start) * 1000)

        if hasattr(module, "solve_part2"):
            start = perf_counter()
            module.solve_part2(puzzle_input)
            part2_runs.append((perf_counter() - start) * 1000)

    return mean(part1_runs), mean(part2_runs) if part2_runs else 0.0


def main() -> int:
    args = parse_args()
    if args.day:
        days = [args.day]
    else:
        day_files = sorted((Path(__file__).resolve().parent / "src" / "aoc2025" / "days").glob("day*.py"))
        days = [int(path.stem[3:]) for path in day_files if path.stem[3:].isdigit()]

    print("day  part1_ms  part2_ms")
    for day in days:
        p1_ms, p2_ms = run_day(day, args.repeats)
        print(f"{day:>3}  {p1_ms:>8.3f}  {p2_ms:>8.3f}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
