# frozen_string_literal: true

module Aoc2025
  module Days
    module Day06
      module_function

      def to_grid(input)
        lines = input.each_line.map(&:chomp).reject { |line| line.strip.empty? }
        width = lines.map(&:length).max || 0
        lines.map do |line|
          row = line.each_char.to_a
          row.fill(" ", row.length...width)
          row
        end
      end

      def segments(grid)
        rows = grid.length
        return [] if rows.zero?

        cols = grid[0].length
        output = []
        c = 0

        while c < cols
          all_space = true
          r = 0
          while r < rows
            if grid[r][c] != " "
              all_space = false
              break
            end
            r += 1
          end

          if all_space
            c += 1
            next
          end

          start_c = c
          while c < cols
            col_space = true
            r = 0
            while r < rows
              if grid[r][c] != " "
                col_space = false
                break
              end
              r += 1
            end
            break if col_space

            c += 1
          end

          output << [start_c, c - 1]
        end

        output
      end

      def op_for_segment(grid, start_c, end_c)
        op_row = grid.length - 1
        c = start_c
        while c <= end_c
          ch = grid[op_row][c]
          return ch if ch != " "

          c += 1
        end
        raise "missing operator"
      end

      def value_part1(grid, start_c, end_c)
        op = op_for_segment(grid, start_c, end_c)
        nums = []

        (0...(grid.length - 1)).each do |r|
          num = 0
          has_digit = false
          c = start_c
          while c <= end_c
            ch = grid[r][c]
            if ch >= "0" && ch <= "9"
              num = (num * 10) + (ch.ord - 48)
              has_digit = true
            end
            c += 1
          end
          nums << num if has_digit
        end

        op == "+" ? nums.sum : nums.reduce(1, :*)
      end

      def value_part2(grid, start_c, end_c)
        op = op_for_segment(grid, start_c, end_c)
        nums = []

        c = end_c
        while c >= start_c
          num = 0
          has_digit = false
          (0...(grid.length - 1)).each do |r|
            ch = grid[r][c]
            if ch >= "0" && ch <= "9"
              num = (num * 10) + (ch.ord - 48)
              has_digit = true
            end
          end
          nums << num if has_digit
          c -= 1
        end

        op == "+" ? nums.sum : nums.reduce(1, :*)
      end

      def solve_part1(input)
        grid = to_grid(input)
        segments(grid).sum { |start_c, end_c| value_part1(grid, start_c, end_c) }
      end

      def solve_part2(input)
        grid = to_grid(input)
        segments(grid).sum { |start_c, end_c| value_part2(grid, start_c, end_c) }
      end
    end
  end
end
