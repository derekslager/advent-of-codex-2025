# frozen_string_literal: true

module Aoc2025
  module Days
    module Day03
      module_function

      def best_number(line, k)
        digits = line.strip.each_char.each_with_object([]) do |char, values|
          value = char.ord - 48
          values << value if value.between?(0, 9)
        end
        return 0 if digits.empty?

        n = digits.length
        return digits.inject(0) { |acc, d| (acc * 10) + d } if k >= n

        remove = n - k
        stack = []
        digits.each do |digit|
          while remove.positive? && !stack.empty? && stack[-1] < digit
            stack.pop
            remove -= 1
          end
          stack << digit
        end

        stack = stack.first(k)
        stack.inject(0) { |acc, d| (acc * 10) + d }
      end

      def solve_part1(input)
        input.each_line.sum do |line|
          stripped = line.strip
          stripped.empty? ? 0 : best_number(stripped, 2)
        end
      end

      def solve_part2(input)
        input.each_line.sum do |line|
          stripped = line.strip
          stripped.empty? ? 0 : best_number(stripped, 12)
        end
      end
    end
  end
end
