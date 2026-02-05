(ns aoc2025.day09-test
  (:require [clojure.test :refer :all]
            [clojure.java.io :as io]
            [aoc2025.day09 :as day09]))

(def sample-input
  (str "7,1\n"
       "11,1\n"
       "11,7\n"
       "9,7\n"
       "9,5\n"
       "2,5\n"
       "2,3\n"
       "7,3\n"))

(deftest example-part1
  (let [pts (day09/parse-input sample-input)]
    (is (= 50 (day09/part1 pts)))))

(deftest example-part2
  (let [pts (day09/parse-input sample-input)]
    (is (= 24 (day09/part2 pts)))))

(deftest full-input
  (let [pts (day09/parse-input (slurp (io/file "../resources/day9-input.txt")))
        p1 (day09/part1 pts)
        p2 (day09/part2 pts)]
    (is (integer? p1))
    (is (integer? p2))
    (is (<= 0 p2 p1))))
