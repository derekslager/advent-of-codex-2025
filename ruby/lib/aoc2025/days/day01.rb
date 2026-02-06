# frozen_string_literal: true

module Aoc2025
  module Days
    module Day01
      module_function

      def parse(input)
        input.each_line.each_with_object([]) do |line, moves|
          text = line.strip
          next if text.empty?

          direction = text[0]
          distance = text[1..].to_i
          moves << [direction, distance]
        end
      end

      def solve_part1(input)
        pos = 50
        hits = 0

        parse(input).each do |direction, distance|
          delta = direction == "L" ? -distance : distance
          pos = (pos + delta) % 100
          hits += 1 if pos.zero?
        end

        hits
      end

      def solve_part2(input)
        pos = 50
        hits = 0

        parse(input).each do |direction, distance|
          k = if direction == "L"
            pos % 100
          else
            (100 - pos) % 100
          end

          first = k.zero? ? 100 : k
          if distance >= first
            hits += 1 + ((distance - first) / 100)
          end

          delta = direction == "L" ? -distance : distance
          pos = (pos + delta) % 100
        end

        hits
      end
    end
  end
end
