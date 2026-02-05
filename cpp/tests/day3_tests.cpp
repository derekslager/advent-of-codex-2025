#include "aoc/days/day3.hpp"

#include <cassert>
#include <string_view>

int main() {
    constexpr std::string_view sample =
        "987654321111111\n"
        "811111111111119\n"
        "234234234234278\n"
        "818181911112111\n";

    assert(aoc::day3::solve_part1(sample) == static_cast<unsigned __int128>(357));
    assert(aoc::day3::solve_part2(sample) == static_cast<unsigned __int128>(3121910778619ULL));

    return 0;
}
