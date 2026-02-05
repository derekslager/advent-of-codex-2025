cmake_minimum_required(VERSION 3.20)
project(advent_of_codex_cpp LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

add_library(aoc2025_lib
    src/days/day1.cpp
    src/days/day2.cpp
    src/days/day3.cpp
    src/days/day4.cpp
    src/days/day5.cpp
    src/days/day6.cpp
    src/days/day7.cpp
    src/days/day8.cpp
    src/days/day9.cpp
    src/days/day10.cpp
    src/days/day11.cpp
    src/days/day12.cpp
)

target_include_directories(aoc2025_lib PUBLIC include)

target_compile_options(aoc2025_lib PRIVATE
    -Wall
    -Wextra
    -Wpedantic
)

add_executable(aoc2025 src/main.cpp)
target_link_libraries(aoc2025 PRIVATE aoc2025_lib)

add_executable(aoc2025_tests tests/day1_tests.cpp)
target_link_libraries(aoc2025_tests PRIVATE aoc2025_lib)

add_executable(aoc2025_day2_tests tests/day2_tests.cpp)
target_link_libraries(aoc2025_day2_tests PRIVATE aoc2025_lib)

add_executable(aoc2025_day3_tests tests/day3_tests.cpp)
target_link_libraries(aoc2025_day3_tests PRIVATE aoc2025_lib)

add_executable(aoc2025_day4_tests tests/day4_tests.cpp)
target_link_libraries(aoc2025_day4_tests PRIVATE aoc2025_lib)

add_executable(aoc2025_day5_tests tests/day5_tests.cpp)
target_link_libraries(aoc2025_day5_tests PRIVATE aoc2025_lib)

add_executable(aoc2025_day6_tests tests/day6_tests.cpp)
target_link_libraries(aoc2025_day6_tests PRIVATE aoc2025_lib)

add_executable(aoc2025_day7_tests tests/day7_tests.cpp)
target_link_libraries(aoc2025_day7_tests PRIVATE aoc2025_lib)

add_executable(aoc2025_day8_tests tests/day8_tests.cpp)
target_link_libraries(aoc2025_day8_tests PRIVATE aoc2025_lib)

add_executable(aoc2025_day9_tests tests/day9_tests.cpp)
target_link_libraries(aoc2025_day9_tests PRIVATE aoc2025_lib)

add_executable(aoc2025_day10_tests tests/day10_tests.cpp)
target_link_libraries(aoc2025_day10_tests PRIVATE aoc2025_lib)

add_executable(aoc2025_day11_tests tests/day11_tests.cpp)
target_link_libraries(aoc2025_day11_tests PRIVATE aoc2025_lib)

add_executable(aoc2025_day12_tests tests/day12_tests.cpp)
target_link_libraries(aoc2025_day12_tests PRIVATE aoc2025_lib)

enable_testing()
add_test(NAME day1_tests COMMAND aoc2025_tests)
add_test(NAME day2_tests COMMAND aoc2025_day2_tests)
add_test(NAME day3_tests COMMAND aoc2025_day3_tests)
add_test(NAME day4_tests COMMAND aoc2025_day4_tests)
add_test(NAME day5_tests COMMAND aoc2025_day5_tests)
add_test(NAME day6_tests COMMAND aoc2025_day6_tests)
add_test(NAME day7_tests COMMAND aoc2025_day7_tests)
add_test(NAME day8_tests COMMAND aoc2025_day8_tests)
add_test(NAME day9_tests COMMAND aoc2025_day9_tests)
add_test(NAME day10_tests COMMAND aoc2025_day10_tests)
add_test(NAME day11_tests COMMAND aoc2025_day11_tests)
add_test(NAME day12_tests COMMAND aoc2025_day12_tests)
