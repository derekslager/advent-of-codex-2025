(ns aoc2025.day02-test
  (:require [clojure.test :refer :all]
            [clojure.java.io :as io]
            [aoc2025.day02 :as day02]))

(def sample-input
  (str "11-22,95-115,998-1012,1188511880-1188511890,222220-222224,"
       "1698522-1698528,446443-446449,38593856-38593862,565653-565659,"
       "824824821-824824827,2121212118-2121212124"))

(deftest example-part1
  (let [ranges (day02/parse-input sample-input)]
    (is (= 1227775554 (day02/part1 ranges)))))

(deftest example-part2
  (let [ranges (day02/parse-input sample-input)]
    (is (= 4174379265 (day02/part2 ranges)))))

(deftest full-input
  (let [ranges (day02/parse-input (slurp (io/file "../resources/day2-input.txt")))
        p1 (day02/part1 ranges)
        p2 (day02/part2 ranges)]
    (is (integer? p1))
    (is (integer? p2))
    (is (<= 0 p1 p2))))
