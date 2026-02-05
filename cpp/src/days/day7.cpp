#include "aoc/days/day7.hpp"

#include <cstddef>
#include <cstdint>
#include <deque>
#include <string_view>
#include <tuple>
#include <unordered_map>
#include <unordered_set>
#include <utility>
#include <vector>

namespace aoc::day7 {
namespace {

std::tuple<std::vector<std::vector<char>>, std::size_t, std::size_t> parse_grid(std::string_view input) {
    std::vector<std::string_view> lines;

    std::size_t start = 0;
    while (start <= input.size()) {
        const auto end = input.find('\n', start);
        const auto line_end = end == std::string_view::npos ? input.size() : end;
        std::string_view line = input.substr(start, line_end - start);
        if (!line.empty() && line.back() == '\r') {
            line.remove_suffix(1);
        }
        if (!line.empty()) {
            lines.push_back(line);
        }

        if (end == std::string_view::npos) {
            break;
        }
        start = end + 1;
    }

    std::size_t width = 0;
    for (const auto line : lines) {
        if (line.size() > width) {
            width = line.size();
        }
    }

    std::vector<std::vector<char>> grid;
    grid.reserve(lines.size());

    std::size_t sr = 0;
    std::size_t sc = 0;

    for (std::size_t r = 0; r < lines.size(); ++r) {
        std::vector<char> row(lines[r].begin(), lines[r].end());
        for (std::size_t c = 0; c < row.size(); ++c) {
            if (row[c] == 'S') {
                sr = r;
                sc = c;
            }
        }
        row.resize(width, ' ');
        grid.push_back(std::move(row));
    }

    return {grid, sr, sc};
}

std::unordered_map<std::size_t, unsigned __int128> process_row(
    const std::vector<std::vector<char>>& grid,
    std::size_t row,
    std::unordered_map<std::size_t, unsigned __int128> counts_in,
    unsigned __int128& total_exits
) {
    const std::size_t cols = grid.front().size();
    auto pending = std::move(counts_in);
    std::deque<std::size_t> queue;
    for (const auto& [c, _] : pending) {
        queue.push_back(c);
    }

    std::unordered_map<std::size_t, unsigned __int128> next;

    while (!queue.empty()) {
        const auto c = queue.front();
        queue.pop_front();

        const auto it = pending.find(c);
        if (it == pending.end()) {
            continue;
        }

        const auto count = it->second;
        pending.erase(it);

        if (c >= cols) {
            continue;
        }

        const char cell = grid[row][c];
        if (cell == '^') {
            const long left = static_cast<long>(c) - 1;
            const long right = static_cast<long>(c) + 1;

            for (const long dest : {left, right}) {
                if (dest < 0 || static_cast<std::size_t>(dest) >= cols) {
                    total_exits += count;
                } else {
                    auto& entry = pending[static_cast<std::size_t>(dest)];
                    const bool was_zero = entry == 0;
                    entry += count;
                    if (was_zero) {
                        queue.push_back(static_cast<std::size_t>(dest));
                    }
                }
            }
        } else {
            next[c] += count;
        }
    }

    return next;
}

}  // namespace

std::uint64_t solve_part1(std::string_view input) {
    const auto [grid, sr, sc] = parse_grid(input);
    if (grid.empty()) {
        return 0;
    }

    const std::size_t rows = grid.size();
    const std::size_t cols = grid.front().size();

    std::uint64_t splits = 0;
    std::unordered_set<std::size_t> positions{sc};

    for (std::size_t r = sr + 1; r < rows; ++r) {
        if (positions.empty()) {
            break;
        }

        std::deque<std::size_t> queue(positions.begin(), positions.end());
        std::unordered_set<std::size_t> seen;
        std::unordered_set<std::size_t> next_positions;

        while (!queue.empty()) {
            const auto c = queue.front();
            queue.pop_front();

            if (c >= cols || !seen.insert(c).second) {
                continue;
            }

            const char cell = grid[r][c];
            if (cell == '^') {
                ++splits;
                if (c > 0) {
                    queue.push_back(c - 1);
                }
                if (c + 1 < cols) {
                    queue.push_back(c + 1);
                }
            } else {
                next_positions.insert(c);
            }
        }

        positions = std::move(next_positions);
    }

    return splits;
}

unsigned __int128 solve_part2(std::string_view input) {
    const auto [grid, sr, sc] = parse_grid(input);
    if (grid.empty()) {
        return 0;
    }

    std::unordered_map<std::size_t, unsigned __int128> counts;
    counts[sc] = 1;
    unsigned __int128 total_exits = 0;

    for (std::size_t r = sr + 1; r < grid.size(); ++r) {
        if (counts.empty()) {
            break;
        }
        counts = process_row(grid, r, std::move(counts), total_exits);
    }

    for (const auto& [_, count] : counts) {
        total_exits += count;
    }

    return total_exits;
}

}  // namespace aoc::day7
