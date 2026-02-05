# frozen_string_literal: true

module Aoc2025
  module Days
    module Day12
      module_function

      def parse_input(input)
        lines = input.each_line.map { |line| line.strip }
        idx = 0
        shapes = []

        while idx < lines.length
          line = lines[idx]
          if line.empty?
            idx += 1
            next
          end
          break if line.include?("x")

          if line.end_with?(":")
            idx += 1
            cells = []
            3.times do |y|
              break if idx >= lines.length

              row = lines[idx]
              row.each_char.with_index do |ch, x|
                cells << [x, y] if ch == "#"
              end
              idx += 1
            end
            shapes << { cells: cells, area: cells.length }
          else
            idx += 1
          end
        end

        regions = []
        while idx < lines.length
          line = lines[idx]
          idx += 1
          next if line.empty?

          size, counts_str = line.split(":", 2)
          w, h = size.split("x").map(&:to_i)
          counts = (counts_str || "").split.map(&:to_i)
          regions << [w, h, counts]
        end

        [shapes, regions]
      end

      def rotate_cells(cells)
        cells.map { |x, y| [2 - y, x] }
      end

      def flip_cells(cells)
        cells.map { |x, y| [2 - x, y] }
      end

      def normalize(cells)
        min_x = cells.map(&:first).min || 0
        min_y = cells.map(&:last).min || 0
        cells.map { |x, y| [x - min_x, y - min_y] }.sort
      end

      def variants(shape)
        seen = {}
        current = shape[:cells]

        4.times do
          norm = normalize(current)
          seen[norm] = true
          seen[normalize(flip_cells(current))] = true
          current = rotate_cells(current)
        end

        seen.keys
      end

      def can_fit_exact?(w, h, shapes, counts)
        return false if w * h > 64

        pieces = []
        counts.each_with_index do |count, idx|
          count.times { pieces << idx }
        end
        return true if pieces.empty?
        return false if pieces.length > 12

        placements = []
        shapes.each do |shape|
          masks = {}
          variants(shape).each do |variant|
            max_x = variant.map(&:first).max || 0
            max_y = variant.map(&:last).max || 0
            next if max_x + 1 > w || max_y + 1 > h

            y = 0
            while y <= (h - max_y - 1)
              x = 0
              while x <= (w - max_x - 1)
                mask = 0
                variant.each do |dx, dy|
                  cx = x + dx
                  cy = y + dy
                  bit = (cy * w) + cx
                  mask |= (1 << bit)
                end
                masks[mask] = true
                x += 1
              end
              y += 1
            end
          end
          placements << masks.keys.sort
        end

        pieces.sort_by! { |shape_idx| placements[shape_idx].length }
        memo = {}

        dfs = lambda do |piece_idx, occupied|
          return true if piece_idx == pieces.length

          key = [piece_idx, occupied]
          return memo[key] if memo.key?(key)

          shape_idx = pieces[piece_idx]
          placements[shape_idx].each do |mask|
            next unless (occupied & mask).zero?

            if dfs.call(piece_idx + 1, occupied | mask)
              memo[key] = true
              return true
            end
          end

          memo[key] = false
          false
        end

        dfs.call(0, 0)
      end

      def solve_part1(input)
        shapes, regions = parse_input(input)
        count = 0

        regions.each do |w, h, counts|
          total_area = counts.each_with_index.sum { |c, i| c * shapes[i][:area] }
          fits = if w * h <= 64 && counts.sum <= 12
            can_fit_exact?(w, h, shapes, counts)
          else
            total_area <= w * h
          end
          count += 1 if fits
        end

        count
      end
    end
  end
end
