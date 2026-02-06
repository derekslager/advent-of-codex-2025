# frozen_string_literal: true

module Aoc2025
  module Days
    module Day09
      module_function

      def parse_points(input)
        input.each_line.each_with_object([]) do |line, points|
          text = line.strip
          next if text.empty?

          x, y = text.split(",").map(&:to_i)
          points << [x, y]
        end
      end

      def build_edges(points)
        vertical_edges = []
        horizontal_edges = []
        i = 0
        while i < points.length
          x1, y1 = points[i]
          x2, y2 = points[(i + 1) % points.length]

          if x1 == x2
            low_y, high_y = [y1, y2].minmax
            vertical_edges << [x1, low_y, high_y]
          else
            low_x, high_x = [x1, x2].minmax
            horizontal_edges << [y1, low_x, high_x]
          end

          i += 1
        end

        [vertical_edges, horizontal_edges]
      end

      def build_edge_indices(vertical_edges, horizontal_edges)
        vertical_by_x = Hash.new { |h, k| h[k] = [] }
        vertical_edges.each do |x, y1, y2|
          vertical_by_x[x] << [y1, y2]
        end

        horizontal_by_y = Hash.new { |h, k| h[k] = [] }
        horizontal_edges.each do |y, x1, x2|
          horizontal_by_y[y] << [x1, x2]
        end

        vertical_sorted = vertical_edges.sort_by { |edge| edge[0] }
        vertical_xs = vertical_sorted.map { |edge| edge[0] }

        horizontal_sorted = horizontal_edges.sort_by { |edge| edge[0] }
        horizontal_ys = horizontal_sorted.map { |edge| edge[0] }

        [
          vertical_by_x,
          horizontal_by_y,
          vertical_sorted,
          vertical_xs,
          horizontal_sorted,
          horizontal_ys
        ]
      end

      def bisect_left(array, value)
        lo = 0
        hi = array.length
        while lo < hi
          mid = (lo + hi) / 2
          if array[mid] < value
            lo = mid + 1
          else
            hi = mid
          end
        end
        lo
      end

      def bisect_right(array, value)
        lo = 0
        hi = array.length
        while lo < hi
          mid = (lo + hi) / 2
          if value < array[mid]
            hi = mid
          else
            lo = mid + 1
          end
        end
        lo
      end

      def point_on_edge?(x, y, vertical_by_x, horizontal_by_y)
        vertical_by_x[x].each do |y1, y2|
          return true if y1 <= y && y <= y2
        end

        horizontal_by_y[y].each do |x1, x2|
          return true if x1 <= x && x <= x2
        end

        false
      end

      def crossings_for_y(y, vertical_edges, cache)
        cached = cache[y]
        return cached if cached

        xs = []
        vertical_edges.each do |x, y1, y2|
          xs << x if y1 <= y && y < y2
        end
        xs.sort!
        cache[y] = xs
      end

      def point_in_polygon?(
        x, y, vertical_edges, vertical_by_x, horizontal_by_y, crossing_cache, inside_cache
      )
        key = [x, y]
        cached = inside_cache[key]
        return cached unless cached.nil?

        if point_on_edge?(x, y, vertical_by_x, horizontal_by_y)
          inside_cache[key] = true
          return true
        end

        xs = crossings_for_y(y, vertical_edges, crossing_cache)
        crossings = xs.length - bisect_right(xs, x)
        inside = crossings.odd?
        inside_cache[key] = inside
        inside
      end

      def rect_contains_only_polygon?(
        x1, x2, y1, y2, vertical_sorted, vertical_xs, horizontal_sorted, horizontal_ys
      )
        v_start = bisect_right(vertical_xs, x1)
        v_end = bisect_left(vertical_xs, x2)
        i = v_start
        while i < v_end
          _x, ey1, ey2 = vertical_sorted[i]
          return false if ey1 < y2 && ey2 > y1
          i += 1
        end

        h_start = bisect_right(horizontal_ys, y1)
        h_end = bisect_left(horizontal_ys, y2)
        j = h_start
        while j < h_end
          _y, ex1, ex2 = horizontal_sorted[j]
          return false if ex1 < x2 && ex2 > x1
          j += 1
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
        vertical_edges, horizontal_edges = build_edges(points)
        (
          vertical_by_x,
          horizontal_by_y,
          vertical_sorted,
          vertical_xs,
          horizontal_sorted,
          horizontal_ys
        ) = build_edge_indices(vertical_edges, horizontal_edges)

        crossing_cache = {}
        inside_cache = {}
        best = 0

        i = 0
        while i < points.length
          j = i + 1
          while j < points.length
            x1, x2 = [points[i][0], points[j][0]].minmax
            y1, y2 = [points[i][1], points[j][1]].minmax
            area = (x2 - x1 + 1) * (y2 - y1 + 1)

            if area <= best
              j += 1
              next
            end

            inside =
              point_in_polygon?(
                x1, y1, vertical_edges, vertical_by_x, horizontal_by_y, crossing_cache, inside_cache
              ) &&
              point_in_polygon?(
                x1, y2, vertical_edges, vertical_by_x, horizontal_by_y, crossing_cache, inside_cache
              ) &&
              point_in_polygon?(
                x2, y1, vertical_edges, vertical_by_x, horizontal_by_y, crossing_cache, inside_cache
              ) &&
              point_in_polygon?(
                x2, y2, vertical_edges, vertical_by_x, horizontal_by_y, crossing_cache, inside_cache
              )

            if inside &&
               rect_contains_only_polygon?(
                 x1, x2, y1, y2, vertical_sorted, vertical_xs, horizontal_sorted, horizontal_ys
               )
              best = area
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
