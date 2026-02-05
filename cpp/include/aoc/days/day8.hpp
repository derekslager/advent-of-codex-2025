#pragma once

#include <cstddef>
#include <cstdint>
#include <string_view>

namespace aoc::day8 {

std::uint64_t solve_part1(std::string_view input);
std::uint64_t solve_part1_with_limit(std::string_view input, std::size_t limit);
__int128 solve_part2(std::string_view input);

}  // namespace aoc::day8
