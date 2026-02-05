# frozen_string_literal: true

module Aoc2025
  module Days
    module Day11
      module_function

      def parse_graph(input)
        entries = []
        names = []

        input.each_line do |line|
          text = line.strip
          next if text.empty?

          parts = text.split(":", 2)
          name = parts[0].strip
          outputs = (parts[1] || "").split.map(&:strip)
          entries << [name, outputs]
          names << name
          names.concat(outputs)
        end

        names.sort!.uniq!
        index = {}
        names.each_with_index { |name, i| index[name] = i }

        adj = Array.new(names.length) { [] }
        entries.each do |name, outputs|
          from = index[name]
          outputs.each do |output|
            adj[from] << index[output]
          end
        end

        [adj, index]
      end

      def count_paths(node, target, adj, memo)
        return 1 if node == target
        return memo[node] if memo.key?(node)

        total = 0
        adj[node].each { |next_node| total += count_paths(next_node, target, adj, memo) }
        memo[node] = total
      end

      def count_paths_with_flags(node, target, adj, dac, fft, flags, memo)
        flags |= 1 if node == dac
        flags |= 2 if node == fft

        return(flags == 3 ? 1 : 0) if node == target

        key = [node, flags]
        return memo[key] if memo.key?(key)

        total = 0
        adj[node].each do |next_node|
          total += count_paths_with_flags(next_node, target, adj, dac, fft, flags, memo)
        end
        memo[key] = total
      end

      def solve_part1(input)
        adj, index = parse_graph(input)
        start = index.fetch("you")
        target = index.fetch("out")
        count_paths(start, target, adj, {})
      end

      def solve_part2(input)
        adj, index = parse_graph(input)
        start = index.fetch("svr")
        target = index.fetch("out")
        dac = index.fetch("dac")
        fft = index.fetch("fft")
        count_paths_with_flags(start, target, adj, dac, fft, 0, {})
      end
    end
  end
end
