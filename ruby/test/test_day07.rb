# frozen_string_literal: true

require "minitest/autorun"
$LOAD_PATH.unshift(File.expand_path("../lib", __dir__))
require "aoc2025/days/day07"

class TestDay07 < Minitest::Test
  SAMPLE = ".......S.......\n...............\n.......^.......\n...............\n......^.^......\n...............\n.....^.^.^.....\n...............\n....^.^...^....\n...............\n...^.^...^.^...\n...............\n..^...^.....^..\n...............\n.^.^.^.^.^...^.\n...............\n"

  def test_part1_sample
    assert_equal 21, Aoc2025::Days::Day07.solve_part1(SAMPLE)
  end

  def test_part2_sample
    assert_equal 40, Aoc2025::Days::Day07.solve_part2(SAMPLE)
  end
end
