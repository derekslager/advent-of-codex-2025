from __future__ import annotations

from aoc2025.days import day01


SAMPLE = """\
L68
L30
R48
L5
R60
L55
L1
L99
R14
L82
"""


def test_part1_sample() -> None:
    assert day01.solve_part1(SAMPLE) == 3


def test_part2_sample() -> None:
    assert day01.solve_part2(SAMPLE) == 6


def test_part2_large_rotation() -> None:
    assert day01.solve_part2("R1000\n") == 10
