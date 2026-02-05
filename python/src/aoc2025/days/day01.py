from __future__ import annotations

def parse(input_text: str) -> list[tuple[str, int]]:
    moves: list[tuple[str, int]] = []
    for raw in input_text.splitlines():
        line = raw.strip()
        if not line:
            continue
        direction = line[0]
        if direction not in {"L", "R"}:
            raise ValueError(f"invalid direction: {direction}")
        moves.append((direction, int(line[1:])))
    return moves


def _next_pos(pos: int, direction: str, distance: int) -> int:
    delta = -distance if direction == "L" else distance
    return (pos + delta) % 100


def solve_part1(input_text: str) -> int:
    pos = 50
    hits = 0
    for direction, distance in parse(input_text):
        pos = _next_pos(pos, direction, distance)
        if pos == 0:
            hits += 1
    return hits


def solve_part2(input_text: str) -> int:
    pos = 50
    hits = 0
    for direction, distance in parse(input_text):
        if direction == "L":
            k = pos % 100
        else:
            k = (100 - pos) % 100

        first = 100 if k == 0 else k
        if distance >= first:
            hits += 1 + (distance - first) // 100

        pos = _next_pos(pos, direction, distance)
    return hits
