# frozen_string_literal: true

require "minitest/autorun"
require "timeout"
$LOAD_PATH.unshift(File.expand_path("../lib", __dir__))
require "aoc2025/days"

class TestFullInputs < Minitest::Test
  ROOT = File.expand_path("..", __dir__)

  def implemented_days
    Dir[File.join(ROOT, "lib", "aoc2025", "days", "day*.rb")]
      .map { |path| File.basename(path)[/\d+/].to_i }
      .sort
  end

  def test_all_implemented_days_fast
    implemented_days.each do |day|
      input_path = File.expand_path("../resources/day#{day}-input.txt", ROOT)
      input = File.read(input_path)
      solver = Aoc2025::Days.load_day(day)

      elapsed = Process.clock_gettime(Process::CLOCK_MONOTONIC)
      solver.solve_part1(input)
      solver.solve_part2(input) if solver.respond_to?(:solve_part2)
      elapsed = Process.clock_gettime(Process::CLOCK_MONOTONIC) - elapsed

      assert_operator elapsed, :<=, 10.0, "day#{day} took #{format('%.6f', elapsed)}s, exceeds 10.0s"
    end
  end
end
