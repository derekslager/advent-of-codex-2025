#!/usr/bin/env ruby
# frozen_string_literal: true

require "optparse"
require "pathname"
require "benchmark"

$LOAD_PATH.unshift(File.expand_path("lib", __dir__))
require "aoc2025/days"

options = {}
OptionParser.new do |opts|
  opts.banner = "Usage: ruby run.rb --day N [--input PATH]"
  opts.on("-d", "--day DAY", Integer, "Day number") { |value| options[:day] = value }
  opts.on("-i", "--input PATH", "Input file path") { |value| options[:input] = value }
end.parse!

abort("--day is required") unless options[:day]

day = options[:day]
input_path = if options[:input]
  Pathname.new(options[:input])
else
  Pathname.new(__dir__).join("..", "resources", "day#{day}-input.txt")
end

input = input_path.read
solver = Aoc2025::Days.load_day(day)

part1_time = Benchmark.measure { @part1 = solver.solve_part1(input) }
puts "Part 1: #{@part1} (#{format("%.6fs", part1_time.real)})"

if solver.respond_to?(:solve_part2)
  part2_time = Benchmark.measure { @part2 = solver.solve_part2(input) }
  puts "Part 2: #{@part2} (#{format("%.6fs", part2_time.real)})"
else
  puts "Part 2: N/A"
end
