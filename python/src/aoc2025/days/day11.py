from __future__ import annotations


def parse_graph(input_text: str) -> tuple[list[list[int]], dict[str, int]]:
    entries: list[tuple[str, list[str]]] = []
    names: list[str] = []

    for raw_line in input_text.splitlines():
        line = raw_line.strip()
        if not line:
            continue
        left, right = (line.split(":", 1) + [""])[:2]
        name = left.strip()
        outputs = [token.strip() for token in right.split() if token.strip()]
        entries.append((name, outputs))
        names.append(name)
        names.extend(outputs)

    unique_names = sorted(set(names))
    index = {name: i for i, name in enumerate(unique_names)}

    adj = [[] for _ in unique_names]
    for name, outputs in entries:
        src = index[name]
        for out in outputs:
            adj[src].append(index[out])

    return adj, index


def count_paths(node: int, target: int, adj: list[list[int]], memo: dict[int, int]) -> int:
    if node == target:
        return 1
    if node in memo:
        return memo[node]

    total = 0
    for nxt in adj[node]:
        total += count_paths(nxt, target, adj, memo)

    memo[node] = total
    return total


def count_paths_with_flags(
    node: int,
    target: int,
    adj: list[list[int]],
    dac: int,
    fft: int,
    flags: int,
    memo: dict[tuple[int, int], int],
) -> int:
    if node == dac:
        flags |= 1
    if node == fft:
        flags |= 2

    if node == target:
        return 1 if flags == 3 else 0

    key = (node, flags)
    if key in memo:
        return memo[key]

    total = 0
    for nxt in adj[node]:
        total += count_paths_with_flags(nxt, target, adj, dac, fft, flags, memo)

    memo[key] = total
    return total


def solve_part1(input_text: str) -> int:
    adj, index = parse_graph(input_text)
    return count_paths(index["you"], index["out"], adj, {})


def solve_part2(input_text: str) -> int:
    adj, index = parse_graph(input_text)
    return count_paths_with_flags(
        index["svr"],
        index["out"],
        adj,
        index["dac"],
        index["fft"],
        0,
        {},
    )
