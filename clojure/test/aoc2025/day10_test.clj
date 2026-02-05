(ns aoc2025.day10-test
  (:require [clojure.test :refer :all]
            [aoc2025.day10 :as day10]))

(def sample-input
  (str "[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}\n"
       "[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}\n"
       "[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}\n"))

(deftest example-part1
  (let [machines (day10/parse-input sample-input)]
    (is (= 7 (day10/part1 machines)))))

(deftest example-part2
  (let [machines (day10/parse-input sample-input)]
    (is (= 33 (day10/part2 machines)))))
