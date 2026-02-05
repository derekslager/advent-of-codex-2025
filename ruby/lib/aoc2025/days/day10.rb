# frozen_string_literal: true

module Aoc2025
  module Days
    module Day10
      module_function

      def parse_line(line)
        text = line.strip
        l_bracket = text.index("[")
        r_bracket = text.index("]")
        lights = text[(l_bracket + 1)...r_bracket]

        l_brace = text.index("{")
        r_brace = text.index("}")
        jolts = text[(l_brace + 1)...r_brace]
          .split(",")
          .reject { |s| s.strip.empty? }
          .map { |s| s.strip.to_i }

        buttons = []
        idx = r_bracket + 1
        while idx < l_brace
          start_pos = text.index("(", idx)
          break unless start_pos && start_pos < l_brace

          end_pos = text.index(")", start_pos)
          content = text[(start_pos + 1)...end_pos]
          indices = if content.strip.empty?
            []
          else
            content.split(",").map { |s| s.strip.to_i }
          end
          buttons << indices
          idx = end_pos + 1
        end

        [lights, buttons, jolts]
      end

      def min_presses_lights(lights, buttons)
        target = 0
        lights.each_char.with_index do |ch, i|
          target |= (1 << i) if ch == "#"
        end

        masks = buttons.map do |button|
          button.reduce(0) { |mask, idx| mask | (1 << idx) }
        end

        best = (1 << 62)
        n = masks.length
        subset = 0
        limit = 1 << n
        while subset < limit
          value = 0
          count = 0

          i = 0
          while i < n
            if ((subset >> i) & 1) == 1
              value ^= masks[i]
              count += 1
            end
            i += 1
          end

          best = count if value == target && count < best
          subset += 1
        end

        best
      end

      def min_presses_jolts(buttons, targets)
        m = targets.length
        n = buttons.length

        matrix = Array.new(m) { Array.new(n, Rational(0, 1)) }
        buttons.each_with_index do |button, j|
          button.each do |idx|
            matrix[idx][j] = Rational(1, 1)
          end
        end
        b = targets.map { |value| Rational(value, 1) }

        pivot_cols = Array.new(m)
        row = 0
        col = 0
        while col < n
          break if row >= m

          pivot = nil
          r = row
          while r < m
            if matrix[r][col] != 0
              pivot = r
              break
            end
            r += 1
          end
          if pivot.nil?
            col += 1
            next
          end

          if pivot != row
            matrix[pivot], matrix[row] = matrix[row], matrix[pivot]
            b[pivot], b[row] = b[row], b[pivot]
          end

          pivot_val = matrix[row][col]
          c = col
          while c < n
            matrix[row][c] /= pivot_val
            c += 1
          end
          b[row] /= pivot_val

          rr = 0
          while rr < m
            if rr != row && matrix[rr][col] != 0
              factor = matrix[rr][col]
              c2 = col
              while c2 < n
                matrix[rr][c2] -= factor * matrix[row][c2]
                c2 += 1
              end
              b[rr] -= factor * b[row]
            end
            rr += 1
          end

          pivot_cols[row] = col
          row += 1
          col += 1
        end

        r = 0
        while r < m
          all_zero = matrix[r].all?(&:zero?)
          return 0 if all_zero && !b[r].zero?

          r += 1
        end

        is_pivot = Array.new(n, false)
        pivot_cols.compact.each { |pc| is_pivot[pc] = true }
        free_cols = (0...n).reject { |cidx| is_pivot[cidx] }

        pivot_exprs = []
        pivot_cols.each_with_index do |pcol, r_idx|
          next if pcol.nil?

          coeffs = []
          free_cols.each_with_index do |fc, fi|
            coeffs << [fi, matrix[r_idx][fc]] unless matrix[r_idx][fc].zero?
          end
          pivot_exprs << [pcol, b[r_idx], coeffs]
        end

        bounds = Array.new(n, 0)
        sum_targets = targets.sum
        buttons.each_with_index do |button, i|
          if button.empty?
            bounds[i] = 0
            next
          end

          max_value = button.map { |idx| targets[idx] }.min
          bounds[i] = [max_value, sum_targets].min
        end

        best = sum_targets
        free_vals = Array.new(free_cols.length, 0)

        search = lambda do |idx, sum_so_far|
          if idx == free_cols.length
            total = sum_so_far
            pivot_exprs.each do |_pc, base, coeffs|
              value = base
              coeffs.each do |fi, coeff|
                value -= coeff * free_vals[fi]
              end
              return if value.denominator != 1

              int_value = value.numerator
              return if int_value.negative?

              total += int_value
              return if total >= best
            end
            best = total
            return
          end

          col_idx = free_cols[idx]
          bound = bounds[col_idx]
          v = 0
          while v <= bound
            new_sum = sum_so_far + v
            break if new_sum >= best

            free_vals[idx] = v
            search.call(idx + 1, new_sum)
            v += 1
          end
        end

        search.call(0, 0)
        best
      end

      def solve_part1(input)
        input.each_line.sum do |line|
          text = line.strip
          next 0 if text.empty?

          lights, buttons, _jolts = parse_line(text)
          min_presses_lights(lights, buttons)
        end
      end

      def solve_part2(input)
        input.each_line.sum do |line|
          text = line.strip
          next 0 if text.empty?

          _lights, buttons, jolts = parse_line(text)
          min_presses_jolts(buttons, jolts)
        end
      end
    end
  end
end
