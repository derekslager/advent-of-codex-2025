#include "aoc/days/day12.hpp"

#include <algorithm>
#include <cctype>
#include <cstdint>
#include <functional>
#include <numeric>
#include <optional>
#include <string>
#include <string_view>
#include <tuple>
#include <unordered_map>
#include <unordered_set>
#include <utility>
#include <vector>

namespace aoc::day12 {
namespace {

struct Shape {
    std::vector<std::pair<int, int>> cells;
    std::size_t area;
};

using Region = std::tuple<std::size_t, std::size_t, std::vector<std::size_t>>;

std::string trim(std::string_view s) {
    std::size_t start = 0;
    while (start < s.size() && std::isspace(static_cast<unsigned char>(s[start])) != 0) {
        ++start;
    }
    std::size_t end = s.size();
    while (end > start && std::isspace(static_cast<unsigned char>(s[end - 1])) != 0) {
        --end;
    }
    return std::string(s.substr(start, end - start));
}

std::pair<std::vector<Shape>, std::vector<Region>> parse_input(std::string_view input) {
    std::vector<std::string> lines;
    {
        std::size_t start = 0;
        while (start <= input.size()) {
            const auto end = input.find('\n', start);
            const auto line_end = end == std::string_view::npos ? input.size() : end;
            std::string line = trim(input.substr(start, line_end - start));
            lines.push_back(std::move(line));
            if (end == std::string_view::npos) {
                break;
            }
            start = end + 1;
        }
    }

    std::size_t idx = 0;
    std::vector<Shape> shapes;

    while (idx < lines.size()) {
        if (lines[idx].empty()) {
            ++idx;
            continue;
        }
        if (lines[idx].find('x') != std::string::npos) {
            break;
        }

        if (lines[idx].back() == ':') {
            ++idx;
            std::vector<std::pair<int, int>> cells;
            for (int y = 0; y < 3 && idx < lines.size(); ++y, ++idx) {
                for (std::size_t x = 0; x < lines[idx].size(); ++x) {
                    if (lines[idx][x] == '#') {
                        cells.emplace_back(static_cast<int>(x), y);
                    }
                }
            }
            shapes.push_back(Shape{cells, cells.size()});
        } else {
            ++idx;
        }
    }

    std::vector<Region> regions;
    for (; idx < lines.size(); ++idx) {
        if (lines[idx].empty()) {
            continue;
        }

        const auto colon = lines[idx].find(':');
        const auto size_part = lines[idx].substr(0, colon);
        const auto counts_part = colon == std::string::npos ? std::string{} : lines[idx].substr(colon + 1);

        const auto x_pos = size_part.find('x');
        const auto w = static_cast<std::size_t>(std::stoull(size_part.substr(0, x_pos)));
        const auto h = static_cast<std::size_t>(std::stoull(size_part.substr(x_pos + 1)));

        std::vector<std::size_t> counts;
        std::size_t start = 0;
        while (start < counts_part.size()) {
            while (start < counts_part.size() && std::isspace(static_cast<unsigned char>(counts_part[start])) != 0) {
                ++start;
            }
            if (start >= counts_part.size()) {
                break;
            }
            std::size_t end = start;
            while (end < counts_part.size() && std::isspace(static_cast<unsigned char>(counts_part[end])) == 0) {
                ++end;
            }
            counts.push_back(static_cast<std::size_t>(std::stoull(counts_part.substr(start, end - start))));
            start = end;
        }

        regions.emplace_back(w, h, std::move(counts));
    }

    return {shapes, regions};
}

std::vector<std::pair<int, int>> rotate_cells(const std::vector<std::pair<int, int>>& cells) {
    std::vector<std::pair<int, int>> out;
    out.reserve(cells.size());
    for (const auto [x, y] : cells) {
        out.emplace_back(2 - y, x);
    }
    return out;
}

std::vector<std::pair<int, int>> flip_cells(const std::vector<std::pair<int, int>>& cells) {
    std::vector<std::pair<int, int>> out;
    out.reserve(cells.size());
    for (const auto [x, y] : cells) {
        out.emplace_back(2 - x, y);
    }
    return out;
}

std::vector<std::pair<int, int>> normalize(const std::vector<std::pair<int, int>>& cells) {
    int min_x = 0;
    int min_y = 0;
    if (!cells.empty()) {
        min_x = cells.front().first;
        min_y = cells.front().second;
        for (const auto [x, y] : cells) {
            min_x = std::min(min_x, x);
            min_y = std::min(min_y, y);
        }
    }

    std::vector<std::pair<int, int>> out;
    out.reserve(cells.size());
    for (const auto [x, y] : cells) {
        out.emplace_back(x - min_x, y - min_y);
    }
    std::sort(out.begin(), out.end());
    return out;
}

struct VecPairHash {
    std::size_t operator()(const std::vector<std::pair<int, int>>& v) const {
        std::size_t h = 0;
        for (const auto [x, y] : v) {
            h ^= std::hash<int>{}(x) + 0x9e3779b9 + (h << 6U) + (h >> 2U);
            h ^= std::hash<int>{}(y) + 0x9e3779b9 + (h << 6U) + (h >> 2U);
        }
        return h;
    }
};

std::vector<std::vector<std::pair<int, int>>> variants(const Shape& shape) {
    std::unordered_set<std::vector<std::pair<int, int>>, VecPairHash> seen;
    auto current = shape.cells;

    for (int i = 0; i < 4; ++i) {
        seen.insert(normalize(current));
        seen.insert(normalize(flip_cells(current)));
        current = rotate_cells(current);
    }

    std::vector<std::vector<std::pair<int, int>>> result;
    result.reserve(seen.size());
    for (const auto& v : seen) {
        result.push_back(v);
    }
    return result;
}

struct Key {
    std::size_t idx;
    std::uint64_t occupied;

