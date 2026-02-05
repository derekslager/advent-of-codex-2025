# frozen_string_literal: true

require "minitest/autorun"
$LOAD_PATH.unshift(File.expand_path("../lib", __dir__))
require "aoc2025/days/day05"

class TestDay05 < Minitest::Test
  SAMPLE = "3-5\n10-14\n16-20\n12-18\n\n1\n5\n8\n11\n17\n32\n"

  def test_part1_sample
    assert_equal 3, Aoc2025::Days::Day05.solve_part1(SAMPLE)
  end

  def test_part2_sample
    assert_equal 14, Aoc2025::Days::Day05.solve_part2(SAMPLE)
  end
end
