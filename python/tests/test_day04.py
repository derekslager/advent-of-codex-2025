from __future__ import annotations

from aoc2025.days import day04


SAMPLE = """\
..@@.@@@@.
@@@.@.@.@@
@@@@@.@.@@
@.@@@@..@.
@@.@@@@.@@
.@@@@@@@.@
.@.@.@.@@@
@.@@@.@@@@
.@@@@@@@@.
@.@.@@@.@.
"""


def test_part1_sample() -> None:
    assert day04.solve_part1(SAMPLE) == 13


def test_part2_sample() -> None:
    assert day04.solve_part2(SAMPLE) == 43
