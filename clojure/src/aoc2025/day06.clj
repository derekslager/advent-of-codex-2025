(ns aoc2025.day06
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn pad-right [s n]
  (if (>= (count s) n)
    s
    (str s (apply str (repeat (- n (count s)) " ")))))

(defn parse-lines [s]
  (let [lines (str/split-lines s)
        width (apply max 0 (map count lines))]
    (->> lines
         (mapv #(pad-right % width)))))

(defn column-has? [lines col]
  (some (fn [^String line]
          (not= (.charAt line col) \space))
        lines))

(defn segments [lines]
  (let [width (count (first lines))]
    (loop [col 0 segs []]
      (if (>= col width)
        segs
        (if (column-has? lines col)
          (let [end (loop [c col]
                      (if (and (< c width) (column-has? lines c))
                        (recur (inc c))
                        (dec c)))]
            (recur (inc end) (conj segs [col end])))
          (recur (inc col) segs))))))

(defn parse-op [^String line start end]
  (let [opstr (str/trim (subs line start (inc end)))]
    (first opstr)))

(defn numbers-part1 [lines start end]
  (let [rows (butlast lines)]
    (->> rows
         (map (fn [^String line]
                (str/trim (subs line start (inc end)))))
         (remove str/blank?)
         (map #(Long/parseLong %)))))

(defn numbers-part2 [lines start end]
  (let [rows (butlast lines)]
    (->> (range end (dec start) -1)
         (map (fn [col]
                (let [digits (->> rows
                                  (map (fn [^String line]
                                         (.charAt line col)))
                                  (filter #(Character/isDigit ^char %))
                                  (apply str))]
                  (when (seq digits)
                    (Long/parseLong digits)))))
         (remove nil?))))

(defn eval-problem [nums op]
  (case op
    \+ (reduce + nums)
    \* (reduce * nums)))

(defn part1 [lines]
  (let [segs (segments lines)
        op-row (last lines)]
    (reduce +
            (map (fn [[start end]]
                   (let [nums (numbers-part1 lines start end)
                         op (parse-op op-row start end)]
                     (eval-problem nums op)))
                 segs))))

(defn part2 [lines]
  (let [segs (segments lines)
        op-row (last lines)]
    (reduce +
            (map (fn [[start end]]
                   (let [nums (numbers-part2 lines start end)
                         op (parse-op op-row start end)]
                     (eval-problem nums op)))
                 segs))))

(defn -main [& args]
  (let [path (or (first args) "../resources/day6-input.txt")
        lines (parse-lines (slurp (io/file path)))]
    (println "Part 1:" (part1 lines))
    (println "Part 2:" (part2 lines))))
