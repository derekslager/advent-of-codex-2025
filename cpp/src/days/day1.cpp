#include "aoc/days/day1.hpp"

#include <charconv>
#include <cstdint>
#include <stdexcept>
#include <string>
#include <string_view>
#include <vector>

namespace aoc::day1 {
namespace {

enum class Direction {
    Left,
    Right,
};

struct Rotation {
    Direction direction;
    std::int64_t distance;
};

std::vector<Rotation> parse(std::string_view input) {
    std::vector<Rotation> rotations;
    std::size_t start = 0;

    while (start < input.size()) {
        const std::size_t end = input.find('\n', start);
        const std::size_t line_end = end == std::string_view::npos ? input.size() : end;
        std::string_view line = input.substr(start, line_end - start);

        if (!line.empty() && line.back() == '\r') {
            line.remove_suffix(1);
        }

        if (!line.empty()) {
            if (line.size() < 2) {
                throw std::runtime_error("invalid rotation line");
            }

            Direction direction;
            switch (line.front()) {
                case 'L':
                    direction = Direction::Left;
                    break;
                case 'R':
                    direction = Direction::Right;
                    break;
                default:
                    throw std::runtime_error("invalid rotation direction");
            }

            std::int64_t distance = 0;
            const char* const first = line.data() + 1;
            const char* const last = line.data() + line.size();
            const auto [ptr, error] = std::from_chars(first, last, distance);
            if (error != std::errc() || ptr != last) {
                throw std::runtime_error("invalid rotation distance");
            }

            rotations.push_back(Rotation{direction, distance});
        }

        if (end == std::string_view::npos) {
            break;
        }
        start = end + 1;
    }

    return rotations;
}

std::int64_t wrap100(std::int64_t value) {
    constexpr std::int64_t mod = 100;
    value %= mod;
    if (value < 0) {
        value += mod;
    }
    return value;
}

}  // namespace

std::uint64_t solve_part1(std::string_view input) {
    const auto rotations = parse(input);

    std::int64_t position = 50;
    std::uint64_t hits = 0;

    for (const auto& rotation : rotations) {
        const std::int64_t delta = rotation.direction == Direction::Left ? -rotation.distance : rotation.distance;
        position = wrap100(position + delta);
        if (position == 0) {
            ++hits;
        }
    }

    return hits;
}

std::uint64_t solve_part2(std::string_view input) {
    const auto rotations = parse(input);

    std::int64_t position = 50;
    std::uint64_t hits = 0;

    for (const auto& rotation : rotations) {
        const std::int64_t first_zero = [&] {
            if (rotation.direction == Direction::Left) {
                const std::int64_t k = wrap100(position);
                return k == 0 ? 100 : k;
            }

            const std::int64_t k = wrap100(100 - position);
            return k == 0 ? 100 : k;
        }();

        if (rotation.distance >= first_zero) {
            hits += 1 + static_cast<std::uint64_t>((rotation.distance - first_zero) / 100);
        }

        const std::int64_t delta = rotation.direction == Direction::Left ? -rotation.distance : rotation.distance;
        position = wrap100(position + delta);
    }

    return hits;
}

}  // namespace aoc::day1
