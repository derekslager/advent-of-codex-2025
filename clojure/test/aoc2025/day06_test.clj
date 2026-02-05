(ns aoc2025.day06-test
  (:require [clojure.test :refer :all]
            [aoc2025.day06 :as day06]))

(def sample-input
  (str "123 328  51 64\n"
       " 45 64  387 23\n"
       "  6 98  215 314\n"
       "*   +   *   +\n"))

(deftest example-part1
  (let [lines (day06/parse-lines sample-input)]
    (is (= 4277556 (day06/part1 lines)))))

(deftest example-part2
  (let [lines (day06/parse-lines sample-input)]
    (is (= 3263827 (day06/part2 lines)))))
