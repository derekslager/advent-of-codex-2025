#include "aoc/days/day9.hpp"

#include <algorithm>
#include <cmath>
#include <cstdint>
#include <string>
#include <string_view>
#include <tuple>
#include <utility>
#include <vector>

namespace aoc::day9 {
namespace {

struct Point {
    std::int64_t x;
    std::int64_t y;
};

struct Edge {
    std::int64_t x1;
    std::int64_t y1;
    std::int64_t x2;
    std::int64_t y2;
    bool vertical;
};

std::vector<Point> parse_points(std::string_view input) {
    std::vector<Point> points;

    std::size_t start = 0;
    while (start <= input.size()) {
        const auto end = input.find('\n', start);
        const auto line_end = end == std::string_view::npos ? input.size() : end;
        std::string_view line = input.substr(start, line_end - start);
        if (!line.empty() && line.back() == '\r') {
            line.remove_suffix(1);
        }

        if (!line.empty()) {
            const auto comma = line.find(',');
            auto x = std::stoll(std::string(line.substr(0, comma)));
            auto y = std::stoll(std::string(line.substr(comma + 1)));
            points.push_back(Point{x, y});
        }

        if (end == std::string_view::npos) {
            break;
        }
        start = end + 1;
    }

    return points;
}

std::vector<Edge> build_edges(const std::vector<Point>& points) {
    std::vector<Edge> edges;
    edges.reserve(points.size());

    for (std::size_t i = 0; i < points.size(); ++i) {
        const auto a = points[i];
        const auto b = points[(i + 1) % points.size()];
        edges.push_back(Edge{a.x, a.y, b.x, b.y, a.x == b.x});
    }

    return edges;
}

bool point_on_edge(const Point p, const Edge e) {
    if (e.vertical) {
        if (p.x != e.x1) {
            return false;
        }
        const auto [y1, y2] = std::minmax(e.y1, e.y2);
        return p.y >= y1 && p.y <= y2;
    }

    if (p.y != e.y1) {
        return false;
    }
    const auto [x1, x2] = std::minmax(e.x1, e.x2);
    return p.x >= x1 && p.x <= x2;
}

bool point_in_polygon(const Point p, const std::vector<Edge>& edges) {
    for (const auto e : edges) {
        if (point_on_edge(p, e)) {
            return true;
        }
    }

    std::uint32_t crossings = 0;
    for (const auto e : edges) {
        if (!e.vertical) {
            continue;
        }

        const auto x = e.x1;
        const auto [y1, y2] = std::minmax(e.y1, e.y2);
        if (p.y >= y1 && p.y < y2 && p.x < x) {
            ++crossings;
        }
    }

    return (crossings % 2) == 1;
}

bool rect_contains_only_polygon(
    const std::tuple<std::int64_t, std::int64_t, std::int64_t, std::int64_t> rect,
    const std::vector<Edge>& edges
) {
    const auto [x1, x2, y1, y2] = rect;

    for (const auto e : edges) {
        if (e.vertical) {
            const auto x = e.x1;
            if (x1 < x && x < x2) {
                const auto [ey1, ey2] = std::minmax(e.y1, e.y2);
                if (ey1 < y2 && ey2 > y1) {
                    return false;
                }
            }
        } else {
            const auto y = e.y1;
            if (y1 < y && y < y2) {
                const auto [ex1, ex2] = std::minmax(e.x1, e.x2);
                if (ex1 < x2 && ex2 > x1) {
                    return false;
                }
            }
        }
    }

    return true;
}

}  // namespace

__int128 solve_part1(std::string_view input) {
    const auto points = parse_points(input);

    __int128 best = 0;
    for (std::size_t i = 0; i < points.size(); ++i) {
        for (std::size_t j = i + 1; j < points.size(); ++j) {
            const __int128 dx = static_cast<__int128>(std::llabs(points[i].x - points[j].x)) + 1;
            const __int128 dy = static_cast<__int128>(std::llabs(points[i].y - points[j].y)) + 1;
            const auto area = dx * dy;
            if (area > best) {
                best = area;
            }
        }
    }

    return best;
}

__int128 solve_part2(std::string_view input) {
    const auto points = parse_points(input);
    const auto edges = build_edges(points);

    __int128 best = 0;
    for (std::size_t i = 0; i < points.size(); ++i) {
        for (std::size_t j = i + 1; j < points.size(); ++j) {
            const auto x1 = std::min(points[i].x, points[j].x);
            const auto x2 = std::max(points[i].x, points[j].x);
            const auto y1 = std::min(points[i].y, points[j].y);
            const auto y2 = std::max(points[i].y, points[j].y);

            const auto area = static_cast<__int128>(x2 - x1 + 1) * static_cast<__int128>(y2 - y1 + 1);
            if (area <= best) {
                continue;
            }

            const Point corners[] = {
                Point{x1, y1}, Point{x1, y2}, Point{x2, y1}, Point{x2, y2},
            };

            bool all_inside = true;
            for (const auto p : corners) {
                if (!point_in_polygon(p, edges)) {
                    all_inside = false;
                    break;
                }
            }
            if (!all_inside) {
                continue;
            }

            if (rect_contains_only_polygon(std::make_tuple(x1, x2, y1, y2), edges)) {
                best = area;
            }
        }
    }

    return best;
}

}  // namespace aoc::day9
