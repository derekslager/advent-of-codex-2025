#include "aoc/days/day4.hpp"

#include <cassert>
#include <string_view>

int main() {
    constexpr std::string_view sample =
        "..@@.@@@@.\n"
        "@@@.@.@.@@\n"
        "@@@@@.@.@@\n"
        "@.@@@@..@.\n"
        "@@.@@@@.@@\n"
        ".@@@@@@@.@\n"
        ".@.@.@.@@@\n"
        "@.@@@.@@@@\n"
        ".@@@@@@@@.\n"
        "@.@.@@@.@.\n";

    assert(aoc::day4::solve_part1(sample) == 13);
    assert(aoc::day4::solve_part2(sample) == 43);

    return 0;
}
