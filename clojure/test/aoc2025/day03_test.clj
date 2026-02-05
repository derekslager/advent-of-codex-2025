(ns aoc2025.day03-test
  (:require [clojure.test :refer :all]
            [clojure.java.io :as io]
            [aoc2025.day03 :as day03]))

(def sample-input
  (str "987654321111111\n"
       "811111111111119\n"
       "234234234234278\n"
       "818181911112111\n"))

(deftest example-part1
  (let [banks (day03/parse-input sample-input)]
    (is (= 357 (day03/part1 banks)))))

(deftest example-part2
  (let [banks (day03/parse-input sample-input)]
    (is (= 3121910778619 (day03/part2 banks)))))

(deftest max-subseq-basic
  (is (= [9 8 7] (day03/max-subseq [9 1 8 2 7] 3))))

(deftest full-input
  (let [banks (day03/parse-input (slurp (io/file "../resources/day3-input.txt")))
        p1 (day03/part1 banks)
        p2 (day03/part2 banks)]
    (is (integer? p1))
    (is (integer? p2))
    (is (<= 0 p1 p2))))
