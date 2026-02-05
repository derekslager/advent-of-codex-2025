(ns aoc2025.day05
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [s]
  (let [[ranges-block ids-block] (str/split s #"\n\n")
        ranges (->> (str/split-lines ranges-block)
                    (map str/trim)
                    (remove str/blank?)
                    (map (fn [line]
                           (let [[a b] (str/split line #"-")]
                             [(Long/parseLong a) (Long/parseLong b)])))
                    vec)
        ids (->> (str/split-lines (or ids-block ""))
                 (map str/trim)
                 (remove str/blank?)
                 (map #(Long/parseLong %))
                 vec)]
    {:ranges ranges :ids ids}))

(defn merge-ranges [ranges]
  (let [sorted (sort-by first ranges)]
    (reduce (fn [acc [s e]]
              (if (empty? acc)
                [[s e]]
                (let [[ls le] (peek acc)]
                  (if (<= s (inc le))
                    (conj (pop acc) [ls (max le e)])
                    (conj acc [s e])))))
            []
            sorted)))

(defn in-any-range? [ranges x]
  (let [n (count ranges)]
    (loop [lo 0 hi n candidate -1]
      (if (< lo hi)
        (let [mid (quot (+ lo hi) 2)
              [s _] (ranges mid)]
          (if (<= s x)
            (recur (inc mid) hi mid)
            (recur lo mid candidate)))
        (if (neg? candidate)
          false
          (<= x (second (ranges candidate))))))))

(defn part1 [ranges ids]
  (let [merged (vec (merge-ranges ranges))]
    (reduce (fn [acc x]
              (if (in-any-range? merged x)
                (inc acc)
                acc))
            0
            ids)))

(defn part2 [ranges]
  (let [merged (merge-ranges ranges)]
    (reduce (fn [acc [s e]]
              (+ acc (- (inc e) s)))
            0
            merged)))

(defn -main [& args]
  (let [path (or (first args) "../resources/day5-input.txt")
        {:keys [ranges ids]} (parse-input (slurp (io/file path)))]
    (println "Part 1:" (part1 ranges ids))
    (println "Part 2:" (part2 ranges))))
