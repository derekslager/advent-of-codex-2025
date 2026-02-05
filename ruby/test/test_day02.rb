# frozen_string_literal: true

require "minitest/autorun"
$LOAD_PATH.unshift(File.expand_path("../lib", __dir__))
require "aoc2025/days/day02"

class TestDay02 < Minitest::Test
  SAMPLE = "11-22,95-115,998-1012,1188511880-1188511890,222220-222224,\n" \
           "1698522-1698528,446443-446449,38593856-38593862,565653-565659,\n" \
           "824824821-824824827,2121212118-2121212124"

  def test_part1_sample
    assert_equal 1_227_775_554, Aoc2025::Days::Day02.solve_part1(SAMPLE)
  end

  def test_part2_sample
    assert_equal 4_174_379_265, Aoc2025::Days::Day02.solve_part2(SAMPLE)
  end
end
