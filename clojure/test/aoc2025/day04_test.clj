(ns aoc2025.day04-test
  (:require [clojure.test :refer :all]
            [clojure.java.io :as io]
            [aoc2025.day04 :as day04]))

(def sample-input
  (str "..@@.@@@@.\n"
       "@@@.@.@.@@\n"
       "@@@@@.@.@@\n"
       "@.@@@@..@.\n"
       "@@.@@@@.@@\n"
       ".@@@@@@@.@\n"
       ".@.@.@.@@@\n"
       "@.@@@.@@@@\n"
       ".@@@@@@@@.\n"
       "@.@.@@@.@.\n"))

(deftest example-part1
  (let [grid (day04/parse-input sample-input)]
    (is (= 13 (day04/part1 grid)))))

(deftest example-part2
  (let [grid (day04/parse-input sample-input)]
    (is (= 43 (day04/part2 grid)))))

(deftest full-input
  (let [grid (day04/parse-input (slurp (io/file "../resources/day4-input.txt")))
        p1 (day04/part1 grid)
        p2 (day04/part2 grid)]
    (is (integer? p1))
    (is (integer? p2))
    (is (<= 0 p1 p2))))
