#!/usr/bin/env ruby
# frozen_string_literal: true

require "benchmark"
require "pathname"

$LOAD_PATH.unshift(File.expand_path("lib", __dir__))
require "aoc2025/days"

root = Pathname.new(__dir__)
repeats = (ENV.fetch("REPEATS", "5")).to_i

implemented_days = Dir[root.join("lib", "aoc2025", "days", "day*.rb")]
  .map { |path| File.basename(path)[/\d+/].to_i }
  .sort

puts "day  part1_ms  part2_ms"
implemented_days.each do |day|
  input = root.join("..", "resources", "day#{day}-input.txt").read
  solver = Aoc2025::Days.load_day(day)

  part1 = Array.new(repeats) do
    Benchmark.measure { solver.solve_part1(input) }.real * 1_000.0
  end

  part2 = if solver.respond_to?(:solve_part2)
    Array.new(repeats) { Benchmark.measure { solver.solve_part2(input) }.real * 1_000.0 }
  else
    [0.0]
  end

  p1 = part1.sum / part1.length
  p2 = part2.sum / part2.length
  puts format("%3d  %8.3f  %8.3f", day, p1, p2)
end
