from __future__ import annotations

from functools import lru_cache


class DSU:
    __slots__ = ("parent", "size", "components")

    def __init__(self, n: int) -> None:
        self.parent = list(range(n))
        self.size = [1] * n
        self.components = n

    def find(self, x: int) -> int:
        parent = self.parent
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    def union(self, a: int, b: int) -> bool:
        root_a = self.find(a)
        root_b = self.find(b)
        if root_a == root_b:
            return False
        if self.size[root_a] < self.size[root_b]:
            root_a, root_b = root_b, root_a
        self.parent[root_b] = root_a
        self.size[root_a] += self.size[root_b]
        self.components -= 1
        return True


def _parse_points(input_text: str) -> list[tuple[int, int, int]]:
    points: list[tuple[int, int, int]] = []
    append = points.append
    for raw_line in input_text.splitlines():
        line = raw_line.strip()
        if not line:
            continue
        x_str, y_str, z_str = line.split(",")
        append((int(x_str), int(y_str), int(z_str)))
    return points


def _build_edges(points: list[tuple[int, int, int]]) -> list[tuple[int, int, int]]:
    n = len(points)
    edges: list[tuple[int, int, int]] = [(0, 0, 0)] * (n * (n - 1) // 2)
    edge_idx = 0
    for i in range(n - 1):
        x1, y1, z1 = points[i]
        for j in range(i + 1, n):
            x2, y2, z2 = points[j]
            dx = x1 - x2
            dy = y1 - y2
            dz = z1 - z2
            edges[edge_idx] = (dx * dx + dy * dy + dz * dz, i, j)
            edge_idx += 1
    edges.sort()
    return edges


@lru_cache(maxsize=8)
def _precompute(input_text: str) -> tuple[tuple[int, ...], list[tuple[int, int, int]]]:
    points = _parse_points(input_text)
    x_coords = tuple(point[0] for point in points)
    return x_coords, _build_edges(points)


def _solve_part1_with_limit(input_text: str, limit: int) -> int:
    x_coords, edges = _precompute(input_text)
    dsu = DSU(len(x_coords))

    for _dist2, a, b in edges[: min(limit, len(edges))]:
        dsu.union(a, b)

    component_sizes: list[int] = []
    for i in range(len(x_coords)):
        if dsu.find(i) == i:
            component_sizes.append(dsu.size[i])

    component_sizes.sort(reverse=True)
    result = 1
    for value in component_sizes[:3]:
        result *= value
    return result


def solve_part1(input_text: str) -> int:
    return _solve_part1_with_limit(input_text, 1000)


def solve_part2(input_text: str) -> int:
    x_coords, edges = _precompute(input_text)
    dsu = DSU(len(x_coords))

    for _dist2, a, b in edges:
        if dsu.union(a, b) and dsu.components == 1:
            return x_coords[a] * x_coords[b]

    return 0
