(ns aoc2025.day01
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-line [line]
  (let [line (str/trim line)
        dir (first line)
        dist (Long/parseLong (subs line 1))]
    [dir dist]))

(defn parse-input [s]
  (->> (str/split-lines s)
       (remove str/blank?)
       (map parse-line)))

(defn step-pos [pos [dir dist]]
  (case dir
    \L (mod (- pos dist) 100)
    \R (mod (+ pos dist) 100)))

(defn part1 [instructions]
  (let [[_ count]
        (reduce (fn [[pos cnt] instr]
                  (let [newpos (step-pos pos instr)
                        cnt' (if (zero? newpos) (inc cnt) cnt)]
                    [newpos cnt']))
                [50 0]
                instructions)]
    count))

(defn zero-hit-count [pos dir dist]
  (let [t (if (= dir \R)
            (mod (- 100 pos) 100)
            (mod pos 100))]
    (cond
      (zero? dist) 0
      (zero? t) (quot dist 100)
      (< dist t) 0
      :else (inc (quot (- dist t) 100)))))

(defn part2 [instructions]
  (let [[_ count]
        (reduce (fn [[pos cnt] [dir dist :as instr]]
                  (let [hits (zero-hit-count pos dir dist)
                        newpos (step-pos pos instr)]
                    [newpos (+ cnt hits)]))
                [50 0]
                instructions)]
    count))

(defn -main [& args]
  (let [path (or (first args) "../resources/day1-input.txt")
        instructions (parse-input (slurp (io/file path)))]
    (println "Part 1:" (part1 instructions))
    (println "Part 2:" (part2 instructions))))
