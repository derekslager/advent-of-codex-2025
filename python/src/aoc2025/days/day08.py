from __future__ import annotations

from dataclasses import dataclass


@dataclass
class DSU:
    parent: list[int]
    size: list[int]
    components: int

    @classmethod
    def make(cls, n: int) -> "DSU":
        return cls(parent=list(range(n)), size=[1] * n, components=n)

    def find(self, x: int) -> int:
        while self.parent[x] != x:
            self.parent[x] = self.parent[self.parent[x]]
            x = self.parent[x]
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


@dataclass(frozen=True)
class Point:
    x: int
    y: int
    z: int


def parse_points(input_text: str) -> list[Point]:
    points: list[Point] = []
    for raw_line in input_text.splitlines():
        line = raw_line.strip()
        if not line:
            continue
        x_str, y_str, z_str = line.split(",")
        points.append(Point(int(x_str), int(y_str), int(z_str)))
    return points


def build_edges(points: list[Point]) -> list[tuple[int, int, int]]:
    edges: list[tuple[int, int, int]] = []
    for i in range(len(points)):
        for j in range(i + 1, len(points)):
            dx = points[i].x - points[j].x
            dy = points[i].y - points[j].y
            dz = points[i].z - points[j].z
            dist2 = dx * dx + dy * dy + dz * dz
            edges.append((dist2, i, j))
    edges.sort(key=lambda edge: (edge[0], edge[1], edge[2]))
    return edges


def _solve_part1_with_limit(input_text: str, limit: int) -> int:
    points = parse_points(input_text)
    edges = build_edges(points)
    dsu = DSU.make(len(points))

    for dist2, a, b in edges[:limit]:
        dsu.union(a, b)

    component_sizes: list[int] = []
    for i in range(len(points)):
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
    points = parse_points(input_text)
    edges = build_edges(points)
    dsu = DSU.make(len(points))

    for _dist2, a, b in edges:
        if dsu.union(a, b) and dsu.components == 1:
            return points[a].x * points[b].x

    return 0
