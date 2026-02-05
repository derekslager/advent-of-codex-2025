# frozen_string_literal: true

require "minitest/autorun"
$LOAD_PATH.unshift(File.expand_path("../lib", __dir__))
require "aoc2025/days/day01"

class TestDay01 < Minitest::Test
  SAMPLE = "L68\nL30\nR48\nL5\nR60\nL55\nL1\nL99\nR14\nL82\n"

  def test_part1_sample
    assert_equal 3, Aoc2025::Days::Day01.solve_part1(SAMPLE)
  end

  def test_part2_sample
    assert_equal 6, Aoc2025::Days::Day01.solve_part2(SAMPLE)
  end

  def test_part2_large_rotation
    assert_equal 10, Aoc2025::Days::Day01.solve_part2("R1000\n")
  end
end
