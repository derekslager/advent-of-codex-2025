from __future__ import annotations

from bisect import bisect_left, bisect_right


def parse_ranges(input_text: str) -> list[tuple[int, int]]:
    ranges: list[tuple[int, int]] = []
    for token in input_text.replace(",", " ").split():
        left, right = token.split("-", 1)
        a = int(left)
        b = int(right)
        ranges.append((a, b) if a <= b else (b, a))
    return ranges


def max_digits(ranges: list[tuple[int, int]]) -> int:
    max_value = 0
    for a, b in ranges:
        max_value = max(max_value, a, b)
    return max(len(str(max_value)), 1)


def build_repeated_numbers(max_digit_count: int, exact_reps: int | None) -> list[int]:
    pow10 = [1]
    for _ in range(max_digit_count):
        pow10.append(pow10[-1] * 10)

    values: set[int] = set()
    for digit_len in range(1, max_digit_count + 1):
        min_reps = 2
        max_reps = max_digit_count // digit_len
        if max_reps < min_reps:
            continue

        if exact_reps is None:
            reps = range(min_reps, max_reps + 1)
        else:
            if not (min_reps <= exact_reps <= max_reps):
                continue
            reps = range(exact_reps, exact_reps + 1)

        start = pow10[digit_len - 1]
        end = pow10[digit_len] - 1
        block = pow10[digit_len]

        for pattern in range(start, end + 1):
            for rep in reps:
                number = 0
                for _ in range(rep):
                    number = number * block + pattern
                values.add(number)

    return sorted(values)


def sum_for_ranges(values: list[int], ranges: list[tuple[int, int]]) -> int:
    prefix: list[int] = [0]
    for value in values:
        prefix.append(prefix[-1] + value)

    total = 0
    for left, right in ranges:
        lo = bisect_left(values, left)
        hi = bisect_right(values, right)
        total += prefix[hi] - prefix[lo]
    return total


def solve_part1(input_text: str) -> int:
    ranges = parse_ranges(input_text)
    digits = max_digits(ranges)
    values = build_repeated_numbers(digits, exact_reps=2)
    return sum_for_ranges(values, ranges)


def solve_part2(input_text: str) -> int:
    ranges = parse_ranges(input_text)
    digits = max_digits(ranges)
    values = build_repeated_numbers(digits, exact_reps=None)
    return sum_for_ranges(values, ranges)
