from __future__ import annotations

from pathlib import Path
from time import perf_counter

from aoc2025.days import day01, day02


ROOT = Path(__file__).resolve().parents[2]


def read_input(day: int) -> str:
    return (ROOT / "resources" / f"day{day}-input.txt").read_text(encoding="utf-8")


def assert_fast(start: float, label: str) -> None:
    elapsed = perf_counter() - start
    assert elapsed <= 2.0, f"{label} took {elapsed:.6f}s, exceeds 2.0s"


def test_day1_full_input() -> None:
    input_text = read_input(1)
    start = perf_counter()
    day01.solve_part1(input_text)
    day01.solve_part2(input_text)
    assert_fast(start, "day1")


def test_day2_full_input() -> None:
    input_text = read_input(2)
    start = perf_counter()
    day02.solve_part1(input_text)
    day02.solve_part2(input_text)
    assert_fast(start, "day2")
