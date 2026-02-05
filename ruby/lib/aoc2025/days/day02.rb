# frozen_string_literal: true

module Aoc2025
  module Days
    module Day02
      module_function

      def parse_ranges(input)
        input
          .split(/[\s,]+/)
          .reject(&:empty?)
          .map do |entry|
            a, b = entry.split("-").map(&:to_i)
            a <= b ? [a, b] : [b, a]
          end
      end

      def max_digits(ranges)
        max_value = 0
        ranges.each do |a, b|
          max_value = [max_value, a, b].max
        end
        [max_value.to_s.length, 1].max
      end

      def build_repeated_numbers(max_digits, exact_reps = nil)
        pow10 = Array.new(max_digits + 1, 1)
        (1..max_digits).each { |i| pow10[i] = pow10[i - 1] * 10 }

        values = {}
        (1..max_digits).each do |digits|
          t_min = 2
          t_max = max_digits / digits
          next if t_max < t_min

          reps = if exact_reps
            next if exact_reps < t_min || exact_reps > t_max
            [exact_reps]
          else
            (t_min..t_max).to_a
          end

          start_p = pow10[digits - 1]
          end_p = pow10[digits] - 1
          block = pow10[digits]

          p_val = start_p
          while p_val <= end_p
            reps.each do |times|
              n = 0
              times.times { n = (n * block) + p_val }
              values[n] = true if n <= (2**64 - 1)
            end
            p_val += 1
          end
        end

        values.keys.sort
      end

      def lower_bound(values, target)
        lo = 0
        hi = values.length
        while lo < hi
          mid = (lo + hi) / 2
          if values[mid] < target
            lo = mid + 1
          else
            hi = mid
          end
        end
        lo
      end

      def upper_bound(values, target)
        lo = 0
        hi = values.length
        while lo < hi
          mid = (lo + hi) / 2
          if values[mid] <= target
            lo = mid + 1
          else
            hi = mid
          end
        end
        lo
      end

      def sum_for_ranges(values, ranges)
        prefix = Array.new(values.length + 1, 0)
        values.each_with_index do |value, i|
          prefix[i + 1] = prefix[i] + value
        end

        total = 0
        ranges.each do |left, right|
          lo = lower_bound(values, left)
          hi = upper_bound(values, right)
          total += prefix[hi] - prefix[lo]
        end
        total
      end

      def solve_part1(input)
        ranges = parse_ranges(input)
        digits = max_digits(ranges)
        values = build_repeated_numbers(digits, 2)
        sum_for_ranges(values, ranges)
      end

      def solve_part2(input)
        ranges = parse_ranges(input)
        digits = max_digits(ranges)
        values = build_repeated_numbers(digits)
        sum_for_ranges(values, ranges)
      end
    end
  end
end
