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
          parent = @parent
          while parent[x] != x
            parent[x] = parent[parent[x]]
            x = parent[x]
          end
          x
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
        input.each_line.each_with_object([]) do |line, points|
          text = line.strip
          next if text.empty?

          x, y, z = text.split(",").map(&:to_i)
          points << [x, y, z]
        end
      end

      def build_edges(points)
        n = points.length
        index_bits = [1, (n - 1).bit_length].max
        index_mask = (1 << index_bits) - 1
        pair_shift = index_bits * 2
        edges = Array.new(n * (n - 1) / 2)
        edge_idx = 0
        i = 0
        while i < n - 1
          x1, y1, z1 = points[i]
          j = i + 1
          while j < n
            x2, y2, z2 = points[j]
            dx = x1 - x2
            dy = y1 - y2
            dz = z1 - z2
            dist2 = (dx * dx) + (dy * dy) + (dz * dz)
            edges[edge_idx] = (dist2 << pair_shift) | (i << index_bits) | j
            edge_idx += 1
            j += 1
          end
          i += 1
        end
        edges.sort!
        [edges, index_bits, index_mask]
      end

      def precompute(input)
        @precompute_cache ||= {}
        cached = @precompute_cache[input]
        return cached if cached

        points = parse_points(input)
        x_coords = points.map { |point| point[0] }
        edges, index_bits, index_mask = build_edges(points)
        entry = [x_coords, edges, index_bits, index_mask]
        @precompute_cache.clear if @precompute_cache.length >= 8
        @precompute_cache[input] = entry
        entry
      end

      def solve_part1_with_limit(input, limit)
        x_coords, edges, index_bits, index_mask = precompute(input)
        dsu = Dsu.new(x_coords.length)

        max_i = [limit, edges.length].min
        i = 0
        while i < max_i
          edge = edges[i]
          a = (edge >> index_bits) & index_mask
          b = edge & index_mask
          dsu.union(a, b)
          i += 1
        end

        sizes = []
        x_coords.length.times do |i|
          sizes << dsu.size[i] if dsu.find(i) == i
        end
        sizes.sort!.reverse!
        sizes.first(3).reduce(1, :*)
      end

      def solve_part1(input)
        solve_part1_with_limit(input, 1000)
      end

      def solve_part2(input)
        x_coords, edges, index_bits, index_mask = precompute(input)
        dsu = Dsu.new(x_coords.length)

        edges.each do |edge|
          a = (edge >> index_bits) & index_mask
          b = edge & index_mask
          if dsu.union(a, b) && dsu.components == 1
            return x_coords[a] * x_coords[b]
          end
        end

        0
      end
    end
  end
end
