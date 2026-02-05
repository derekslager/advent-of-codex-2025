#include "aoc/days/day3.hpp"

#include <cctype>
#include <cstdint>
#include <string_view>
#include <vector>

namespace aoc::day3 {
namespace {

unsigned __int128 best_number(std::string_view line, std::size_t keep) {
    std::vector<std::uint8_t> digits;
    digits.reserve(line.size());

    for (const char ch : line) {
        if (std::isdigit(static_cast<unsigned char>(ch)) != 0) {
            digits.push_back(static_cast<std::uint8_t>(ch - '0'));
        }
    }

    if (digits.empty()) {
        return 0;
    }

    const std::size_t n = digits.size();
    if (keep >= n) {
        unsigned __int128 value = 0;
        for (const auto d : digits) {
            value = value * 10 + d;
        }
        return value;
    }

    std::size_t remove = n - keep;
    std::vector<std::uint8_t> stack;
    stack.reserve(n);

    for (const auto d : digits) {
        while (remove > 0 && !stack.empty() && stack.back() < d) {
            stack.pop_back();
            --remove;
        }
        stack.push_back(d);
    }

    if (stack.size() > keep) {
        stack.resize(keep);
    }

    unsigned __int128 value = 0;
    for (const auto d : stack) {
        value = value * 10 + d;
    }
    return value;
}

unsigned __int128 solve(std::string_view input, std::size_t keep) {
    unsigned __int128 total = 0;

    std::size_t start = 0;
    while (start <= input.size()) {
        const auto end = input.find('\n', start);
        const auto line_end = end == std::string_view::npos ? input.size() : end;
        std::string_view line = input.substr(start, line_end - start);
        if (!line.empty() && line.back() == '\r') {
            line.remove_suffix(1);
        }

        if (!line.empty()) {
            total += best_number(line, keep);
        }

        if (end == std::string_view::npos) {
            break;
        }
        start = end + 1;
    }

    return total;
}

}  // namespace

unsigned __int128 solve_part1(std::string_view input) {
    return solve(input, 2);
}

unsigned __int128 solve_part2(std::string_view input) {
    return solve(input, 12);
}

}  // namespace aoc::day3
