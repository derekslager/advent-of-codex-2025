# frozen_string_literal: true

require "minitest/autorun"
$LOAD_PATH.unshift(File.expand_path("../lib", __dir__))
require "aoc2025/days/day03"

class TestDay03 < Minitest::Test
  SAMPLE = "987654321111111\n811111111111119\n234234234234278\n818181911112111\n"

  def test_part1_sample
    assert_equal 357, Aoc2025::Days::Day03.solve_part1(SAMPLE)
  end

  def test_part2_sample
    assert_equal 3_121_910_778_619, Aoc2025::Days::Day03.solve_part2(SAMPLE)
  end
end
