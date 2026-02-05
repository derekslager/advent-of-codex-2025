(ns aoc2025.day02
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [s]
  (->> (str/split s #",")
       (map str/trim)
       (remove str/blank?)
       (map (fn [part]
              (let [[a b] (str/split part #"-")]
                [(Long/parseLong a) (Long/parseLong b)])))))

(defn pow10s [max-len]
  (vec (take (inc max-len) (iterate #(* 10 %) 1))))

(defn repeat-number [n p k pow10]
  (let [den (- (pow10 p) 1)
        num (- (pow10 (* p k)) 1)
        factor (quot num den)]
    (* n factor)))

(defn gen-invalid-part1 [max-len]
  (let [pow10 (pow10s max-len)
        acc (transient #{})]
    (doseq [p (range 1 (inc (quot max-len 2)))]
      (let [limit (pow10 p)
            start (quot limit 10)
            k 2]
        (doseq [n (range start limit)]
          (conj! acc (repeat-number n p k pow10)))))
    (-> acc persistent! sort vec)))

(defn gen-invalid-part2 [max-len]
  (let [pow10 (pow10s max-len)
        acc (transient #{})]
    (doseq [p (range 1 (inc max-len))]
      (let [max-k (quot max-len p)
            limit (pow10 p)
            start (quot limit 10)]
        (doseq [k (range 2 (inc max-k))
                n (range start limit)]
          (conj! acc (repeat-number n p k pow10)))))
    (-> acc persistent! sort vec)))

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

(defn max-len [ranges]
  (reduce (fn [m [a b]]
            (max m (count (str a)) (count (str b))))
          0
          ranges))

(defn part1 [ranges]
  (let [maxl (max-len ranges)
        invalids (gen-invalid-part1 maxl)]
    (solve-with ranges invalids)))

(defn part2 [ranges]
  (let [maxl (max-len ranges)
        invalids (gen-invalid-part2 maxl)]
    (solve-with ranges invalids)))

(defn -main [& args]
  (let [path (or (first args) "../resources/day2-input.txt")
        ranges (parse-input (slurp (io/file path)))]
    (println "Part 1:" (part1 ranges))
    (println "Part 2:" (part2 ranges))))
