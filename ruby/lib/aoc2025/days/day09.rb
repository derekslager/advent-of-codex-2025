# frozen_string_literal: true

module Aoc2025
  module Days
    module Day09
      module_function

      def parse_points(input)
        input.each_line.filter_map do |line|
          text = line.strip
          next if text.empty?

          x, y = text.split(",").map(&:to_i)
          [x, y]
        end
      end

      def build_edges(points)
        edges = []
        i = 0
        while i < points.length
          a = points[i]
          b = points[(i + 1) % points.length]
          edges << {
            x1: a[0],
            y1: a[1],
            x2: b[0],
            y2: b[1],
            vertical: a[0] == b[0]
          }
          i += 1
        end
        edges
      end

      def point_on_edge?(point, edge)
        px, py = point
        if edge[:vertical]
          return false unless px == edge[:x1]

          y1, y2 = [edge[:y1], edge[:y2]].minmax
          py >= y1 && py <= y2
        else
          return false unless py == edge[:y1]

          x1, x2 = [edge[:x1], edge[:x2]].minmax
          px >= x1 && px <= x2
        end
      end

      def point_in_polygon?(point, edges)
        return true if edges.any? { |edge| point_on_edge?(point, edge) }

        px, py = point
        crossings = 0

        edges.each do |edge|
          next unless edge[:vertical]

          x = edge[:x1]
          y1, y2 = [edge[:y1], edge[:y2]].minmax
          crossings += 1 if py >= y1 && py < y2 && px < x
        end

        crossings.odd?
      end

      def rect_contains_only_polygon?(rect, edges)
        x1, x2, y1, y2 = rect

        edges.each do |edge|
          if edge[:vertical]
            x = edge[:x1]
            if x1 < x && x < x2
              ey1, ey2 = [edge[:y1], edge[:y2]].minmax
              overlap = ey1 < y2 && ey2 > y1
              return false if overlap
            end
          else
            y = edge[:y1]
            if y1 < y && y < y2
              ex1, ex2 = [edge[:x1], edge[:x2]].minmax
              overlap = ex1 < x2 && ex2 > x1
              return false if overlap
            end
          end
        end

        true
      end

      def solve_part1(input)
        points = parse_points(input)
        best = 0

        i = 0
        while i < points.length
          j = i + 1
          while j < points.length
            dx = (points[i][0] - points[j][0]).abs + 1
            dy = (points[i][1] - points[j][1]).abs + 1
            area = dx * dy
            best = area if area > best
            j += 1
          end
          i += 1
        end

        best
      end

      def solve_part2(input)
        points = parse_points(input)
        edges = build_edges(points)
        best = 0

        i = 0
        while i < points.length
          j = i + 1
          while j < points.length
            x1, x2 = [points[i][0], points[j][0]].minmax
            y1, y2 = [points[i][1], points[j][1]].minmax
            area = (x2 - x1 + 1) * (y2 - y1 + 1)

            if area > best
              corners = [[x1, y1], [x1, y2], [x2, y1], [x2, y2]]
              if corners.all? { |point| point_in_polygon?(point, edges) } &&
                 rect_contains_only_polygon?([x1, x2, y1, y2], edges)
                best = area
              end
            end

            j += 1
          end
          i += 1
        end

        best
      end
    end
  end
end
