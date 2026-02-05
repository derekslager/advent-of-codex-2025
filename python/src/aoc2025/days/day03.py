from __future__ import annotations


def best_number(line: str, keep_digits: int) -> int:
    digits = [ord(ch) - ord("0") for ch in line.strip() if ch.isdigit()]
    if not digits:
        return 0

    if keep_digits >= len(digits):
        value = 0
        for digit in digits:
            value = value * 10 + digit
        return value

    remove = len(digits) - keep_digits
    stack: list[int] = []

    for digit in digits:
        while remove > 0 and stack and stack[-1] < digit:
            stack.pop()
            remove -= 1
        stack.append(digit)

    if len(stack) > keep_digits:
        stack = stack[:keep_digits]

    value = 0
    for digit in stack:
        value = value * 10 + digit
    return value


def solve_part1(input_text: str) -> int:
    return sum(best_number(line, 2) for line in input_text.splitlines() if line.strip())


def solve_part2(input_text: str) -> int:
    return sum(best_number(line, 12) for line in input_text.splitlines() if line.strip())
