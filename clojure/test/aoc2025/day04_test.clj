(ns aoc2025.day04-test
  (:require [clojure.test :refer :all]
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
