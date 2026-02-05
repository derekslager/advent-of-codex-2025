# frozen_string_literal: true

require "minitest/autorun"
$LOAD_PATH.unshift(File.expand_path("../lib", __dir__))
require "aoc2025/days/day09"

class TestDay09 < Minitest::Test
  SAMPLE = "7,1\n11,1\n11,7\n9,7\n9,5\n2,5\n2,3\n7,3\n"

  def test_part1_sample
    assert_equal 50, Aoc2025::Days::Day09.solve_part1(SAMPLE)
  end

  def test_part2_sample
    assert_equal 24, Aoc2025::Days::Day09.solve_part2(SAMPLE)
  end
end
