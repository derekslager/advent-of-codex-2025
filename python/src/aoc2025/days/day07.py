from __future__ import annotations

from collections import deque


def parse_grid(input_text: str) -> tuple[list[list[str]], int, int]:
    lines = [line for line in input_text.splitlines() if line.strip()]
    width = max((len(line) for line in lines), default=0)

    grid: list[list[str]] = []
    start_row = 0
    start_col = 0

    for row, line in enumerate(lines):
        row_chars = list(line)
        if "S" in row_chars:
            start_col = row_chars.index("S")
            start_row = row
        if len(row_chars) < width:
            row_chars.extend([" "] * (width - len(row_chars)))
        grid.append(row_chars)

    return grid, start_row, start_col


def solve_part1(input_text: str) -> int:
    grid, start_row, start_col = parse_grid(input_text)
    if not grid:
        return 0

    rows = len(grid)
    cols = len(grid[0])
    splits = 0
    positions = {start_col}

    for row in range(start_row + 1, rows):
        if not positions:
            break

        queue: deque[int] = deque(positions)
        seen: set[int] = set()
        next_positions: set[int] = set()

        while queue:
            col = queue.popleft()
            if col >= cols or col in seen:
                continue

            seen.add(col)
            cell = grid[row][col]
            if cell == "^":
                splits += 1
                if col > 0:
                    queue.append(col - 1)
                if col + 1 < cols:
                    queue.append(col + 1)
            else:
                next_positions.add(col)

        positions = next_positions

    return splits


def process_row(
    grid: list[list[str]], row: int, counts_in: dict[int, int], total_exits: list[int]
) -> dict[int, int]:
    cols = len(grid[0])
    pending = dict(counts_in)
    queue: deque[int] = deque(pending.keys())
    next_counts: dict[int, int] = {}

    while queue:
        col = queue.popleft()
        count = pending.pop(col, None)
        if count is None or col >= cols:
            continue

        cell = grid[row][col]
        if cell == "^":
            for dest in (col - 1, col + 1):
                if dest < 0 or dest >= cols:
                    total_exits[0] += count
                else:
                    if dest not in pending:
                        pending[dest] = 0
                        queue.append(dest)
                    pending[dest] += count
        else:
            next_counts[col] = next_counts.get(col, 0) + count

    return next_counts


def solve_part2(input_text: str) -> int:
    grid, start_row, start_col = parse_grid(input_text)
    if not grid:
        return 0

    rows = len(grid)
    counts: dict[int, int] = {start_col: 1}
    total_exits = [0]

    for row in range(start_row + 1, rows):
        if not counts:
            break
        counts = process_row(grid, row, counts, total_exits)

    total_exits[0] += sum(counts.values())
    return total_exits[0]
