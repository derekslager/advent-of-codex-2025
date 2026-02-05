#include "aoc/days/day5.hpp"

#include <algorithm>
#include <charconv>
#include <cstdint>
#include <stdexcept>
#include <string_view>
#include <utility>
#include <vector>

namespace aoc::day5 {
namespace {

struct ParsedInput {
    std::vector<std::pair<std::uint64_t, std::uint64_t>> ranges;
    std::vector<std::uint64_t> ids;
};

std::uint64_t parse_u64(std::string_view text) {
    std::uint64_t value = 0;
    const auto [ptr, ec] = std::from_chars(text.data(), text.data() + text.size(), value);
    if (ec != std::errc() || ptr != text.data() + text.size()) {
        throw std::runtime_error("invalid integer");
    }
    return value;
}

ParsedInput parse_input(std::string_view input) {
    ParsedInput parsed;
    bool in_ranges = true;

    std::size_t start = 0;
    while (start <= input.size()) {
        const auto end = input.find('\n', start);
        const auto line_end = end == std::string_view::npos ? input.size() : end;
        std::string_view line = input.substr(start, line_end - start);
        if (!line.empty() && line.back() == '\r') {
            line.remove_suffix(1);
        }

        if (line.empty()) {
            in_ranges = false;
        } else if (in_ranges) {
            const auto dash = line.find('-');
            if (dash == std::string_view::npos) {
                throw std::runtime_error("invalid range line");
            }

            const auto a = parse_u64(line.substr(0, dash));
            const auto b = parse_u64(line.substr(dash + 1));
            if (a <= b) {
                parsed.ranges.emplace_back(a, b);
            } else {
                parsed.ranges.emplace_back(b, a);
            }
        } else {
            parsed.ids.push_back(parse_u64(line));
        }

        if (end == std::string_view::npos) {
            break;
        }
        start = end + 1;
    }

    return parsed;
}

std::vector<std::pair<std::uint64_t, std::uint64_t>>
merge_ranges(std::vector<std::pair<std::uint64_t, std::uint64_t>> ranges) {
    if (ranges.empty()) {
        return ranges;
    }

    std::sort(ranges.begin(), ranges.end());

    std::vector<std::pair<std::uint64_t, std::uint64_t>> merged;
    merged.reserve(ranges.size());

    auto current = ranges.front();
    for (std::size_t i = 1; i < ranges.size(); ++i) {
        const auto [start, end] = ranges[i];
        if (start <= current.second + 1) {
            if (end > current.second) {
                current.second = end;
            }
        } else {
            merged.push_back(current);
            current = ranges[i];
        }
    }

    merged.push_back(current);
    return merged;
}

bool is_fresh(const std::vector<std::pair<std::uint64_t, std::uint64_t>>& merged, std::uint64_t id) {
    std::size_t lo = 0;
    std::size_t hi = merged.size();

    while (lo < hi) {
        const auto mid = (lo + hi) / 2;
        const auto [start, end] = merged[mid];

        if (id < start) {
            hi = mid;
        } else if (id > end) {
            lo = mid + 1;
        } else {
            return true;
        }
    }

    return false;
}

}  // namespace

std::uint64_t solve_part1(std::string_view input) {
    const auto parsed = parse_input(input);
    const auto merged = merge_ranges(parsed.ranges);

    std::uint64_t count = 0;
    for (const auto id : parsed.ids) {
        if (is_fresh(merged, id)) {
            ++count;
        }
    }

    return count;
}

unsigned __int128 solve_part2(std::string_view input) {
    const auto parsed = parse_input(input);
    const auto merged = merge_ranges(parsed.ranges);

    unsigned __int128 total = 0;
    for (const auto [start, end] : merged) {
        total += static_cast<unsigned __int128>(end - start + 1);
    }

    return total;
}

}  // namespace aoc::day5
