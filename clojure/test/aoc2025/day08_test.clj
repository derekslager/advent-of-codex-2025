(ns aoc2025.day08-test
  (:require [clojure.test :refer :all]
            [clojure.java.io :as io]
            [aoc2025.day08 :as day08]))

(def sample-input
  (str "162,817,812\n"
       "57,618,57\n"
       "906,360,560\n"
       "592,479,940\n"
       "352,342,300\n"
       "466,668,158\n"
       "542,29,236\n"
       "431,825,988\n"
       "739,650,466\n"
       "52,470,668\n"
       "216,146,977\n"
       "819,987,18\n"
       "117,168,530\n"
       "805,96,715\n"
       "346,949,466\n"
       "970,615,88\n"
       "941,993,340\n"
       "862,61,35\n"
       "984,92,344\n"
       "425,690,689\n"))

(deftest example-part1
  (let [pts (day08/parse-input sample-input)]
    (is (= 40 (day08/part1 pts 10)))))

(deftest example-part2
  (let [pts (day08/parse-input sample-input)]
    (is (= 25272 (day08/part2 pts)))))

(deftest full-input
  (let [pts (day08/parse-input (slurp (io/file "../resources/day8-input.txt")))
        p1 (day08/part1 pts)
        p2 (day08/part2 pts)]
    (is (integer? p1))
    (is (integer? p2))
    (is (<= 0 p1))
    (is (<= 0 p2))))
