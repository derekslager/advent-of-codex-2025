from __future__ import annotations

from collections import deque


def parse_grid(input_text: str) -> list[list[bool]]:
    return [[ch == "@" for ch in line.strip()] for line in input_text.splitlines() if line.strip()]


def neighbor_counts(grid: list[list[bool]]) -> list[list[int]]:
    rows = len(grid)
    cols = len(grid[0]) if rows else 0
    counts = [[0] * cols for _ in range(rows)]
    deltas = [(-1, -1), (-1, 0), (-1, 1), (0, -1), (0, 1), (1, -1), (1, 0), (1, 1)]

    for row in range(rows):
        for col in range(cols):
            if not grid[row][col]:
                continue
            count = 0
            for dr, dc in deltas:
                nr = row + dr
                nc = col + dc
                if 0 <= nr < rows and 0 <= nc < cols and grid[nr][nc]:
                    count += 1
            counts[row][col] = count

    return counts


def solve_part1(input_text: str) -> int:
    grid = parse_grid(input_text)
    counts = neighbor_counts(grid)
    accessible = 0
    for row in range(len(grid)):
        for col in range(len(grid[row])):
            if grid[row][col] and counts[row][col] < 4:
                accessible += 1
    return accessible


def solve_part2(input_text: str) -> int:
    grid = parse_grid(input_text)
    rows = len(grid)
    cols = len(grid[0]) if rows else 0
    counts = neighbor_counts(grid)

    deltas = [(-1, -1), (-1, 0), (-1, 1), (0, -1), (0, 1), (1, -1), (1, 0), (1, 1)]
    queue: deque[tuple[int, int]] = deque()

    for row in range(rows):
        for col in range(cols):
            if grid[row][col] and counts[row][col] < 4:
                queue.append((row, col))

    removed = 0
    while queue:
        row, col = queue.popleft()
        if not grid[row][col] or counts[row][col] >= 4:
            continue

        grid[row][col] = False
        removed += 1

        for dr, dc in deltas:
            nr = row + dr
            nc = col + dc
            if 0 <= nr < rows and 0 <= nc < cols and grid[nr][nc]:
                counts[nr][nc] = max(counts[nr][nc] - 1, 0)
                if counts[nr][nc] < 4:
                    queue.append((nr, nc))

    return removed
