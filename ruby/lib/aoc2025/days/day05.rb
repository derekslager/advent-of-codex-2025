# frozen_string_literal: true

module Aoc2025
  module Days
    module Day05
      module_function

      def parse_input(input)
        ranges = []
        ids = []
        in_ranges = true

        input.each_line do |line|
          text = line.strip
          if text.empty?
            in_ranges = false
            next
          end

          if in_ranges
            a, b = text.split("-").map(&:to_i)
            ranges << (a <= b ? [a, b] : [b, a])
          else
            ids << text.to_i
          end
        end

        [ranges, ids]
      end

      def merge_ranges(ranges)
        return [] if ranges.empty?

        sorted = ranges.sort_by(&:first)
        merged = [sorted[0].dup]

        sorted[1..].each do |start_v, end_v|
          current = merged[-1]
          if start_v <= current[1] + 1
            current[1] = end_v if end_v > current[1]
          else
            merged << [start_v, end_v]
          end
        end

        merged
      end

      def fresh?(merged, id)
        lo = 0
        hi = merged.length

        while lo < hi
          mid = (lo + hi) / 2
          start_v, end_v = merged[mid]
          if id < start_v
            hi = mid
          elsif id > end_v
            lo = mid + 1
          else
            return true
          end
        end

        false
      end

      def solve_part1(input)
        ranges, ids = parse_input(input)
        merged = merge_ranges(ranges)
        ids.count { |id| fresh?(merged, id) }
      end

      def solve_part2(input)
        ranges, = parse_input(input)
        merged = merge_ranges(ranges)
        merged.sum { |start_v, end_v| end_v - start_v + 1 }
      end
    end
  end
end
