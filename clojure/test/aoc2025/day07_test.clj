(ns aoc2025.day07-test
  (:require [clojure.test :refer :all]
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
