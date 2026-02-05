from __future__ import annotations

from aoc2025.days import day11


SAMPLE1 = """\
aaa: you hhh
you: bbb ccc
bbb: ddd eee
ccc: ddd eee fff
ddd: ggg
eee: out
fff: out
ggg: out
hhh: ccc fff iii
iii: out
"""

SAMPLE2 = """\
svr: aaa bbb
aaa: fft
fft: ccc
bbb: tty
tty: ccc
ccc: ddd eee
ddd: hub
hub: fff
eee: dac
dac: fff
fff: ggg hhh
ggg: out
hhh: out
"""


def test_part1_sample() -> None:
    assert day11.solve_part1(SAMPLE1) == 5


def test_part2_sample() -> None:
    assert day11.solve_part2(SAMPLE2) == 2
