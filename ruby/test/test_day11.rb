# frozen_string_literal: true

require "minitest/autorun"
$LOAD_PATH.unshift(File.expand_path("../lib", __dir__))
require "aoc2025/days/day11"

class TestDay11 < Minitest::Test
  SAMPLE1 = "aaa: you hhh\nyou: bbb ccc\nbbb: ddd eee\nccc: ddd eee fff\nddd: ggg\neee: out\nfff: out\nggg: out\nhhh: ccc fff iii\niii: out\n"
  SAMPLE2 = "svr: aaa bbb\naaa: fft\nfft: ccc\nbbb: tty\ntty: ccc\nccc: ddd eee\nddd: hub\nhub: fff\neee: dac\ndac: fff\nfff: ggg hhh\nggg: out\nhhh: out\n"

  def test_part1_sample
    assert_equal 5, Aoc2025::Days::Day11.solve_part1(SAMPLE1)
  end

  def test_part2_sample
    assert_equal 2, Aoc2025::Days::Day11.solve_part2(SAMPLE2)
  end
end
