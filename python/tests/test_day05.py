from __future__ import annotations

from aoc2025.days import day05


SAMPLE = """\
3-5
10-14
16-20
12-18

1
5
8
11
17
32
"""


def test_part1_sample() -> None:
    assert day05.solve_part1(SAMPLE) == 3


def test_part2_sample() -> None:
    assert day05.solve_part2(SAMPLE) == 14
