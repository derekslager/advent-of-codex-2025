#include "aoc/days/day8.hpp"

#include <algorithm>
#include <cstdint>
#include <numeric>
#include <string>
#include <string_view>
#include <tuple>
#include <utility>
#include <vector>

namespace aoc::day8 {
namespace {

struct Dsu {
    std::vector<std::size_t> parent;
    std::vector<std::size_t> size;
    std::size_t components;

    explicit Dsu(std::size_t n) : parent(n), size(n, 1), components(n) {
        std::iota(parent.begin(), parent.end(), std::size_t{0});
    }

    std::size_t find(std::size_t x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    bool unite(std::size_t a, std::size_t b) {
        auto ra = find(a);
        auto rb = find(b);
        if (ra == rb) {
            return false;
        }
        if (size[ra] < size[rb]) {
            std::swap(ra, rb);
        }
        parent[rb] = ra;
        size[ra] += size[rb];
        --components;
        return true;
    }
};

struct Point {
    std::int64_t x;
    std::int64_t y;
    std::int64_t z;
};

struct Edge {
    __int128 dist2;
    std::size_t a;
    std::size_t b;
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
            const auto c1 = line.find(',');
            const auto c2 = c1 == std::string_view::npos ? std::string_view::npos : line.find(',', c1 + 1);
            auto x = std::stoll(std::string(line.substr(0, c1)));
            auto y = std::stoll(std::string(line.substr(c1 + 1, c2 - c1 - 1)));
            auto z = std::stoll(std::string(line.substr(c2 + 1)));
            points.push_back(Point{x, y, z});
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
    const auto n = points.size();
    edges.reserve(n * (n - 1) / 2);

    for (std::size_t i = 0; i < n; ++i) {
        for (std::size_t j = i + 1; j < n; ++j) {
            const auto dx = static_cast<__int128>(points[i].x) - static_cast<__int128>(points[j].x);
            const auto dy = static_cast<__int128>(points[i].y) - static_cast<__int128>(points[j].y);
            const auto dz = static_cast<__int128>(points[i].z) - static_cast<__int128>(points[j].z);
            edges.push_back(Edge{dx * dx + dy * dy + dz * dz, i, j});
        }
    }

    std::sort(edges.begin(), edges.end(), [](const Edge& lhs, const Edge& rhs) {
        return std::tie(lhs.dist2, lhs.a, lhs.b) < std::tie(rhs.dist2, rhs.a, rhs.b);
    });

    return edges;
}

}  // namespace

std::uint64_t solve_part1_with_limit(std::string_view input, std::size_t limit) {
    const auto points = parse_points(input);
    const auto edges = build_edges(points);
    Dsu dsu(points.size());

    const auto take = std::min(limit, edges.size());
    for (std::size_t i = 0; i < take; ++i) {
        dsu.unite(edges[i].a, edges[i].b);
    }

    std::vector<std::uint64_t> sizes;
    for (std::size_t i = 0; i < points.size(); ++i) {
        if (dsu.find(i) == i) {
            sizes.push_back(static_cast<std::uint64_t>(dsu.size[i]));
        }
    }

    std::sort(sizes.begin(), sizes.end(), std::greater<>{});

    std::uint64_t product = 1;
    const auto top = std::min<std::size_t>(3, sizes.size());
    for (std::size_t i = 0; i < top; ++i) {
        product *= sizes[i];
    }
    return product;
}

std::uint64_t solve_part1(std::string_view input) {
    return solve_part1_with_limit(input, 1000);
}

__int128 solve_part2(std::string_view input) {
    const auto points = parse_points(input);
    const auto edges = build_edges(points);
    Dsu dsu(points.size());

    for (const auto& edge : edges) {
        if (dsu.unite(edge.a, edge.b) && dsu.components == 1) {
            return static_cast<__int128>(points[edge.a].x) * static_cast<__int128>(points[edge.b].x);
        }
    }

    return 0;
}

}  // namespace aoc::day8
