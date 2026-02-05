from __future__ import annotations

from pathlib import Path
from time import perf_counter

import pytest

from aoc2025.days import load_day


ROOT = Path(__file__).resolve().parents[2]
DAY_DIR = ROOT / "python" / "src" / "aoc2025" / "days"


def read_input(day: int) -> str:
    return (ROOT / "resources" / f"day{day}-input.txt").read_text(encoding="utf-8")


def assert_fast(start: float, label: str) -> None:
    elapsed = perf_counter() - start
    assert elapsed <= 10.0, f"{label} took {elapsed:.6f}s, exceeds 10.0s"


def implemented_days() -> list[int]:
    day_files = sorted(DAY_DIR.glob("day*.py"))
    return [int(path.stem[3:]) for path in day_files if path.stem[3:].isdigit()]


@pytest.mark.parametrize("day", implemented_days())
def test_day_full_input(day: int) -> None:
    module = load_day(day)
    input_text = read_input(day)
    start = perf_counter()
    module.solve_part1(input_text)
    if hasattr(module, "solve_part2"):
        module.solve_part2(input_text)
    assert_fast(start, f"day{day}")
