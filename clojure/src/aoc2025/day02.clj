(ns aoc2025.day02
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [s]
  (->> (str/split s #",")
       (map str/trim)
       (remove str/blank?)
       (mapv (fn [part]
               (let [[a b] (str/split part #"-")
                     x (Long/parseLong a)
                     y (Long/parseLong b)]
                 (if (<= x y) [x y] [y x]))))))

(defn pow10s [max-len]
  (vec (take (inc max-len) (iterate #(* 10 %) 1))))

(defn lower-bound [v x]
  (loop [lo 0 hi (count v)]
    (if (< lo hi)
      (let [mid (quot (+ lo hi) 2)]
        (if (< (v mid) x)
          (recur (inc mid) hi)
          (recur lo mid)))
      lo)))

(defn upper-bound [v x]
  (loop [lo 0 hi (count v)]
    (if (< lo hi)
      (let [mid (quot (+ lo hi) 2)]
        (if (<= (v mid) x)
          (recur (inc mid) hi)
          (recur lo mid)))
      lo)))

(defn prefix-sums [v]
  (vec (reductions + 0 v)))

(defn sum-in-range [v prefix a b]
  (let [lo (lower-bound v a)
        hi (upper-bound v b)]
    (- (prefix hi) (prefix lo))))

(defn solve-with [ranges invalids]
  (let [prefix (prefix-sums invalids)]
    (reduce (fn [acc [a b]]
              (+ acc (sum-in-range invalids prefix a b)))
            0
            ranges)))

(defn digit-count [x]
  (if (< x 10)
    1
    (loop [n x d 0]
      (if (zero? n)
        d
        (recur (quot n 10) (inc d))))))

(defn max-len [ranges]
  (reduce (fn [m [a b]]
            (max m (digit-count a) (digit-count b)))
          0
          ranges))

(defn build-invalid-data [max-len]
  (let [pow10 (pow10s max-len)
        part1-vals (transient [])
        part2-vals (transient [])]
    (loop [p 1]
      (when (<= p max-len)
        (let [max-k (quot max-len p)]
          (when (>= max-k 2)
            (let [block (pow10 p)
                  start (pow10 (dec p))
                  end (pow10 p)]
              (loop [n start]
                (when (< n end)
                  (loop [k 2
                         rep (+ (* n block) n)]
                    (when (<= k max-k)
                      (conj! part2-vals rep)
                      (when (= k 2)
                        (conj! part1-vals rep))
                      (recur (inc k) (+ (* rep block) n))))
                  (recur (inc n)))))))
        (recur (inc p))))
    (let [part1 (-> part1-vals persistent! sort vec)
          sorted-part2 (-> part2-vals persistent! sort vec)
          part2 (let [cnt (count sorted-part2)]
                  (if (zero? cnt)
                    []
                    (loop [i 1
                           lastv (sorted-part2 0)
                           acc (transient [(sorted-part2 0)])]
                      (if (= i cnt)
                        (persistent! acc)
                        (let [v (sorted-part2 i)]
                          (if (= v lastv)
                            (recur (inc i) lastv acc)
                            (recur (inc i) v (conj! acc v))))))))]
      {:part1 part1
       :part1-prefix (prefix-sums part1)
       :part2 part2
       :part2-prefix (prefix-sums part2)})))

(defonce invalid-cache (atom {}))

(defn invalid-data [max-len]
  (if-let [cached (@invalid-cache max-len)]
    cached
    (let [built (build-invalid-data max-len)]
      (swap! invalid-cache
             (fn [m]
               (let [m' (assoc m max-len built)]
                 (if (> (count m') 8)
                   (into {} (take-last 8 m'))
                   m'))))
      built)))

(defn part1 [ranges]
  (let [maxl (max-len ranges)
        {:keys [part1 part1-prefix]} (invalid-data maxl)]
    (reduce (fn [acc [a b]]
              (+ acc (sum-in-range part1 part1-prefix a b)))
            0
            ranges)))

(defn part2 [ranges]
  (let [maxl (max-len ranges)
        {:keys [part2 part2-prefix]} (invalid-data maxl)]
    (reduce (fn [acc [a b]]
              (+ acc (sum-in-range part2 part2-prefix a b)))
            0
            ranges)))

(defn -main [& args]
  (let [path (or (first args) "../resources/day2-input.txt")
        ranges (parse-input (slurp (io/file path)))
        maxl (max-len ranges)
        {:keys [part1 part1-prefix part2 part2-prefix]} (invalid-data maxl)]
    (println "Part 1:"
             (reduce (fn [acc [a b]]
                       (+ acc (sum-in-range part1 part1-prefix a b)))
                     0
                     ranges))
    (println "Part 2:"
             (reduce (fn [acc [a b]]
                       (+ acc (sum-in-range part2 part2-prefix a b)))
                     0
                     ranges))))
