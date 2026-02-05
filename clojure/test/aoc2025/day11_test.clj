(ns aoc2025.day11-test
  (:require [clojure.test :refer :all]
            [clojure.java.io :as io]
            [aoc2025.day11 :as day11]))

(def sample-input-1
  (str "aaa: you hhh\n"
       "you: bbb ccc\n"
       "bbb: ddd eee\n"
       "ccc: ddd eee fff\n"
       "ddd: ggg\n"
       "eee: out\n"
       "fff: out\n"
       "ggg: out\n"
       "hhh: ccc fff iii\n"
       "iii: out\n"))

(def sample-input-2
  (str "svr: aaa bbb\n"
       "aaa: fft\n"
       "fft: ccc\n"
       "bbb: tty\n"
       "tty: ccc\n"
       "ccc: ddd eee\n"
       "ddd: hub\n"
       "hub: fff\n"
       "eee: dac\n"
       "dac: fff\n"
       "fff: ggg hhh\n"
       "ggg: out\n"
       "hhh: out\n"))

(deftest example-part1
  (let [graph (day11/parse-input sample-input-1)]
    (is (= 5 (day11/part1 graph)))))

(deftest example-part2
  (let [graph (day11/parse-input sample-input-2)]
    (is (= 2 (day11/part2 graph)))))

(deftest full-input
  (let [graph (day11/parse-input (slurp (io/file "../resources/day11-input.txt")))
        p1 (day11/part1 graph)
        p2 (day11/part2 graph)]
    (is (integer? p1))
    (is (integer? p2))
    (is (<= 0 p1))
    (is (<= 0 p2))))
