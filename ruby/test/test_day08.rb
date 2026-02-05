# frozen_string_literal: true

require "minitest/autorun"
$LOAD_PATH.unshift(File.expand_path("../lib", __dir__))
require "aoc2025/days/day08"

class TestDay08 < Minitest::Test
  SAMPLE = "162,817,812\n57,618,57\n906,360,560\n592,479,940\n352,342,300\n466,668,158\n542,29,236\n431,825,988\n739,650,466\n52,470,668\n216,146,977\n819,987,18\n117,168,530\n805,96,715\n346,949,466\n970,615,88\n941,993,340\n862,61,35\n984,92,344\n425,690,689\n"

  def test_part1_sample
    assert_equal 40, Aoc2025::Days::Day08.solve_part1_with_limit(SAMPLE, 10)
  end

  def test_part2_sample
    assert_equal 25_272, Aoc2025::Days::Day08.solve_part2(SAMPLE)
  end
end
