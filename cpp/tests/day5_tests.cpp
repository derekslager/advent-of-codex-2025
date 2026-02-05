#include "aoc/days/day5.hpp"

#include <cassert>
#include <string_view>

int main() {
    constexpr std::string_view sample = "3-5\n10-14\n16-20\n12-18\n\n1\n5\n8\n11\n17\n32\n";

    assert(aoc::day5::solve_part1(sample) == 3);
    assert(aoc::day5::solve_part2(sample) == static_cast<unsigned __int128>(14));

    return 0;
}
