#include "aoc/days/day2.hpp"

#include <cassert>
#include <string_view>

int main() {
    constexpr std::string_view sample =
        "11-22,95-115,998-1012,1188511880-1188511890,222220-222224,\n"
        "1698522-1698528,446443-446449,38593856-38593862,565653-565659,\n"
        "824824821-824824827,2121212118-2121212124";

    assert(aoc::day2::solve_part1(sample) == static_cast<unsigned __int128>(1227775554ULL));
    assert(aoc::day2::solve_part2(sample) == static_cast<unsigned __int128>(4174379265ULL));

    return 0;
}
