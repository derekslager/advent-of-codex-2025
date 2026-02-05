(ns aoc2025.day01-test
  (:require [clojure.test :refer :all]
            [clojure.java.io :as io]
            [aoc2025.day01 :as day01]))

(def sample-input
  (str "L68\n"
       "L30\n"
       "R48\n"
       "L5\n"
       "R60\n"
       "L55\n"
       "L1\n"
       "L99\n"
       "R14\n"
       "L82\n"))

(deftest example-part1
  (let [instructions (day01/parse-input sample-input)]
    (is (= 3 (day01/part1 instructions)))))

(deftest example-part2
  (let [instructions (day01/parse-input sample-input)]
    (is (= 6 (day01/part2 instructions)))))

(deftest part2-large-rotation
  (testing "R1000 from 50 hits 0 ten times"
    (is (= 10 (day01/zero-hit-count 50 \R 1000)))))

(deftest full-input
  (let [instructions (day01/parse-input (slurp (io/file "../resources/day1-input.txt")))
        p1 (day01/part1 instructions)
        p2 (day01/part2 instructions)]
    (is (integer? p1))
    (is (integer? p2))
    (is (<= 0 p1 p2))))
