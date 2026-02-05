#include "aoc/days/day1.hpp"
#include "aoc/days/day10.hpp"
#include "aoc/days/day11.hpp"
#include "aoc/days/day12.hpp"
#include "aoc/days/day2.hpp"
#include "aoc/days/day3.hpp"
#include "aoc/days/day4.hpp"
#include "aoc/days/day5.hpp"
#include "aoc/days/day6.hpp"
#include "aoc/days/day7.hpp"
#include "aoc/days/day8.hpp"
#include "aoc/days/day9.hpp"

#include <chrono>
#include <cstdint>
#include <filesystem>
#include <fstream>
#include <iostream>
#include <stdexcept>
#include <string>
#include <string_view>
#include <type_traits>
#include <utility>

namespace {

struct Args {
    std::uint32_t day = 0;
    std::filesystem::path input_path;
    bool has_custom_input = false;
};

void print_usage() {
    std::cerr << "Usage: ./aoc2025 --day <N> [--input <PATH>]\n";
}

std::filesystem::path default_input_path(std::uint32_t day) {
    const auto filename = "day" + std::to_string(day) + "-input.txt";
    const std::filesystem::path candidates[] = {
        std::filesystem::path("../resources") / filename,
        std::filesystem::path("resources") / filename,
        std::filesystem::path("../../resources") / filename,
    };

    for (const auto& candidate : candidates) {
        if (std::filesystem::exists(candidate)) {
            return candidate;
        }
    }

    return candidates[0];
}

Args parse_args(int argc, char** argv) {
    Args args;

    for (int i = 1; i < argc; ++i) {
        const std::string_view arg{argv[i]};
        if (arg == "-d" || arg == "--day") {
            if (i + 1 >= argc) {
                throw std::runtime_error("missing value for --day");
            }
            args.day = static_cast<std::uint32_t>(std::stoul(argv[++i]));
        } else if (arg == "-i" || arg == "--input") {
            if (i + 1 >= argc) {
                throw std::runtime_error("missing value for --input");
            }
            args.input_path = argv[++i];
            args.has_custom_input = true;
        } else if (arg == "-h" || arg == "--help") {
            print_usage();
            std::exit(0);
        } else {
            throw std::runtime_error("unknown arg: " + std::string(arg));
        }
    }

    if (args.day == 0) {
        throw std::runtime_error("--day is required");
    }

    if (!args.has_custom_input) {
        args.input_path = default_input_path(args.day);
    }

    return args;
}

std::string read_file(const std::filesystem::path& path) {
    std::ifstream input(path);
    if (!input) {
        throw std::runtime_error("failed to read input: " + path.string());
    }

    return std::string(std::istreambuf_iterator<char>(input), std::istreambuf_iterator<char>());
}

template <typename Solver>
auto timed_run(const Solver& solver, std::string_view input) {
    using Result = decltype(solver(input));
    const auto start = std::chrono::steady_clock::now();
    const Result answer = solver(input);
    const auto duration = std::chrono::duration_cast<std::chrono::microseconds>(
        std::chrono::steady_clock::now() - start
    );
    return std::pair<Result, std::chrono::microseconds>{answer, duration};
}

std::string to_string_u128(unsigned __int128 value) {
    if (value == 0) {
        return "0";
    }

    std::string digits;
    while (value > 0) {
        const auto digit = static_cast<unsigned>(value % 10);
        digits.push_back(static_cast<char>('0' + digit));
        value /= 10;
    }
    std::reverse(digits.begin(), digits.end());
    return digits;
}

std::string format_answer(unsigned __int128 value) {
    return to_string_u128(value);
}

std::string format_answer(__int128 value) {
    if (value < 0) {
        return "-" + to_string_u128(static_cast<unsigned __int128>(-value));
    }
    return to_string_u128(static_cast<unsigned __int128>(value));
}

template <typename T>
std::string format_answer(T value) {
    static_assert(std::is_integral_v<T>, "solver return type must be integral");
    return std::to_string(value);
}

}  // namespace

int main(int argc, char** argv) {
    try {
        const Args args = parse_args(argc, argv);
        const std::string input = read_file(args.input_path);

        switch (args.day) {
            case 1: {
                const auto [part1, dur1] = timed_run(aoc::day1::solve_part1, input);
                const auto [part2, dur2] = timed_run(aoc::day1::solve_part2, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: " << format_answer(part2) << " (" << dur2.count() << "us)\n";
                break;
            }
            case 2: {
                const auto [part1, dur1] = timed_run(aoc::day2::solve_part1, input);
                const auto [part2, dur2] = timed_run(aoc::day2::solve_part2, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: " << format_answer(part2) << " (" << dur2.count() << "us)\n";
                break;
            }
            case 3: {
                const auto [part1, dur1] = timed_run(aoc::day3::solve_part1, input);
                const auto [part2, dur2] = timed_run(aoc::day3::solve_part2, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: " << format_answer(part2) << " (" << dur2.count() << "us)\n";
                break;
            }
            case 4: {
                const auto [part1, dur1] = timed_run(aoc::day4::solve_part1, input);
                const auto [part2, dur2] = timed_run(aoc::day4::solve_part2, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: " << format_answer(part2) << " (" << dur2.count() << "us)\n";
                break;
            }
            case 5: {
                const auto [part1, dur1] = timed_run(aoc::day5::solve_part1, input);
                const auto [part2, dur2] = timed_run(aoc::day5::solve_part2, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: " << format_answer(part2) << " (" << dur2.count() << "us)\n";
                break;
            }
            case 6: {
                const auto [part1, dur1] = timed_run(aoc::day6::solve_part1, input);
                const auto [part2, dur2] = timed_run(aoc::day6::solve_part2, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: " << format_answer(part2) << " (" << dur2.count() << "us)\n";
                break;
            }
            case 7: {
                const auto [part1, dur1] = timed_run(aoc::day7::solve_part1, input);
                const auto [part2, dur2] = timed_run(aoc::day7::solve_part2, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: " << format_answer(part2) << " (" << dur2.count() << "us)\n";
                break;
            }
            case 8: {
                const auto [part1, dur1] = timed_run(aoc::day8::solve_part1, input);
                const auto [part2, dur2] = timed_run(aoc::day8::solve_part2, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: " << format_answer(part2) << " (" << dur2.count() << "us)\n";
                break;
            }
            case 9: {
                const auto [part1, dur1] = timed_run(aoc::day9::solve_part1, input);
                const auto [part2, dur2] = timed_run(aoc::day9::solve_part2, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: " << format_answer(part2) << " (" << dur2.count() << "us)\n";
                break;
            }
            case 10: {
                const auto [part1, dur1] = timed_run(aoc::day10::solve_part1, input);
                const auto [part2, dur2] = timed_run(aoc::day10::solve_part2, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: " << format_answer(part2) << " (" << dur2.count() << "us)\n";
                break;
            }
            case 11: {
                const auto [part1, dur1] = timed_run(aoc::day11::solve_part1, input);
                const auto [part2, dur2] = timed_run(aoc::day11::solve_part2, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: " << format_answer(part2) << " (" << dur2.count() << "us)\n";
                break;
            }
            case 12: {
                const auto [part1, dur1] = timed_run(aoc::day12::solve_part1, input);
                std::cout << "Part 1: " << format_answer(part1) << " (" << dur1.count() << "us)\n";
                std::cout << "Part 2: N/A\n";
                break;
            }
            default:
                throw std::runtime_error("day " + std::to_string(args.day) + " not implemented yet");
        }
    } catch (const std::exception& ex) {
        print_usage();
        std::cerr << ex.what() << '\n';
        return 1;
    }

    return 0;
}
