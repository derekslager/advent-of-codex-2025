# frozen_string_literal: true

module Aoc2025
  module Days
    module Day04
      DELTAS = [
        [-1, -1],
        [-1, 0],
        [-1, 1],
        [0, -1],
        [0, 1],
        [1, -1],
        [1, 0],
        [1, 1]
      ].freeze

      module_function

      def parse_grid(input)
        input.each_line.each_with_object([]) do |line, grid|
          text = line.strip
          next if text.empty?

          grid << text.each_char.map { |ch| ch == "@" }
        end
      end

      def neighbor_counts(grid)
        rows = grid.length
        cols = rows.zero? ? 0 : grid[0].length
        counts = Array.new(rows) { Array.new(cols, 0) }

        r = 0
        while r < rows
          c = 0
          while c < cols
            if grid[r][c]
              count = 0
              DELTAS.each do |dr, dc|
                nr = r + dr
                nc = c + dc
                next if nr.negative? || nc.negative? || nr >= rows || nc >= cols

                count += 1 if grid[nr][nc]
              end
              counts[r][c] = count
            end
            c += 1
          end
          r += 1
        end

        counts
      end

      def solve_part1(input)
        grid = parse_grid(input)
        counts = neighbor_counts(grid)

        accessible = 0
        grid.each_index do |r|
          grid[r].each_index do |c|
            accessible += 1 if grid[r][c] && counts[r][c] < 4
          end
        end
        accessible
      end

      def solve_part2(input)
        grid = parse_grid(input)
        rows = grid.length
        cols = rows.zero? ? 0 : grid[0].length
        counts = neighbor_counts(grid)

        queue = []
        head = 0
        rows.times do |r|
          cols.times do |c|
            queue << [r, c] if grid[r][c] && counts[r][c] < 4
          end
        end

        removed = 0
        while head < queue.length
          r, c = queue[head]
          head += 1

          next unless grid[r][c]
          next if counts[r][c] >= 4

          grid[r][c] = false
          removed += 1

          DELTAS.each do |dr, dc|
            nr = r + dr
            nc = c + dc
            next if nr.negative? || nc.negative? || nr >= rows || nc >= cols
            next unless grid[nr][nc]

            counts[nr][nc] -= 1 if counts[nr][nc].positive?
            queue << [nr, nc] if counts[nr][nc] < 4
          end
        end

        removed
      end
    end
  end
end
