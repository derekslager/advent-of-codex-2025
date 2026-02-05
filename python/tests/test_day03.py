from __future__ import annotations

from aoc2025.days import day03


SAMPLE = """\
987654321111111
811111111111119
234234234234278
818181911112111
"""


def test_part1_sample() -> None:
    assert day03.solve_part1(SAMPLE) == 357


def test_part2_sample() -> None:
    assert day03.solve_part2(SAMPLE) == 3121910778619
