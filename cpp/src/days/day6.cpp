#include "aoc/days/day6.hpp"

#include <algorithm>
#include <cctype>
#include <cstdint>
#include <stdexcept>
#include <string_view>
#include <utility>
#include <vector>

namespace aoc::day6 {
namespace {

std::vector<std::vector<char>> to_grid(std::string_view input) {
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
        width = std::max(width, line.size());
    }

    std::vector<std::vector<char>> grid;
    grid.reserve(lines.size());
    for (const auto line : lines) {
        std::vector<char> row(line.begin(), line.end());
        row.resize(width, ' ');
        grid.push_back(std::move(row));
    }

    return grid;
}

std::vector<std::pair<std::size_t, std::size_t>> segments(const std::vector<std::vector<char>>& grid) {
    const std::size_t rows = grid.size();
    if (rows == 0) {
        return {};
    }

    const std::size_t cols = grid.front().size();
    std::vector<std::pair<std::size_t, std::size_t>> result;

    std::size_t c = 0;
    while (c < cols) {
        bool all_space = true;
        for (std::size_t r = 0; r < rows; ++r) {
            if (grid[r][c] != ' ') {
                all_space = false;
                break;
            }
        }

        if (all_space) {
            ++c;
            continue;
        }

        const std::size_t start = c;
        while (c < cols) {
            bool col_space = true;
            for (std::size_t r = 0; r < rows; ++r) {
                if (grid[r][c] != ' ') {
                    col_space = false;
                    break;
                }
            }
            if (col_space) {
                break;
            }
            ++c;
        }

        result.emplace_back(start, c - 1);
    }

    return result;
}

char op_for_segment(const std::vector<std::vector<char>>& grid, std::size_t start, std::size_t end) {
    const auto op_row = grid.size() - 1;
    for (std::size_t c = start; c <= end; ++c) {
        if (const auto ch = grid[op_row][c]; ch != ' ') {
            return ch;
        }
    }
    throw std::runtime_error("missing operator");
}

unsigned __int128 value_part1(const std::vector<std::vector<char>>& grid, std::size_t start, std::size_t end) {
    const char op = op_for_segment(grid, start, end);
    std::vector<unsigned __int128> nums;

    for (std::size_t r = 0; r + 1 < grid.size(); ++r) {
        unsigned __int128 num = 0;
        bool has_digit = false;

        for (std::size_t c = start; c <= end; ++c) {
            const char ch = grid[r][c];
            if (std::isdigit(static_cast<unsigned char>(ch)) != 0) {
                num = num * 10 + static_cast<unsigned>(ch - '0');
                has_digit = true;
            }
        }

        if (has_digit) {
            nums.push_back(num);
        }
    }

    if (op == '+') {
        unsigned __int128 sum = 0;
        for (const auto v : nums) {
            sum += v;
        }
        return sum;
    }

    if (op == '*') {
        unsigned __int128 product = 1;
        for (const auto v : nums) {
            product *= v;
        }
        return product;
    }

    throw std::runtime_error("invalid operator");
}

unsigned __int128 value_part2(const std::vector<std::vector<char>>& grid, std::size_t start, std::size_t end) {
    const char op = op_for_segment(grid, start, end);
    std::vector<unsigned __int128> nums;

    for (std::size_t c = end + 1; c-- > start;) {
        unsigned __int128 num = 0;
        bool has_digit = false;

        for (std::size_t r = 0; r + 1 < grid.size(); ++r) {
            const char ch = grid[r][c];
            if (std::isdigit(static_cast<unsigned char>(ch)) != 0) {
                num = num * 10 + static_cast<unsigned>(ch - '0');
                has_digit = true;
            }
        }

        if (has_digit) {
            nums.push_back(num);
        }
    }

    if (op == '+') {
        unsigned __int128 sum = 0;
        for (const auto v : nums) {
            sum += v;
        }
        return sum;
    }

    if (op == '*') {
        unsigned __int128 product = 1;
        for (const auto v : nums) {
            product *= v;
        }
        return product;
    }

    throw std::runtime_error("invalid operator");
}

}  // namespace

unsigned __int128 solve_part1(std::string_view input) {
    const auto grid = to_grid(input);
    unsigned __int128 total = 0;

    for (const auto [start, end] : segments(grid)) {
        total += value_part1(grid, start, end);
    }

    return total;
}

unsigned __int128 solve_part2(std::string_view input) {
    const auto grid = to_grid(input);
    unsigned __int128 total = 0;

    for (const auto [start, end] : segments(grid)) {
        total += value_part2(grid, start, end);
    }

    return total;
}

}  // namespace aoc::day6
