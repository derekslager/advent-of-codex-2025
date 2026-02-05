#include "aoc/days/day11.hpp"

#include <algorithm>
#include <cstddef>
#include <cstdint>
#include <sstream>
#include <string>
#include <string_view>
#include <tuple>
#include <unordered_map>
#include <utility>
#include <vector>

namespace aoc::day11 {
namespace {

using AdjList = std::vector<std::vector<std::size_t>>;

struct Graph {
    AdjList adj;
    std::unordered_map<std::string, std::size_t> index;
};

Graph parse_graph(std::string_view input) {
    std::vector<std::pair<std::string, std::vector<std::string>>> entries;
    std::vector<std::string> names;

    std::size_t start = 0;
    while (start <= input.size()) {
        const auto end = input.find('\n', start);
        const auto line_end = end == std::string_view::npos ? input.size() : end;
        std::string line(input.substr(start, line_end - start));
        if (!line.empty() && line.back() == '\r') {
            line.pop_back();
        }

        if (!line.empty()) {
            const auto colon = line.find(':');
            std::string name = colon == std::string::npos ? line : line.substr(0, colon);
            std::string rhs = colon == std::string::npos ? "" : line.substr(colon + 1);

            auto trim = [](std::string& s) {
                const auto first = s.find_first_not_of(" \t\r");
                if (first == std::string::npos) {
                    s.clear();
                    return;
                }
                const auto last = s.find_last_not_of(" \t\r");
                s = s.substr(first, last - first + 1);
            };

            trim(name);
            trim(rhs);

            std::vector<std::string> outputs;
            std::istringstream iss(rhs);
            std::string token;
            while (iss >> token) {
                outputs.push_back(token);
                names.push_back(token);
            }

            entries.emplace_back(name, outputs);
            names.push_back(name);
        }

        if (end == std::string_view::npos) {
            break;
        }
        start = end + 1;
    }

    std::sort(names.begin(), names.end());
    names.erase(std::unique(names.begin(), names.end()), names.end());

    std::unordered_map<std::string, std::size_t> index;
    index.reserve(names.size());
    for (std::size_t i = 0; i < names.size(); ++i) {
        index[names[i]] = i;
    }

    AdjList adj(names.size());
    for (const auto& [name, outputs] : entries) {
        const auto from = index.at(name);
        for (const auto& out : outputs) {
            adj[from].push_back(index.at(out));
        }
    }

    return {std::move(adj), std::move(index)};
}

unsigned __int128 count_paths(
    std::size_t node,
    std::size_t target,
    const AdjList& adj,
    std::unordered_map<std::size_t, unsigned __int128>& memo
) {
    if (node == target) {
        return 1;
    }

    if (const auto it = memo.find(node); it != memo.end()) {
        return it->second;
    }

    unsigned __int128 total = 0;
    for (const auto next : adj[node]) {
        total += count_paths(next, target, adj, memo);
    }

    memo[node] = total;
    return total;
}

struct Key {
    std::size_t node;
    std::uint8_t flags;

    bool operator==(const Key& other) const {
        return node == other.node && flags == other.flags;
    }
};

struct KeyHash {
    std::size_t operator()(const Key& key) const {
        return (key.node << 2U) ^ key.flags;
    }
};

unsigned __int128 count_paths_with_flags(
    std::size_t node,
    std::size_t target,
    const AdjList& adj,
    std::size_t dac,
    std::size_t fft,
    std::uint8_t flags,
    std::unordered_map<Key, unsigned __int128, KeyHash>& memo
) {
    auto local_flags = flags;
    if (node == dac) {
        local_flags = static_cast<std::uint8_t>(local_flags | 1U);
    }
    if (node == fft) {
        local_flags = static_cast<std::uint8_t>(local_flags | 2U);
    }

    if (node == target) {
        return local_flags == 3 ? 1 : 0;
    }

    const Key key{node, local_flags};
    if (const auto it = memo.find(key); it != memo.end()) {
        return it->second;
    }

    unsigned __int128 total = 0;
    for (const auto next : adj[node]) {
        total += count_paths_with_flags(next, target, adj, dac, fft, local_flags, memo);
    }

    memo[key] = total;
    return total;
}

}  // namespace

unsigned __int128 solve_part1(std::string_view input) {
    const auto [adj, index] = parse_graph(input);
    const auto start = index.at("you");
    const auto target = index.at("out");

    std::unordered_map<std::size_t, unsigned __int128> memo;
    return count_paths(start, target, adj, memo);
}

unsigned __int128 solve_part2(std::string_view input) {
    const auto [adj, index] = parse_graph(input);
    const auto start = index.at("svr");
    const auto target = index.at("out");
    const auto dac = index.at("dac");
    const auto fft = index.at("fft");

    std::unordered_map<Key, unsigned __int128, KeyHash> memo;
    return count_paths_with_flags(start, target, adj, dac, fft, 0, memo);
}

}  // namespace aoc::day11
