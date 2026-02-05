from __future__ import annotations

import argparse
from pathlib import Path
from time import perf_counter

from aoc2025.days import load_day


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser()
    parser.add_argument("-d", "--day", required=True, type=int)
    parser.add_argument("-i", "--input", type=Path)
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    input_path = args.input or Path(f"../resources/day{args.day}-input.txt")
    puzzle_input = input_path.read_text(encoding="utf-8")

    module = load_day(args.day)

    start = perf_counter()
    part1 = module.solve_part1(puzzle_input)
    dur1 = perf_counter() - start

    print(f"Part 1: {part1} ({dur1:.6f}s)")

    if hasattr(module, "solve_part2"):
        start = perf_counter()
        part2 = module.solve_part2(puzzle_input)
        dur2 = perf_counter() - start
        print(f"Part 2: {part2} ({dur2:.6f}s)")
    else:
        print("Part 2: N/A")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
