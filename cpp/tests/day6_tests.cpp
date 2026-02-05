#include "aoc/days/day6.hpp"

#include <cassert>
#include <string_view>

int main() {
    constexpr std::string_view sample =
        "123 328  51 64\n"
        " 45 64  387 23\n"
        "  6 98  215 314\n"
        "*   +   *   +\n";

    assert(aoc::day6::solve_part1(sample) == static_cast<unsigned __int128>(4277556));
    assert(aoc::day6::solve_part2(sample) == static_cast<unsigned __int128>(3263827));

    return 0;
}
