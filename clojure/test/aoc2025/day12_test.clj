(ns aoc2025.day12-test
  (:require [clojure.test :refer :all]
            [clojure.java.io :as io]
            [aoc2025.day12 :as day12]))

(def sample-input
  (str "0:\n"
       "###\n"
       "##.\n"
       "##.\n\n"
       "1:\n"
       "###\n"
       "##.\n"
       ".##\n\n"
       "2:\n"
       ".##\n"
       "###\n"
       "##.\n\n"
       "3:\n"
       "##.\n"
       "###\n"
       "##.\n\n"
       "4:\n"
       "###\n"
       "#..\n"
       "###\n\n"
       "5:\n"
       "###\n"
       ".#.\n"
       "###\n\n"
       "4x4: 0 0 0 0 2 0\n"
       "12x5: 1 0 1 0 2 2\n"
       "12x5: 1 0 1 0 3 2\n"))

(deftest example-part1
  (let [data (day12/parse-input sample-input)]
    (is (= 2 (day12/part1 data)))))

(deftest full-input
  (let [data (day12/parse-input (slurp (io/file "../resources/day12-input.txt")))
        p1 (day12/part1 data)
        n (count (:regions data))]
    (is (integer? p1))
    (is (<= 0 p1 n))))
