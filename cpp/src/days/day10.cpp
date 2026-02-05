#include "aoc/days/day10.hpp"

#include <algorithm>
#include <cstdint>
#include <functional>
#include <limits>
#include <optional>
#include <stdexcept>
#include <string>
#include <string_view>
#include <tuple>
#include <utility>
#include <vector>

namespace aoc::day10 {
namespace {

__int128 gcd(__int128 a, __int128 b) {
    while (b != 0) {
        const auto t = a % b;
        a = b;
        b = t;
    }
    return a < 0 ? -a : a;
}

struct Frac {
    __int128 num;
    __int128 den;

    static Frac make(__int128 n, __int128 d) {
        if (n == 0) {
            return {0, 1};
        }
        if (d < 0) {
            n = -n;
            d = -d;
        }
        const auto g = gcd(n < 0 ? -n : n, d);
        return {n / g, d / g};
    }

    static Frac from_int(__int128 value) {
        return {value, 1};
    }

    [[nodiscard]] bool is_zero() const {
        return num == 0;
    }

    [[nodiscard]] bool is_integer() const {
        return den == 1 || (num % den) == 0;
    }

    [[nodiscard]] __int128 to_int() const {
        return num / den;
    }
};

Frac operator+(const Frac& a, const Frac& b) {
    return Frac::make(a.num * b.den + b.num * a.den, a.den * b.den);
}

Frac operator-(const Frac& a, const Frac& b) {
    return Frac::make(a.num * b.den - b.num * a.den, a.den * b.den);
}

Frac operator*(const Frac& a, const Frac& b) {
    return Frac::make(a.num * b.num, a.den * b.den);
}

Frac operator/(const Frac& a, const Frac& b) {
    return Frac::make(a.num * b.den, a.den * b.num);
}

struct ParsedLine {
    std::string lights;
    std::vector<std::vector<std::size_t>> buttons;
    std::vector<std::int64_t> jolts;
};

ParsedLine parse_line(std::string_view line_view) {
    const std::string line(line_view);

    const auto l_bracket = line.find('[');
    const auto r_bracket = line.find(']');
    if (l_bracket == std::string::npos || r_bracket == std::string::npos || l_bracket >= r_bracket) {
        throw std::runtime_error("invalid line: missing [..]");
    }

    ParsedLine parsed;
    parsed.lights = line.substr(l_bracket + 1, r_bracket - l_bracket - 1);

    const auto l_brace = line.find('{');
    const auto r_brace = line.find('}');
    if (l_brace == std::string::npos || r_brace == std::string::npos || l_brace >= r_brace) {
        throw std::runtime_error("invalid line: missing {..}");
    }

    {
        std::string jolts_str = line.substr(l_brace + 1, r_brace - l_brace - 1);
        std::size_t start = 0;
        while (start <= jolts_str.size()) {
            const auto end = jolts_str.find(',', start);
            const auto token_end = end == std::string::npos ? jolts_str.size() : end;
            std::string token = jolts_str.substr(start, token_end - start);

            const auto first = token.find_first_not_of(" \t\r");
            if (first != std::string::npos) {
                const auto last = token.find_last_not_of(" \t\r");
                token = token.substr(first, last - first + 1);
                parsed.jolts.push_back(std::stoll(token));
            }

            if (end == std::string::npos) {
                break;
            }
            start = end + 1;
        }
    }

    std::size_t idx = r_bracket + 1;
    while (idx < l_brace) {
        const auto open_pos = line.find('(', idx);
        if (open_pos == std::string::npos || open_pos >= l_brace) {
            break;
        }

        const auto close_pos = line.find(')', open_pos);
        if (close_pos == std::string::npos || close_pos >= l_brace) {
            throw std::runtime_error("invalid button tuple");
        }

        std::vector<std::size_t> indices;
        const auto content = line.substr(open_pos + 1, close_pos - open_pos - 1);
        std::size_t start = 0;
        while (start <= content.size()) {
            const auto end = content.find(',', start);
            const auto token_end = end == std::string::npos ? content.size() : end;
            std::string token = content.substr(start, token_end - start);

            const auto first = token.find_first_not_of(" \t\r");
            if (first != std::string::npos) {
                const auto last = token.find_last_not_of(" \t\r");
                token = token.substr(first, last - first + 1);
                indices.push_back(static_cast<std::size_t>(std::stoull(token)));
            }

            if (end == std::string::npos) {
                break;
            }
            start = end + 1;
        }

        parsed.buttons.push_back(std::move(indices));
        idx = close_pos + 1;
    }

    return parsed;
}

std::uint64_t min_presses_lights(const std::string& lights, const std::vector<std::vector<std::size_t>>& buttons) {
    std::uint64_t target = 0;
    for (std::size_t i = 0; i < lights.size(); ++i) {
        if (lights[i] == '#') {
            target |= (std::uint64_t{1} << i);
        }
    }

    std::vector<std::uint64_t> masks;
    masks.reserve(buttons.size());
    for (const auto& button : buttons) {
        std::uint64_t mask = 0;
        for (const auto idx : button) {
            mask |= (std::uint64_t{1} << idx);
        }
        masks.push_back(mask);
    }

    const auto n = masks.size();
    std::uint64_t best = std::numeric_limits<std::uint64_t>::max();

    const std::uint64_t subset_count = (n >= 63) ? 0 : (std::uint64_t{1} << n);
    for (std::uint64_t subset = 0; subset < subset_count; ++subset) {
        std::uint64_t value = 0;
        std::uint64_t count = 0;

        for (std::size_t i = 0; i < n; ++i) {
            if (((subset >> i) & 1U) != 0U) {
                value ^= masks[i];
                ++count;
            }
        }

        if (value == target && count < best) {
            best = count;
        }
    }

    return best;
}

__int128 min_presses_jolts(
    const std::vector<std::vector<std::size_t>>& buttons,
    const std::vector<std::int64_t>& targets
) {
    const auto m = targets.size();
    const auto n = buttons.size();

    std::vector<std::vector<Frac>> matrix(m, std::vector<Frac>(n, Frac::from_int(0)));
    for (std::size_t j = 0; j < buttons.size(); ++j) {
        for (const auto idx : buttons[j]) {
            matrix[idx][j] = Frac::from_int(1);
        }
    }

    std::vector<Frac> b;
    b.reserve(targets.size());
    for (const auto v : targets) {
        b.push_back(Frac::from_int(v));
    }

    std::vector<std::optional<std::size_t>> pivot_cols(m, std::nullopt);

    std::size_t row = 0;
    for (std::size_t col = 0; col < n && row < m; ++col) {
        std::optional<std::size_t> pivot = std::nullopt;
        for (std::size_t r = row; r < m; ++r) {
            if (!matrix[r][col].is_zero()) {
                pivot = r;
                break;
            }
        }

        if (!pivot.has_value()) {
            continue;
        }

        if (pivot.value() != row) {
            std::swap(matrix[pivot.value()], matrix[row]);
            std::swap(b[pivot.value()], b[row]);
        }

        const auto pivot_value = matrix[row][col];
        for (std::size_t c = col; c < n; ++c) {
            matrix[row][c] = matrix[row][c] / pivot_value;
        }
        b[row] = b[row] / pivot_value;

        for (std::size_t r = 0; r < m; ++r) {
            if (r == row || matrix[r][col].is_zero()) {
                continue;
            }

            const auto factor = matrix[r][col];
            for (std::size_t c = col; c < n; ++c) {
                matrix[r][c] = matrix[r][c] - factor * matrix[row][c];
            }
            b[r] = b[r] - factor * b[row];
        }

        pivot_cols[row] = col;
        ++row;
    }

    for (std::size_t r = 0; r < m; ++r) {
        bool all_zero = true;
        for (const auto& v : matrix[r]) {
            if (!v.is_zero()) {
                all_zero = false;
                break;
            }
        }
        if (all_zero && !b[r].is_zero()) {
            return 0;
        }
    }

    std::vector<bool> is_pivot(n, false);
    for (const auto& pcol : pivot_cols) {
        if (pcol.has_value()) {
            is_pivot[pcol.value()] = true;
        }
    }

    std::vector<std::size_t> free_cols;
    for (std::size_t c = 0; c < n; ++c) {
        if (!is_pivot[c]) {
            free_cols.push_back(c);
        }
    }

    using PivotExpr = std::tuple<std::size_t, Frac, std::vector<std::pair<std::size_t, Frac>>>;
    std::vector<PivotExpr> pivot_exprs;

    for (std::size_t r = 0; r < m; ++r) {
        if (!pivot_cols[r].has_value()) {
            continue;
        }

        std::vector<std::pair<std::size_t, Frac>> coeffs;
        for (std::size_t fi = 0; fi < free_cols.size(); ++fi) {
            const auto fc = free_cols[fi];
            if (!matrix[r][fc].is_zero()) {
                coeffs.emplace_back(fi, matrix[r][fc]);
            }
        }

        pivot_exprs.emplace_back(pivot_cols[r].value(), b[r], std::move(coeffs));
    }

    std::vector<__int128> bounds(n, 0);
    __int128 sum_targets = 0;
    for (const auto v : targets) {
        sum_targets += v;
    }

    for (std::size_t i = 0; i < buttons.size(); ++i) {
        const auto& button = buttons[i];
        if (button.empty()) {
            bounds[i] = 0;
            continue;
        }

        __int128 max_value = std::numeric_limits<__int128>::max();
        for (const auto idx : button) {
            max_value = std::min(max_value, static_cast<__int128>(targets[idx]));
        }
        bounds[i] = std::min(max_value, sum_targets);
    }

    __int128 best = sum_targets;
    std::vector<__int128> free_vals(free_cols.size(), 0);

    std::function<void(std::size_t, __int128)> search = [&](std::size_t idx, __int128 sum_so_far) {
        if (idx == free_cols.size()) {
            __int128 total = sum_so_far;

            for (const auto& [_, base, coeffs] : pivot_exprs) {
                Frac value = base;
                for (const auto& [fi, coeff] : coeffs) {
                    value = value - coeff * Frac::from_int(free_vals[fi]);
                }

                if (!value.is_integer()) {
                    return;
                }

                const auto val = value.to_int();
                if (val < 0) {
                    return;
                }

                total += val;
                if (total >= best) {
                    return;
                }
            }

            best = total;
            return;
        }

        const auto col = free_cols[idx];
        const auto bound = bounds[col];
        for (__int128 v = 0; v <= bound; ++v) {
            const auto new_sum = sum_so_far + v;
            if (new_sum >= best) {
                break;
            }
            free_vals[idx] = v;
            search(idx + 1, new_sum);
        }
    };

    search(0, 0);
    return best;
}

}  // namespace

std::uint64_t solve_part1(std::string_view input) {
    std::uint64_t total = 0;

    std::size_t start = 0;
    while (start <= input.size()) {
        const auto end = input.find('\n', start);
        const auto line_end = end == std::string_view::npos ? input.size() : end;
        std::string_view line = input.substr(start, line_end - start);
        if (!line.empty() && line.back() == '\r') {
            line.remove_suffix(1);
        }

        if (!line.empty()) {
            const auto parsed = parse_line(line);
            total += min_presses_lights(parsed.lights, parsed.buttons);
        }

        if (end == std::string_view::npos) {
            break;
        }
        start = end + 1;
    }

    return total;
}

__int128 solve_part2(std::string_view input) {
    __int128 total = 0;

    std::size_t start = 0;
    while (start <= input.size()) {
        const auto end = input.find('\n', start);
        const auto line_end = end == std::string_view::npos ? input.size() : end;
        std::string_view line = input.substr(start, line_end - start);
        if (!line.empty() && line.back() == '\r') {
            line.remove_suffix(1);
        }

        if (!line.empty()) {
            const auto parsed = parse_line(line);
            total += min_presses_jolts(parsed.buttons, parsed.jolts);
        }

        if (end == std::string_view::npos) {
            break;
        }
        start = end + 1;
    }

    return total;
}

}  // namespace aoc::day10
