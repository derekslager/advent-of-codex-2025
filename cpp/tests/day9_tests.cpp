#include "aoc/days/day9.hpp"

#include <cassert>
#include <string_view>

int main() {
    constexpr std::string_view sample =
        "7,1\n"
        "11,1\n"
        "11,7\n"
        "9,7\n"
        "9,5\n"
        "2,5\n"
        "2,3\n"
        "7,3\n";

    assert(aoc::day9::solve_part1(sample) == static_cast<__int128>(50));
    assert(aoc::day9::solve_part2(sample) == static_cast<__int128>(24));

    return 0;
}
