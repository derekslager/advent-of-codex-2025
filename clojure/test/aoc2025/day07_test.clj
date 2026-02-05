(ns aoc2025.day07-test
  (:require [clojure.test :refer :all]
            [clojure.java.io :as io]
            [aoc2025.day07 :as day07]))

(def sample-input
  (str ".......S.......\n"
       "...............\n"
       ".......^.......\n"
       "...............\n"
       "......^.^......\n"
       "...............\n"
       ".....^.^.^.....\n"
       "...............\n"
       "....^.^...^....\n"
       "...............\n"
       "...^.^...^.^...\n"
       "...............\n"
       "..^...^.....^..\n"
       "...............\n"
       ".^.^.^.^.^...^.\n"
       "...............\n"))

(deftest example-part1
  (let [grid (day07/parse-input sample-input)]
    (is (= 21 (day07/part1 grid)))))

(deftest example-part2
  (let [grid (day07/parse-input sample-input)]
    (is (= 40 (day07/part2 grid)))))

(deftest full-input
  (let [grid (day07/parse-input (slurp (io/file "../resources/day7-input.txt")))
        p1 (day07/part1 grid)
        p2 (day07/part2 grid)]
    (is (integer? p1))
    (is (integer? p2))
    (is (<= 0 p1))
    (is (<= 0 p2))))
