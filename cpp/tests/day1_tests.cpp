#include "aoc/days/day1.hpp"

#include <cassert>
#include <string_view>

int main() {
    constexpr std::string_view sample =
        "L68\n"
        "L30\n"
        "R48\n"
        "L5\n"
        "R60\n"
        "L55\n"
        "L1\n"
        "L99\n"
        "R14\n"
        "L82\n";

    assert(aoc::day1::solve_part1(sample) == 3);
    assert(aoc::day1::solve_part2(sample) == 6);
    assert(aoc::day1::solve_part2("R1000\n") == 10);

    return 0;
}