    bool operator==(const Key& other) const {
        return idx == other.idx && occupied == other.occupied;
    }
};

struct KeyHash {
    std::size_t operator()(const Key& k) const {
        return (k.idx * 1315423911U) ^ static_cast<std::size_t>(k.occupied);
    }
};

bool can_fit_exact(
    std::size_t w,
    std::size_t h,
    const std::vector<Shape>& shapes,
    const std::vector<std::size_t>& counts
) {
    const auto area = w * h;
    if (area > 64) {
        return false;
    }

    std::vector<std::size_t> pieces;
    for (std::size_t idx = 0; idx < counts.size(); ++idx) {
        for (std::size_t c = 0; c < counts[idx]; ++c) {
            pieces.push_back(idx);
        }
    }

    if (pieces.empty()) {
        return true;
    }
    if (pieces.size() > 12) {
        return false;
    }

    std::vector<std::vector<std::uint64_t>> placements;
    placements.reserve(shapes.size());

    for (const auto& shape : shapes) {
        std::vector<std::uint64_t> masks;
        for (const auto& variant : variants(shape)) {
            int max_x = 0;
            int max_y = 0;
            for (const auto [x, y] : variant) {
                max_x = std::max(max_x, x);
                max_y = std::max(max_y, y);
            }

            if (static_cast<std::size_t>(max_x + 1) > w || static_cast<std::size_t>(max_y + 1) > h) {
                continue;
            }

            for (std::size_t y = 0; y <= h - static_cast<std::size_t>(max_y) - 1; ++y) {
                for (std::size_t x = 0; x <= w - static_cast<std::size_t>(max_x) - 1; ++x) {
                    std::uint64_t mask = 0;
                    for (const auto [dx, dy] : variant) {
                        const auto cx = static_cast<std::size_t>(static_cast<int>(x) + dx);
                        const auto cy = static_cast<std::size_t>(static_cast<int>(y) + dy);
                        const auto bit = cy * w + cx;
                        mask |= (std::uint64_t{1} << bit);
                    }
                    masks.push_back(mask);
                }
            }
        }

        std::sort(masks.begin(), masks.end());
        masks.erase(std::unique(masks.begin(), masks.end()), masks.end());
        placements.push_back(std::move(masks));
    }

    std::sort(pieces.begin(), pieces.end(), [&](const auto a, const auto b) {
        return placements[a].size() < placements[b].size();
    });

    std::unordered_map<Key, bool, KeyHash> memo;

    std::function<bool(std::size_t, std::uint64_t)> dfs = [&](std::size_t idx, std::uint64_t occupied) {
        if (idx == pieces.size()) {
            return true;
        }

        const Key key{idx, occupied};
        if (const auto it = memo.find(key); it != memo.end()) {
            return it->second;
        }

        const auto shape_idx = pieces[idx];
        for (const auto mask : placements[shape_idx]) {
            if ((occupied & mask) == 0 && dfs(idx + 1, occupied | mask)) {
                memo[key] = true;
                return true;
            }
        }

        memo[key] = false;
        return false;
    };

    return dfs(0, 0);
}

}  // namespace

std::uint64_t solve_part1(std::string_view input) {
    const auto [shapes, regions] = parse_input(input);
    std::uint64_t count = 0;

    for (const auto& [w, h, counts] : regions) {
        std::size_t total_area = 0;
        for (std::size_t i = 0; i < counts.size(); ++i) {
            total_area += counts[i] * shapes[i].area;
        }

        const bool fits = (w * h <= 64 &&
                           std::accumulate(counts.begin(), counts.end(), std::size_t{0}) <= 12)
                              ? can_fit_exact(w, h, shapes, counts)
                              : (total_area <= w * h);
        if (fits) {
            ++count;
        }
    }

    return count;
}

}  // namespace aoc::day12
