#include "aoc/days/day2.hpp"

#include <algorithm>
#include <charconv>
#include <cctype>
#include <cstdint>
#include <limits>
#include <stdexcept>
#include <string_view>
#include <unordered_set>
#include <utility>
#include <vector>

namespace aoc::day2 {
namespace {

using Range = std::pair<std::uint64_t, std::uint64_t>;

std::vector<Range> parse_ranges(std::string_view input) {
    std::vector<Range> ranges;
    std::size_t i = 0;

    while (i < input.size()) {
        while (i < input.size() && (input[i] == ',' || std::isspace(static_cast<unsigned char>(input[i])) != 0)) {
            ++i;
        }
        if (i >= input.size()) {
            break;
        }

        const std::size_t start = i;
        while (i < input.size() && input[i] != '-' && input[i] != ',' &&
               std::isspace(static_cast<unsigned char>(input[i])) == 0) {
            ++i;
        }

        if (i >= input.size() || input[i] != '-') {
            throw std::runtime_error("invalid range: missing '-'");
        }

        const std::size_t mid = i;
        ++i;

        const std::size_t end_start = i;
        while (i < input.size() && input[i] != ',' && std::isspace(static_cast<unsigned char>(input[i])) == 0) {
            ++i;
        }

        const std::string_view left = input.substr(start, mid - start);
        const std::string_view right = input.substr(end_start, i - end_start);
        if (left.empty() || right.empty()) {
            throw std::runtime_error("invalid range bounds");
        }

        std::uint64_t a = 0;
        std::uint64_t b = 0;
        const auto [ptr_a, err_a] = std::from_chars(left.data(), left.data() + left.size(), a);
        const auto [ptr_b, err_b] = std::from_chars(right.data(), right.data() + right.size(), b);
        if (err_a != std::errc() || ptr_a != left.data() + left.size() ||
            err_b != std::errc() || ptr_b != right.data() + right.size()) {
            throw std::runtime_error("invalid integer in range");
        }

        if (a <= b) {
            ranges.emplace_back(a, b);
        } else {
            ranges.emplace_back(b, a);
        }
    }

    return ranges;
}

std::size_t max_digits(const std::vector<Range>& ranges) {
    std::uint64_t max_value = 0;
    for (const auto& [a, b] : ranges) {
        max_value = std::max(max_value, std::max(a, b));
    }

    std::size_t digits = 1;
    while (max_value >= 10) {
        max_value /= 10;
        ++digits;
    }
    return digits;
}

std::vector<std::uint64_t> build_repeated_numbers(std::size_t max_digits, std::size_t exact_reps) {
    std::vector<unsigned __int128> pow10(max_digits + 1, 1);
    for (std::size_t i = 1; i <= max_digits; ++i) {
        pow10[i] = pow10[i - 1] * 10;
    }

    std::unordered_set<std::uint64_t> values_set;

    for (std::size_t d = 1; d <= max_digits; ++d) {
        const std::size_t reps_min = 2;
        const std::size_t reps_max = max_digits / d;
        if (reps_max < reps_min) {
            continue;
        }

        std::size_t first_rep = reps_min;
        std::size_t last_rep = reps_max;
        if (exact_reps != 0) {
            if (exact_reps < reps_min || exact_reps > reps_max) {
                continue;
            }
            first_rep = exact_reps;
            last_rep = exact_reps;
        }

        const std::uint64_t start = static_cast<std::uint64_t>(pow10[d - 1]);
        const std::uint64_t end = static_cast<std::uint64_t>(pow10[d] - 1);
        const unsigned __int128 block = pow10[d];

        for (std::uint64_t p = start; p <= end; ++p) {
            for (std::size_t reps = first_rep; reps <= last_rep; ++reps) {
                unsigned __int128 number = 0;
                for (std::size_t i = 0; i < reps; ++i) {
                    number = number * block + static_cast<unsigned __int128>(p);
                }

                if (number <= static_cast<unsigned __int128>(std::numeric_limits<std::uint64_t>::max())) {
                    values_set.insert(static_cast<std::uint64_t>(number));
                }
            }
        }
    }

    std::vector<std::uint64_t> values;
    values.reserve(values_set.size());
    for (const auto value : values_set) {
        values.push_back(value);
    }
    std::sort(values.begin(), values.end());
    return values;
}

unsigned __int128 sum_for_ranges(const std::vector<std::uint64_t>& values, const std::vector<Range>& ranges) {
    std::vector<unsigned __int128> prefix(values.size() + 1, 0);
    for (std::size_t i = 0; i < values.size(); ++i) {
        prefix[i + 1] = prefix[i] + static_cast<unsigned __int128>(values[i]);
    }

    unsigned __int128 total = 0;
    for (const auto& [left, right] : ranges) {
        const auto lo = static_cast<std::size_t>(
            std::lower_bound(values.begin(), values.end(), left) - values.begin()
        );
        const auto hi = static_cast<std::size_t>(
            std::upper_bound(values.begin(), values.end(), right) - values.begin()
        );
        total += prefix[hi] - prefix[lo];
    }

    return total;
}

}  // namespace

unsigned __int128 solve_part1(std::string_view input) {
    const auto ranges = parse_ranges(input);
    const auto digits = max_digits(ranges);
    const auto values = build_repeated_numbers(digits, 2);
    return sum_for_ranges(values, ranges);
}

unsigned __int128 solve_part2(std::string_view input) {
    const auto ranges = parse_ranges(input);
    const auto digits = max_digits(ranges);
    const auto values = build_repeated_numbers(digits, 0);
    return sum_for_ranges(values, ranges);
}

}  // namespace aoc::day2
