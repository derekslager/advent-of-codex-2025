#include "aoc/days/day11.hpp"

#include <cassert>
#include <string_view>

int main() {
    constexpr std::string_view sample1 =
        "aaa: you hhh\n"
        "you: bbb ccc\n"
        "bbb: ddd eee\n"
        "ccc: ddd eee fff\n"
        "ddd: ggg\n"
        "eee: out\n"
        "fff: out\n"
        "ggg: out\n"
        "hhh: ccc fff iii\n"
        "iii: out\n";

    constexpr std::string_view sample2 =
        "svr: aaa bbb\n"
        "aaa: fft\n"
        "fft: ccc\n"
        "bbb: tty\n"
        "tty: ccc\n"
        "ccc: ddd eee\n"
        "ddd: hub\n"
        "hub: fff\n"
        "eee: dac\n"
        "dac: fff\n"
        "fff: ggg hhh\n"
        "ggg: out\n"
        "hhh: out\n";

    assert(aoc::day11::solve_part1(sample1) == static_cast<unsigned __int128>(5));
    assert(aoc::day11::solve_part2(sample2) == static_cast<unsigned __int128>(2));

    return 0;
}
