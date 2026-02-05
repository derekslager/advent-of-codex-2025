(ns aoc2025.day03
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [s]
  (->> (str/split-lines s)
       (map str/trim)
       (remove str/blank?)
       (mapv (fn [line]
               (mapv #(- (int %) 48) line)))))

(defn max-two-digit [digits]
  (let [n (count digits)
        lastd (digits (dec n))]
    (loop [i (- n 2)
           max-suffix lastd
           best -1]
      (if (< i 0)
        best
        (let [d1 (digits i)
              cand (+ (* 10 d1) max-suffix)
              best' (max best cand)
              max-suffix' (max max-suffix d1)]
          (recur (dec i) max-suffix' best'))))))

(defn max-subseq [digits k]
  (let [n (count digits)]
    (loop [i 0 stack []]
      (if (= i n)
        (subvec (vec stack) 0 k)
        (let [d (digits i)
              remaining (- n i 1)
              stack' (loop [stack stack]
                       (if (and (seq stack)
                                (< (peek stack) d)
                                (>= (+ (count stack) remaining) k))
                         (recur (pop stack))
                         stack))
              stack'' (if (< (count stack') k) (conj stack' d) stack')]
          (recur (inc i) stack''))))))

(defn digits->long [digits]
  (reduce (fn [acc d] (+ (* acc 10) d)) 0 digits))

(defn part1 [banks]
  (reduce + (map max-two-digit banks)))

(defn part2 [banks]
  (reduce + (map (fn [digits]
                   (digits->long (max-subseq digits 12)))
                 banks)))

(defn -main [& args]
  (let [path (or (first args) "../resources/day3-input.txt")
        banks (parse-input (slurp (io/file path)))]
    (println "Part 1:" (part1 banks))
    (println "Part 2:" (part2 banks))))
