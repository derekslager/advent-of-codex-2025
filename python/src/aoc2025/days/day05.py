from __future__ import annotations


def parse_input(input_text: str) -> tuple[list[tuple[int, int]], list[int]]:
    ranges: list[tuple[int, int]] = []
    ids: list[int] = []
    in_ranges = True

    for raw_line in input_text.splitlines():
        line = raw_line.strip()
        if not line:
            in_ranges = False
            continue

        if in_ranges:
            left, right = line.split("-", 1)
            start = int(left)
            end = int(right)
            ranges.append((start, end) if start <= end else (end, start))
        else:
            ids.append(int(line))

    return ranges, ids


def merge_ranges(ranges: list[tuple[int, int]]) -> list[tuple[int, int]]:
    if not ranges:
        return []

    sorted_ranges = sorted(ranges)
    merged = [sorted_ranges[0]]

    for start, end in sorted_ranges[1:]:
        cur_start, cur_end = merged[-1]
        if start <= cur_end + 1:
            merged[-1] = (cur_start, max(cur_end, end))
        else:
            merged.append((start, end))

    return merged


def is_fresh(merged_ranges: list[tuple[int, int]], value: int) -> bool:
    lo = 0
    hi = len(merged_ranges)

    while lo < hi:
        mid = (lo + hi) // 2
        start, end = merged_ranges[mid]
        if value < start:
            hi = mid
        elif value > end:
            lo = mid + 1
        else:
            return True

    return False


def solve_part1(input_text: str) -> int:
    ranges, ids = parse_input(input_text)
    merged = merge_ranges(ranges)
    return sum(1 for value in ids if is_fresh(merged, value))


def solve_part2(input_text: str) -> int:
    ranges, _ids = parse_input(input_text)
    merged = merge_ranges(ranges)
    return sum(end - start + 1 for start, end in merged)
