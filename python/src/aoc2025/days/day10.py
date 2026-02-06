from __future__ import annotations

from dataclasses import dataclass
from math import gcd, lcm


@dataclass(frozen=True)
class Frac:
    num: int
    den: int

    @staticmethod
    def new(num: int, den: int) -> "Frac":
        if num == 0:
            return Frac(0, 1)
        if den < 0:
            num = -num
            den = -den
        g = gcd(abs(num), den)
        return Frac(num // g, den // g)

    @staticmethod
    def from_int(value: int) -> "Frac":
        return Frac(value, 1)

    def is_zero(self) -> bool:
        return self.num == 0

    def is_integer(self) -> bool:
        return self.den == 1 or self.num % self.den == 0

    def to_int(self) -> int:
        return self.num // self.den

    def __add__(self, other: "Frac") -> "Frac":
        return Frac.new(self.num * other.den + other.num * self.den, self.den * other.den)

    def __sub__(self, other: "Frac") -> "Frac":
        return Frac.new(self.num * other.den - other.num * self.den, self.den * other.den)

    def __mul__(self, other: "Frac") -> "Frac":
        return Frac.new(self.num * other.num, self.den * other.den)

    def __truediv__(self, other: "Frac") -> "Frac":
        return Frac.new(self.num * other.den, self.den * other.num)


def parse_line(line: str) -> tuple[str, list[list[int]], list[int]]:
    text = line.strip()
    left_bracket = text.index("[")
    right_bracket = text.index("]")
    lights = text[left_bracket + 1 : right_bracket]

    left_brace = text.index("{")
    right_brace = text.index("}")
    jolts = [int(token.strip()) for token in text[left_brace + 1 : right_brace].split(",") if token.strip()]

    buttons: list[list[int]] = []
    idx = right_bracket + 1
    while idx < left_brace:
        start = text.find("(", idx, left_brace)
        if start == -1:
            break
        end = text.find(")", start, left_brace)
        content = text[start + 1 : end]
        if content.strip():
            buttons.append([int(token.strip()) for token in content.split(",")])
        else:
            buttons.append([])
        idx = end + 1

    return lights, buttons, jolts


def min_presses_lights(lights: str, buttons: list[list[int]]) -> int:
    target = 0
    for i, ch in enumerate(lights):
        if ch == "#":
            target |= 1 << i

    masks: list[int] = []
    for button in buttons:
        mask = 0
        for index in button:
            mask |= 1 << index
        masks.append(mask)

    best = 1 << 60
    n = len(masks)

    for subset in range(1 << n):
        value = 0
        count = 0
        for i in range(n):
            if (subset >> i) & 1:
                value ^= masks[i]
                count += 1
        if value == target and count < best:
            best = count

    return best


def min_presses_jolts(buttons: list[list[int]], targets: list[int]) -> int:
    rows = len(targets)
    cols = len(buttons)

    matrix: list[list[Frac]] = [[Frac.from_int(0) for _ in range(cols)] for _ in range(rows)]
    for col, button in enumerate(buttons):
        for idx in button:
            matrix[idx][col] = Frac.from_int(1)
    b: list[Frac] = [Frac.from_int(value) for value in targets]

    pivot_cols: list[int | None] = [None] * rows
    row = 0
    for col in range(cols):
        if row >= rows:
            break

        pivot = None
        for r in range(row, rows):
            if not matrix[r][col].is_zero():
                pivot = r
                break
        if pivot is None:
            continue

        if pivot != row:
            matrix[pivot], matrix[row] = matrix[row], matrix[pivot]
            b[pivot], b[row] = b[row], b[pivot]

        pivot_value = matrix[row][col]
        for c in range(col, cols):
            matrix[row][c] = matrix[row][c] / pivot_value
        b[row] = b[row] / pivot_value

        for r in range(rows):
            if r == row or matrix[r][col].is_zero():
                continue
            factor = matrix[r][col]
            for c in range(col, cols):
                matrix[r][c] = matrix[r][c] - factor * matrix[row][c]
            b[r] = b[r] - factor * b[row]

        pivot_cols[row] = col
        row += 1

    for r in range(rows):
        if all(value.is_zero() for value in matrix[r]) and not b[r].is_zero():
            return 0

    is_pivot = [False] * cols
    for col in pivot_cols:
        if col is not None:
            is_pivot[col] = True

    free_cols = [col for col in range(cols) if not is_pivot[col]]

    pivot_exprs: list[tuple[int, int, list[tuple[int, int]]]] = []
    for r, pcol in enumerate(pivot_cols):
        if pcol is None:
            continue
        den = b[r].den
        coeffs_frac: list[tuple[int, Frac]] = []
        for free_idx, free_col in enumerate(free_cols):
            coeff = matrix[r][free_col]
            if not coeff.is_zero():
                den = lcm(den, coeff.den)
                coeffs_frac.append((free_idx, coeff))

        base_num = b[r].num * (den // b[r].den)
        coeffs: list[tuple[int, int]] = []
        for free_idx, coeff in coeffs_frac:
            coeffs.append((free_idx, coeff.num * (den // coeff.den)))
        pivot_exprs.append((base_num, den, coeffs))

    bounds = [0] * cols
    sum_targets = sum(targets)
    for i, button in enumerate(buttons):
        if not button:
            continue
        max_val = min(targets[idx] for idx in button)
        bounds[i] = min(max_val, sum_targets)

    best = sum_targets
    free_vals = [0] * len(free_cols)

    def search(idx: int, sum_so_far: int) -> None:
        nonlocal best

        if idx == len(free_cols):
            total = sum_so_far
            for base_num, den, coeffs in pivot_exprs:
                value_num = base_num
                for free_idx, coeff_num in coeffs:
                    value_num -= coeff_num * free_vals[free_idx]
                if value_num < 0:
                    return
                if value_num % den != 0:
                    return
                int_value = value_num // den
                total += int_value
                if total >= best:
                    return
            best = total
            return

        col = free_cols[idx]
        bound = bounds[col]
        for value in range(bound + 1):
            new_sum = sum_so_far + value
            if new_sum >= best:
                break
            free_vals[idx] = value
            search(idx + 1, new_sum)

    search(0, 0)
    return best


def solve_part1(input_text: str) -> int:
    total = 0
    for line in input_text.splitlines():
        if not line.strip():
            continue
        lights, buttons, _jolts = parse_line(line)
        total += min_presses_lights(lights, buttons)
    return total


def solve_part2(input_text: str) -> int:
    total = 0
    for line in input_text.splitlines():
        if not line.strip():
            continue
        _lights, buttons, jolts = parse_line(line)
        total += min_presses_jolts(buttons, jolts)
    return total
