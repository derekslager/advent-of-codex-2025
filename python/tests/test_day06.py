from __future__ import annotations

from aoc2025.days import day06


SAMPLE = """\
123 328  51 64
 45 64  387 23
  6 98  215 314
*   +   *   +
"""


def test_part1_sample() -> None:
    assert day06.solve_part1(SAMPLE) == 4277556


def test_part2_sample() -> None:
    assert day06.solve_part2(SAMPLE) == 3263827
