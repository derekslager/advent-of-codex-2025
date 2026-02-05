from __future__ import annotations

from functools import lru_cache


Shape = tuple[tuple[int, int], ...]
Region = tuple[int, int, tuple[int, ...]]


def parse_input(input_text: str) -> tuple[list[Shape], list[Region]]:
    lines = [line.strip() for line in input_text.splitlines()]
    idx = 0

    shapes: list[Shape] = []
    while idx < len(lines):
        line = lines[idx]
        if not line:
            idx += 1
            continue
        if "x" in line:
            break
        if line.endswith(":"):
            idx += 1
            cells: list[tuple[int, int]] = []
            for y in range(3):
                if idx >= len(lines):
                    break
                row = lines[idx]
                for x, ch in enumerate(row):
                    if ch == "#":
                        cells.append((x, y))
                idx += 1
            shapes.append(tuple(cells))
        else:
            idx += 1

    regions: list[Region] = []
    while idx < len(lines):
        line = lines[idx]
        idx += 1
        if not line:
            continue
        size, counts_text = (line.split(":", 1) + [""])[:2]
        width_str, height_str = size.split("x", 1)
        counts = tuple(int(token) for token in counts_text.split())
        regions.append((int(width_str), int(height_str), counts))

    return shapes, regions


def rotate_cells(cells: Shape) -> Shape:
    return tuple((2 - y, x) for x, y in cells)


def flip_cells(cells: Shape) -> Shape:
    return tuple((2 - x, y) for x, y in cells)


def normalize(cells: Shape) -> Shape:
    if not cells:
        return ()
    min_x = min(x for x, _ in cells)
    min_y = min(y for _, y in cells)
    return tuple(sorted((x - min_x, y - min_y) for x, y in cells))


@lru_cache(maxsize=None)
def variants(shape: Shape) -> tuple[Shape, ...]:
    seen: set[Shape] = set()
    current = shape
    for _ in range(4):
        seen.add(normalize(current))
        seen.add(normalize(flip_cells(current)))
        current = rotate_cells(current)
    return tuple(seen)


def build_placements(shape: Shape, width: int, height: int) -> list[int]:
    masks: set[int] = set()

    for variant in variants(shape):
        if not variant:
            continue
        max_x = max(x for x, _ in variant)
        max_y = max(y for _, y in variant)
        if max_x + 1 > width or max_y + 1 > height:
            continue

        for y in range(height - max_y):
            for x in range(width - max_x):
                mask = 0
                for dx, dy in variant:
                    bit = (y + dy) * width + (x + dx)
                    mask |= 1 << bit
                masks.add(mask)

    return sorted(masks)


def can_fit_exact(width: int, height: int, shapes: list[Shape], counts: tuple[int, ...]) -> bool:
    if width * height > 64:
        return False

    pieces: list[int] = []
    for shape_index, count in enumerate(counts):
        pieces.extend([shape_index] * count)

    if not pieces:
        return True
    if len(pieces) > 12:
        return False

    placements = [build_placements(shape, width, height) for shape in shapes]
    pieces.sort(key=lambda idx: len(placements[idx]))

    memo: dict[tuple[int, int], bool] = {}

    def dfs(piece_idx: int, occupied: int) -> bool:
        key = (piece_idx, occupied)
        if key in memo:
            return memo[key]
        if piece_idx == len(pieces):
            return True

        shape_idx = pieces[piece_idx]
        for mask in placements[shape_idx]:
            if occupied & mask:
                continue
            if dfs(piece_idx + 1, occupied | mask):
                memo[key] = True
                return True

        memo[key] = False
        return False

    return dfs(0, 0)


def solve_part1(input_text: str) -> int:
    shapes, regions = parse_input(input_text)
    valid = 0

    shape_areas = [len(shape) for shape in shapes]

    for width, height, counts in regions:
        total_area = sum(shape_areas[i] * count for i, count in enumerate(counts))
        if width * height <= 64 and sum(counts) <= 12:
            fits = can_fit_exact(width, height, shapes, counts)
        else:
            fits = total_area <= width * height
        if fits:
            valid += 1

    return valid
