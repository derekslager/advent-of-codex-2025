#include "aoc/days/day4.hpp"

#include <array>
#include <cstdint>
#include <deque>
#include <string_view>
#include <vector>

namespace aoc::day4 {
namespace {

using Grid = std::vector<std::vector<bool>>;

Grid parse_grid(std::string_view input) {
    Grid grid;

    std::size_t start = 0;
    while (start <= input.size()) {
        const auto end = input.find('\n', start);
        const auto line_end = end == std::string_view::npos ? input.size() : end;
        std::string_view line = input.substr(start, line_end - start);
        if (!line.empty() && line.back() == '\r') {
            line.remove_suffix(1);
        }

        if (!line.empty()) {
            std::vector<bool> row;
            row.reserve(line.size());
            for (const char ch : line) {
                row.push_back(ch == '@');
            }
            grid.push_back(std::move(row));
        }

        if (end == std::string_view::npos) {
            break;
        }
        start = end + 1;
    }

    return grid;
}

std::vector<std::vector<std::uint8_t>> neighbor_counts(const Grid& grid) {
    static constexpr std::array<std::pair<int, int>, 8> deltas = {
        std::pair{-1, -1}, std::pair{-1, 0}, std::pair{-1, 1},
        std::pair{0, -1}, std::pair{0, 1},
        std::pair{1, -1}, std::pair{1, 0}, std::pair{1, 1},
    };

    const int rows = static_cast<int>(grid.size());
    const int cols = rows > 0 ? static_cast<int>(grid.front().size()) : 0;
    std::vector<std::vector<std::uint8_t>> counts(
        static_cast<std::size_t>(rows), std::vector<std::uint8_t>(static_cast<std::size_t>(cols), 0)
    );

    for (int r = 0; r < rows; ++r) {
        for (int c = 0; c < cols; ++c) {
            if (!grid[static_cast<std::size_t>(r)][static_cast<std::size_t>(c)]) {
                continue;
            }

            std::uint8_t count = 0;
            for (const auto [dr, dc] : deltas) {
                const int nr = r + dr;
                const int nc = c + dc;
                if (nr >= 0 && nc >= 0 && nr < rows && nc < cols &&
                    grid[static_cast<std::size_t>(nr)][static_cast<std::size_t>(nc)]) {
                    ++count;
                }
            }
            counts[static_cast<std::size_t>(r)][static_cast<std::size_t>(c)] = count;
        }
    }

    return counts;
}

}  // namespace

std::uint64_t solve_part1(std::string_view input) {
    const auto grid = parse_grid(input);
    const auto counts = neighbor_counts(grid);

    std::uint64_t accessible = 0;
    for (std::size_t r = 0; r < grid.size(); ++r) {
        for (std::size_t c = 0; c < grid[r].size(); ++c) {
            if (grid[r][c] && counts[r][c] < 4) {
                ++accessible;
            }
        }
    }
    return accessible;
}

std::uint64_t solve_part2(std::string_view input) {
    auto grid = parse_grid(input);
    const int rows = static_cast<int>(grid.size());
    const int cols = rows > 0 ? static_cast<int>(grid.front().size()) : 0;
    auto counts = neighbor_counts(grid);

    static constexpr std::array<std::pair<int, int>, 8> deltas = {
        std::pair{-1, -1}, std::pair{-1, 0}, std::pair{-1, 1},
        std::pair{0, -1}, std::pair{0, 1},
        std::pair{1, -1}, std::pair{1, 0}, std::pair{1, 1},
    };

    std::deque<std::pair<int, int>> queue;
    for (int r = 0; r < rows; ++r) {
        for (int c = 0; c < cols; ++c) {
            if (grid[static_cast<std::size_t>(r)][static_cast<std::size_t>(c)] &&
                counts[static_cast<std::size_t>(r)][static_cast<std::size_t>(c)] < 4) {
                queue.emplace_back(r, c);
            }
        }
    }

    std::uint64_t removed = 0;
    while (!queue.empty()) {
        const auto [r, c] = queue.front();
        queue.pop_front();

        if (!grid[static_cast<std::size_t>(r)][static_cast<std::size_t>(c)]) {
            continue;
        }
        if (counts[static_cast<std::size_t>(r)][static_cast<std::size_t>(c)] >= 4) {
            continue;
        }

        grid[static_cast<std::size_t>(r)][static_cast<std::size_t>(c)] = false;
        ++removed;

        for (const auto [dr, dc] : deltas) {
            const int nr = r + dr;
            const int nc = c + dc;
            if (nr < 0 || nc < 0 || nr >= rows || nc >= cols) {
                continue;
            }
            if (!grid[static_cast<std::size_t>(nr)][static_cast<std::size_t>(nc)]) {
                continue;
            }
            auto& neigh = counts[static_cast<std::size_t>(nr)][static_cast<std::size_t>(nc)];
            if (neigh > 0) {
                --neigh;
            }
            if (neigh < 4) {
                queue.emplace_back(nr, nc);
            }
        }
    }

    return removed;
}

}  // namespace aoc::day4
