(ns aoc2025.day07
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [s]
  (->> (str/split-lines s)
       (map str/trim)
       (remove str/blank?)
       vec))

(defn find-start [grid]
  (let [h (count grid)]
    (loop [r 0]
      (when (< r h)
        (let [c (.indexOf ^String (grid r) "S")]
          (if (neg? c)
            (recur (inc r))
            [r c]))))))

(defn part1 [grid]
  (let [[sr sc] (find-start grid)
        h (count grid)
        w (count (first grid))]
    (loop [r (inc sr)
           beams #{sc}
           splits 0]
      (if (or (>= r h) (empty? beams))
        splits
        (let [row ^String (grid r)
              next-beams (reduce (fn [acc c]
                                   (if (or (< c 0) (>= c w))
                                     acc
                                     (if (= (.charAt row c) \^)
                                       (-> acc (conj (dec c)) (conj (inc c)))
                                       (conj acc c))))
                                 #{}
                                 beams)
              split-count (reduce (fn [acc c]
                                    (if (and (<= 0 c) (< c w)
                                             (= (.charAt row c) \^))
                                      (inc acc)
                                      acc))
                                  0
                                  beams)]
          (recur (inc r) next-beams (+ splits split-count)))))))

(defn add-count [m k v]
  (update m k (fnil +' 0N) v))

(defn part2 [grid]
  (let [[sr sc] (find-start grid)
        h (count grid)
        w (count (first grid))]
    (loop [r (inc sr)
           counts {sc 1N}
           finished 0N]
      (if (>= r h)
        (+' finished (reduce +' 0N (vals counts)))
        (let [row ^String (grid r)
              [next-counts finished']
              (reduce (fn [[acc fin] [c cnt]]
                        (cond
                          (or (< c 0) (>= c w))
                          [acc (+' fin cnt)]

                          (= (.charAt row c) \^)
                          [(-> acc
                               (add-count (dec c) cnt)
                               (add-count (inc c) cnt))
                           fin]

                          :else
                          [(add-count acc c cnt) fin]))
                      [{} finished]
                      counts)]
          (recur (inc r) next-counts finished'))))))

(defn -main [& args]
  (let [path (or (first args) "../resources/day7-input.txt")
        grid (parse-input (slurp (io/file path)))]
    (println "Part 1:" (part1 grid))
    (println "Part 2:" (part2 grid))))
