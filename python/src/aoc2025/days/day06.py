from __future__ import annotations


def to_grid(input_text: str) -> list[list[str]]:
    lines = [line for line in input_text.splitlines() if line.strip()]
    width = max((len(line) for line in lines), default=0)
    return [list(line.ljust(width, " ")) for line in lines]


def segments(grid: list[list[str]]) -> list[tuple[int, int]]:
    rows = len(grid)
    if rows == 0:
        return []
    cols = len(grid[0])
    result: list[tuple[int, int]] = []
    col = 0

    while col < cols:
        if all(grid[row][col] == " " for row in range(rows)):
            col += 1
            continue

        start = col
        while col < cols and any(grid[row][col] != " " for row in range(rows)):
            col += 1
        end = col - 1
        result.append((start, end))

    return result


def op_for_segment(grid: list[list[str]], start: int, end: int) -> str:
    op_row = len(grid) - 1
    for col in range(start, end + 1):
        ch = grid[op_row][col]
        if ch != " ":
            return ch
    raise ValueError("missing operator")


def value_part1(grid: list[list[str]], start: int, end: int) -> int:
    op = op_for_segment(grid, start, end)
    nums: list[int] = []

    for row in range(len(grid) - 1):
        num = 0
        has_digit = False
        for col in range(start, end + 1):
            ch = grid[row][col]
            if ch.isdigit():
                num = num * 10 + int(ch)
                has_digit = True
        if has_digit:
            nums.append(num)

    if op == "+":
        return sum(nums)
    if op == "*":
        result = 1
        for value in nums:
            result *= value
        return result
    raise ValueError(f"invalid operator: {op}")


def value_part2(grid: list[list[str]], start: int, end: int) -> int:
    op = op_for_segment(grid, start, end)
    nums: list[int] = []

    for col in range(end, start - 1, -1):
        num = 0
        has_digit = False
        for row in range(len(grid) - 1):
            ch = grid[row][col]
            if ch.isdigit():
                num = num * 10 + int(ch)
                has_digit = True
        if has_digit:
            nums.append(num)

    if op == "+":
        return sum(nums)
    if op == "*":
        result = 1
        for value in nums:
            result *= value
        return result
    raise ValueError(f"invalid operator: {op}")


def solve_part1(input_text: str) -> int:
    grid = to_grid(input_text)
    return sum(value_part1(grid, start, end) for start, end in segments(grid))


def solve_part2(input_text: str) -> int:
    grid = to_grid(input_text)
    return sum(value_part2(grid, start, end) for start, end in segments(grid))
