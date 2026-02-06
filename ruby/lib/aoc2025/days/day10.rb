# frozen_string_literal: true

module Aoc2025
  module Days
    module Day10
      EPSILON = 1e-9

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

      def parsed_lines(input)
        @parsed_cache ||= {}
        cached = @parsed_cache[input]
        return cached if cached

        parsed = input.each_line.each_with_object([]) do |line, rows|
          text = line.strip
          next if text.empty?

          rows << parse_line(text)
        end

        @parsed_cache.clear if @parsed_cache.length >= 8
        @parsed_cache[input] = parsed
        parsed
      end

      def min_presses_lights(lights, buttons)
        width = lights.length
        target = 0
        lights.each_char.with_index do |ch, i|
          target |= (1 << i) if ch == "#"
        end

        masks = buttons.map do |button|
          button.reduce(0) do |mask, idx|
            idx < width ? (mask | (1 << idx)) : mask
          end
        end

        max_state = 1 << width
        dist = Array.new(max_state, -1)
        queue = Array.new(max_state, 0)
        head = 0
        tail = 0

        dist[0] = 0
        queue[tail] = 0
        tail += 1

        while head < tail
          state = queue[head]
          head += 1
          steps = dist[state]
          return steps if state == target

          i = 0
          while i < masks.length
            next_state = state ^ masks[i]
            if dist[next_state] == -1
              dist[next_state] = steps + 1
              queue[tail] = next_state
              tail += 1
            end
            i += 1
          end
        end

        0
      end

      def min_presses_jolts(buttons, targets)
        m = targets.length
        n = buttons.length

        matrix = Array.new(m) { Array.new(n, 0.0) }
        buttons.each_with_index do |button, j|
          button.each do |idx|
            matrix[idx][j] = 1.0
          end
        end
        b = targets.map(&:to_f)

        pivot_cols = Array.new(m)
        row = 0
        col = 0
        while col < n
          break if row >= m

          pivot = nil
          r = row
          while r < m
            if matrix[r][col].abs > EPSILON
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
            if rr != row && matrix[rr][col].abs > EPSILON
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

        rank = row
        r = rank
        while r < m
          all_zero = matrix[r].all? { |value| value.abs <= EPSILON }
          return 0 if all_zero && b[r].abs > EPSILON

          r += 1
        end

        is_pivot = Array.new(n, false)
        pivot_cols.first(rank).each { |pc| is_pivot[pc] = true }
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

        free_cols = (0...n).reject { |cidx| is_pivot[cidx] }
        free_cols.sort_by! { |col_idx| bounds[col_idx] }

        pivot_exprs = []
        r_idx = 0
        while r_idx < rank
          coeffs = Array.new(free_cols.length, 0.0)
          free_cols.each_with_index do |fc, fi|
            coeffs[fi] = matrix[r_idx][fc]
          end
          pivot_exprs << [b[r_idx], coeffs]
          r_idx += 1
        end

        best = sum_targets

        evaluate_leaf = lambda do |v0, v1, v2, free_count, sum_so_far|
          total = sum_so_far
          pivot_exprs.each do |base, coeffs|
            value = base
            value -= coeffs[0] * v0 if free_count >= 1
            value -= coeffs[1] * v1 if free_count >= 2
            value -= coeffs[2] * v2 if free_count >= 3
            return best if value < -EPSILON

            int_value = value.round
            return best if (value - int_value).abs > EPSILON

            total += int_value
            return best if total >= best
          end
          total
        end

        free_count = free_cols.length
        if free_count == 0
          candidate = evaluate_leaf.call(0, 0, 0, 0, 0)
          best = candidate if candidate < best
        elsif free_count == 1
          bound0 = bounds[free_cols[0]]
          v0 = 0
          while v0 <= bound0
            sum0 = v0
            break if sum0 >= best

            candidate = evaluate_leaf.call(v0, 0, 0, 1, sum0)
            best = candidate if candidate < best
            v0 += 1
          end
        elsif free_count == 2
          bound0 = bounds[free_cols[0]]
          bound1 = bounds[free_cols[1]]
          v0 = 0
          while v0 <= bound0
            sum0 = v0
            break if sum0 >= best

            v1 = 0
            while v1 <= bound1
              sum1 = sum0 + v1
              break if sum1 >= best

              candidate = evaluate_leaf.call(v0, v1, 0, 2, sum1)
              best = candidate if candidate < best
              v1 += 1
            end
            v0 += 1
          end
        elsif free_count == 3
          bound0 = bounds[free_cols[0]]
          bound1 = bounds[free_cols[1]]
          bound2 = bounds[free_cols[2]]
          v0 = 0
          while v0 <= bound0
            sum0 = v0
            break if sum0 >= best

            v1 = 0
            while v1 <= bound1
              sum1 = sum0 + v1
              break if sum1 >= best

              v2 = 0
              while v2 <= bound2
                sum2 = sum1 + v2
                break if sum2 >= best

                candidate = evaluate_leaf.call(v0, v1, v2, 3, sum2)
                best = candidate if candidate < best
                v2 += 1
              end
              v1 += 1
            end
            v0 += 1
          end
        else
          free_vals = Array.new(free_count, 0)

          search = lambda do |idx, sum_so_far|
            if idx == free_count
              total = sum_so_far
              pivot_exprs.each do |base, coeffs|
                value = base
                i = 0
                while i < free_count
                  value -= coeffs[i] * free_vals[i]
                  i += 1
                end
                return if value < -EPSILON

                int_value = value.round
                return if (value - int_value).abs > EPSILON

                total += int_value
                return if total >= best
              end
              best = total
              return
            end

            bound = bounds[free_cols[idx]]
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
        end

        best
      end

      def solve_part1(input)
        parsed_lines(input).sum do |lights, buttons, _jolts|
          min_presses_lights(lights, buttons)
        end
      end

      def solve_part2(input)
        parsed_lines(input).sum do |_lights, buttons, jolts|
          min_presses_jolts(buttons, jolts)
        end
      end
    end
  end
end
