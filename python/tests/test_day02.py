from __future__ import annotations

from aoc2025.days import day02


SAMPLE = """\
11-22,95-115,998-1012,1188511880-1188511890,222220-222224,
1698522-1698528,446443-446449,38593856-38593862,565653-565659,
824824821-824824827,2121212118-2121212124
"""


def test_part1_sample() -> None:
    assert day02.solve_part1(SAMPLE) == 1227775554


def test_part2_sample() -> None:
    assert day02.solve_part2(SAMPLE) == 4174379265
