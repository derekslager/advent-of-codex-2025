# frozen_string_literal: true

module Aoc2025
  module Days
    module_function

    def load_day(day)
      day_num = Integer(day)
      day_suffix = format("%02d", day_num)
      require "aoc2025/days/day#{day_suffix}"
      const_get("Day#{day_suffix}")
    rescue LoadError, NameError => e
      raise ArgumentError, "day #{day_num} is not implemented (#{e.class}: #{e.message})"
    end
  end
end
