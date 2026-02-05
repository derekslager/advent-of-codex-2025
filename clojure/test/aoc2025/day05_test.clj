(ns aoc2025.day05-test
  (:require [clojure.test :refer :all]
            [clojure.java.io :as io]
            [aoc2025.day05 :as day05]))

(def sample-input
  (str "3-5\n"
       "10-14\n"
       "16-20\n"
       "12-18\n"
       "\n"
       "1\n"
       "5\n"
       "8\n"
       "11\n"
       "17\n"
       "32\n"))

(deftest example-part1
  (let [{:keys [ranges ids]} (day05/parse-input sample-input)]
    (is (= 3 (day05/part1 ranges ids)))))

(deftest example-part2
  (let [{:keys [ranges]} (day05/parse-input sample-input)]
    (is (= 14 (day05/part2 ranges)))))

(deftest full-input
  (let [{:keys [ranges ids]} (day05/parse-input (slurp (io/file "../resources/day5-input.txt")))
        p1 (day05/part1 ranges ids)
        p2 (day05/part2 ranges)]
    (is (integer? p1))
    (is (integer? p2))
    (is (<= 0 p1 p2))))
