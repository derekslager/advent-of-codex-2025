# frozen_string_literal: true

require "minitest/autorun"
$LOAD_PATH.unshift(File.expand_path("../lib", __dir__))
require "aoc2025/days/day10"

class TestDay10 < Minitest::Test
  SAMPLE = "[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}\n" \
           "[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}\n" \
           "[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}\n"

  def test_part1_sample
    assert_equal 7, Aoc2025::Days::Day10.solve_part1(SAMPLE)
  end

  def test_part2_sample
    assert_equal 33, Aoc2025::Days::Day10.solve_part2(SAMPLE)
  end
end
