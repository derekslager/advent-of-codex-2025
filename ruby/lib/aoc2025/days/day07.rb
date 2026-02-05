# frozen_string_literal: true

module Aoc2025
  module Days
    module Day07
      module_function

      def parse_grid(input)
        lines = input.each_line.map(&:chomp).reject { |line| line.strip.empty? }
        width = lines.map(&:length).max || 0
        grid = []
        start_row = 0
        start_col = 0

        lines.each_with_index do |line, row_idx|
          chars = line.each_char.to_a
          pos = chars.index("S")
          if pos
            start_row = row_idx
            start_col = pos
          end
          chars.fill(" ", chars.length...width)
          grid << chars
        end

        [grid, start_row, start_col]
      end

      def solve_part1(input)
        grid, start_row, start_col = parse_grid(input)
        return 0 if grid.empty?

        rows = grid.length
        cols = grid[0].length
        splits = 0
        positions = { start_col => true }

        row = start_row + 1
        while row < rows
          break if positions.empty?

          queue = positions.keys
          seen = {}
          next_positions = {}
          head = 0

          while head < queue.length
            c = queue[head]
            head += 1
            next if c >= cols || seen[c]

            seen[c] = true
            if grid[row][c] == "^"
              splits += 1
              queue << (c - 1) if c.positive?
              queue << (c + 1) if c + 1 < cols
            else
              next_positions[c] = true
            end
          end

          positions = next_positions
          row += 1
        end

        splits
      end

      def solve_part2(input)
        grid, start_row, start_col = parse_grid(input)
        return 0 if grid.empty?

        rows = grid.length
        cols = grid[0].length
        counts = { start_col => 1 }
        total_exits = 0

        row = start_row + 1
        while row < rows
          break if counts.empty?

          pending = counts.dup
          queue = pending.keys
          next_counts = Hash.new(0)
          head = 0

          while head < queue.length
            c = queue[head]
            head += 1
            count = pending.delete(c)
            next unless count
            next if c >= cols

            if grid[row][c] == "^"
              [-1, 1].each do |delta|
                dest = c + delta
                if dest.negative? || dest >= cols
                  total_exits += count
                else
                  was_zero = pending[dest].nil? || pending[dest].zero?
                  pending[dest] = pending.fetch(dest, 0) + count
                  queue << dest if was_zero
                end
              end
            else
              next_counts[c] += count
            end
          end

          counts = next_counts
          row += 1
        end

        total_exits + counts.values.sum
      end
    end
  end
end
