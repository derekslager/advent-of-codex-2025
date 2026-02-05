from __future__ import annotations

from aoc2025.days import day09


SAMPLE = """\
7,1
11,1
11,7
9,7
9,5
2,5
2,3
7,3
"""


def test_part1_sample() -> None:
    assert day09.solve_part1(SAMPLE) == 50


def test_part2_sample() -> None:
    assert day09.solve_part2(SAMPLE) == 24
