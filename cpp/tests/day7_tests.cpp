#include "aoc/days/day7.hpp"

#include <cassert>
#include <string_view>

int main() {
    constexpr std::string_view sample =
        ".......S.......\n"
        "...............\n"
        ".......^.......\n"
        "...............\n"
        "......^.^......\n"
        "...............\n"
        ".....^.^.^.....\n"
        "...............\n"
        "....^.^...^....\n"
        "...............\n"
        "...^.^...^.^...\n"
        "...............\n"
        "..^...^.....^..\n"
        "...............\n"
        ".^.^.^.^.^...^.\n"
        "...............\n";

    assert(aoc::day7::solve_part1(sample) == 21);
    assert(aoc::day7::solve_part2(sample) == static_cast<unsigned __int128>(40));

    return 0;
}
