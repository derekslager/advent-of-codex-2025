# frozen_string_literal: true

module Aoc2025
  module Days
    module Day08
      class Dsu
        attr_reader :size, :components

        def initialize(n)
          @parent = Array.new(n) { |i| i }
          @size = Array.new(n, 1)
          @components = n
        end

        def find(x)
          if @parent[x] != x
            @parent[x] = find(@parent[x])
          end
          @parent[x]
        end

        def union(a, b)
          ra = find(a)
          rb = find(b)
          return false if ra == rb

          if @size[ra] < @size[rb]
            ra, rb = rb, ra
          end
          @parent[rb] = ra
          @size[ra] += @size[rb]
          @components -= 1
          true
        end
      end

      module_function

      def parse_points(input)
        input.each_line.filter_map do |line|
          text = line.strip
          next if text.empty?

          x, y, z = text.split(",").map(&:to_i)
          [x, y, z]
        end
      end

      def build_edges(points)
        edges = []
        i = 0
        while i < points.length
          j = i + 1
          while j < points.length
            dx = points[i][0] - points[j][0]
            dy = points[i][1] - points[j][1]
            dz = points[i][2] - points[j][2]
            dist2 = (dx * dx) + (dy * dy) + (dz * dz)
            edges << [dist2, i, j]
            j += 1
          end
          i += 1
        end
        edges.sort_by { |dist2, a, b| [dist2, a, b] }
      end

      def solve_part1_with_limit(input, limit)
        points = parse_points(input)
        edges = build_edges(points)
        dsu = Dsu.new(points.length)

        edges.first(limit).each do |_dist2, a, b|
          dsu.union(a, b)
        end

        sizes = []
        points.length.times do |i|
          sizes << dsu.size[i] if dsu.find(i) == i
        end
        sizes.sort!.reverse!
        sizes.first(3).reduce(1, :*)
      end

      def solve_part1(input)
        solve_part1_with_limit(input, 1000)
      end

      def solve_part2(input)
        points = parse_points(input)
        edges = build_edges(points)
        dsu = Dsu.new(points.length)

        edges.each do |_dist2, a, b|
          if dsu.union(a, b) && dsu.components == 1
            return points[a][0] * points[b][0]
          end
        end

        0
      end
    end
  end
end
