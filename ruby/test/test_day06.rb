# frozen_string_literal: true

require "minitest/autorun"
$LOAD_PATH.unshift(File.expand_path("../lib", __dir__))
require "aoc2025/days/day06"

class TestDay06 < Minitest::Test
  SAMPLE = "123 328  51 64\n 45 64  387 23\n  6 98  215 314\n*   +   *   +\n"

  def test_part1_sample
    assert_equal 4_277_556, Aoc2025::Days::Day06.solve_part1(SAMPLE)
  end

  def test_part2_sample
    assert_equal 3_263_827, Aoc2025::Days::Day06.solve_part2(SAMPLE)
  end
end
