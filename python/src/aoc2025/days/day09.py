from __future__ import annotations

from bisect import bisect_left, bisect_right


Point = tuple[int, int]
VerticalEdge = tuple[int, int, int]
HorizontalEdge = tuple[int, int, int]


def parse_points(input_text: str) -> list[Point]:
    points: list[Point] = []
    for raw_line in input_text.splitlines():
        line = raw_line.strip()
        if not line:
            continue
        x_str, y_str = line.split(",")
        points.append((int(x_str), int(y_str)))
    return points


def build_edges(points: list[Point]) -> tuple[list[VerticalEdge], list[HorizontalEdge]]:
    vertical_edges: list[VerticalEdge] = []
    horizontal_edges: list[HorizontalEdge] = []

    for i in range(len(points)):
        x1, y1 = points[i]
        x2, y2 = points[(i + 1) % len(points)]
        if x1 == x2:
            low_y, high_y = sorted((y1, y2))
            vertical_edges.append((x1, low_y, high_y))
        else:
            low_x, high_x = sorted((x1, x2))
            horizontal_edges.append((y1, low_x, high_x))

    return vertical_edges, horizontal_edges


def build_edge_indices(
    vertical_edges: list[VerticalEdge], horizontal_edges: list[HorizontalEdge]
) -> tuple[
    dict[int, list[tuple[int, int]]],
    dict[int, list[tuple[int, int]]],
    list[VerticalEdge],
    list[int],
    list[HorizontalEdge],
    list[int],
]:
    vertical_by_x: dict[int, list[tuple[int, int]]] = {}
    for x, y1, y2 in vertical_edges:
        vertical_by_x.setdefault(x, []).append((y1, y2))

    horizontal_by_y: dict[int, list[tuple[int, int]]] = {}
    for y, x1, x2 in horizontal_edges:
        horizontal_by_y.setdefault(y, []).append((x1, x2))

    vertical_sorted = sorted(vertical_edges, key=lambda edge: edge[0])
    vertical_xs = [edge[0] for edge in vertical_sorted]

    horizontal_sorted = sorted(horizontal_edges, key=lambda edge: edge[0])
    horizontal_ys = [edge[0] for edge in horizontal_sorted]

    return (
        vertical_by_x,
        horizontal_by_y,
        vertical_sorted,
        vertical_xs,
        horizontal_sorted,
        horizontal_ys,
    )


def point_on_edge(
    point: Point,
    vertical_by_x: dict[int, list[tuple[int, int]]],
    horizontal_by_y: dict[int, list[tuple[int, int]]],
) -> bool:
    x, y = point

    for y1, y2 in vertical_by_x.get(x, []):
        if y1 <= y <= y2:
            return True

    for x1, x2 in horizontal_by_y.get(y, []):
        if x1 <= x <= x2:
            return True

    return False


def crossings_for_y(
    y: int,
    vertical_edges: list[VerticalEdge],
    cache: dict[int, list[int]],
) -> list[int]:
    if y in cache:
        return cache[y]

    xs = [x for x, y1, y2 in vertical_edges if y1 <= y < y2]
    xs.sort()
    cache[y] = xs
    return xs


def point_in_polygon(
    point: Point,
    vertical_edges: list[VerticalEdge],
    vertical_by_x: dict[int, list[tuple[int, int]]],
    horizontal_by_y: dict[int, list[tuple[int, int]]],
    crossing_cache: dict[int, list[int]],
    memo: dict[Point, bool],
) -> bool:
    if point in memo:
        return memo[point]

    x, y = point

    if point_on_edge(point, vertical_by_x, horizontal_by_y):
        memo[point] = True
        return True

    xs = crossings_for_y(y, vertical_edges, crossing_cache)
    crossings = len(xs) - bisect_right(xs, x)
    inside = crossings % 2 == 1
    memo[point] = inside
    return inside


def rect_contains_only_polygon(
    rect: tuple[int, int, int, int],
    vertical_sorted: list[VerticalEdge],
    vertical_xs: list[int],
    horizontal_sorted: list[HorizontalEdge],
    horizontal_ys: list[int],
) -> bool:
    x1, x2, y1, y2 = rect

    v_start = bisect_right(vertical_xs, x1)
    v_end = bisect_left(vertical_xs, x2)
    for i in range(v_start, v_end):
        _x, ey1, ey2 = vertical_sorted[i]
        if ey1 < y2 and ey2 > y1:
            return False

    h_start = bisect_right(horizontal_ys, y1)
    h_end = bisect_left(horizontal_ys, y2)
    for i in range(h_start, h_end):
        _y, ex1, ex2 = horizontal_sorted[i]
        if ex1 < x2 and ex2 > x1:
            return False

    return True


def solve_part1(input_text: str) -> int:
    points = parse_points(input_text)
    best = 0

    for i in range(len(points)):
        x1, y1 = points[i]
        for j in range(i + 1, len(points)):
            x2, y2 = points[j]
            area = (abs(x1 - x2) + 1) * (abs(y1 - y2) + 1)
            if area > best:
                best = area

    return best


def solve_part2(input_text: str) -> int:
    points = parse_points(input_text)
    vertical_edges, horizontal_edges = build_edges(points)

    (
        vertical_by_x,
        horizontal_by_y,
        vertical_sorted,
        vertical_xs,
        horizontal_sorted,
        horizontal_ys,
    ) = build_edge_indices(vertical_edges, horizontal_edges)

    crossing_cache: dict[int, list[int]] = {}
    inside_cache: dict[Point, bool] = {}

    best = 0
    for i in range(len(points)):
        px1, py1 = points[i]
        for j in range(i + 1, len(points)):
            px2, py2 = points[j]
            x1, x2 = sorted((px1, px2))
            y1, y2 = sorted((py1, py2))

            area = (x2 - x1 + 1) * (y2 - y1 + 1)
            if area <= best:
                continue

            corners = ((x1, y1), (x1, y2), (x2, y1), (x2, y2))
            if not all(
                point_in_polygon(
                    corner,
                    vertical_edges,
                    vertical_by_x,
                    horizontal_by_y,
                    crossing_cache,
                    inside_cache,
                )
                for corner in corners
            ):
                continue

            if rect_contains_only_polygon(
                (x1, x2, y1, y2),
                vertical_sorted,
                vertical_xs,
                horizontal_sorted,
                horizontal_ys,
            ):
                best = area

    return best
