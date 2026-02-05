(ns aoc2025.day11
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [s]
  (->> (str/split-lines s)
       (map str/trim)
       (remove str/blank?)
       (map (fn [line]
              (let [[_ node outs] (re-matches #"([A-Za-z0-9_-]+):\s*(.*)" line)
                    outs (if (str/blank? outs) [] (str/split outs #"\s+"))]
                [node (vec outs)])))
       (into {})))

(defn count-paths [graph start target]
  (let [memo (atom {})]
    (letfn [(dfs [node]
              (if (= node target)
                1N
                (if-let [v (get @memo node)]
                  v
                  (let [sum (reduce (fn [acc nxt] (+' acc (dfs nxt))) 0N (get graph node []))]
                    (swap! memo assoc node sum)
                    sum))))]
      (dfs start))))

(defn count-paths-with [graph start target must-a must-b]
  (let [memo (atom {})]
    (letfn [(dfs [node seen-a seen-b]
              (let [seen-a (or seen-a (= node must-a))
                    seen-b (or seen-b (= node must-b))]
                (if (= node target)
                  (if (and seen-a seen-b) 1N 0N)
                  (let [key [node seen-a seen-b]]
                    (if-let [v (get @memo key)]
                      v
                      (let [sum (reduce (fn [acc nxt] (+' acc (dfs nxt seen-a seen-b)))
                                        0N
                                        (get graph node []))]
                        (swap! memo assoc key sum)
                        sum))))))]
      (dfs start false false))))

(defn part1 [graph]
  (count-paths graph "you" "out"))

(defn part2 [graph]
  (count-paths-with graph "svr" "out" "dac" "fft"))

(defn -main [& args]
  (let [path (or (first args) "../resources/day11-input.txt")
        graph (parse-input (slurp (io/file path)))]
    (println "Part 1:" (part1 graph))
    (println "Part 2:" (part2 graph))))
