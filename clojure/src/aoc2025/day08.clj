(ns aoc2025.day08
  (:require [clojure.string :as str]
            [clojure.java.io :as io])
  (:import [java.util Arrays]))

(defn parse-input [s]
  (->> (str/split-lines s)
       (map str/trim)
       (remove str/blank?)
       (mapv (fn [line]
               (let [[a b c] (str/split line #",")]
                 [(Long/parseLong a)
                  (Long/parseLong b)
                  (Long/parseLong c)])))))

(defn sq [x] (* x x))

(defn dist2-xyz [x1 y1 z1 x2 y2 z2]
  (let [dx (- x1 x2)
        dy (- y1 y2)
        dz (- z1 z2)]
    (+ (sq dx) (sq dy) (sq dz))))

(defn bit-length ^long [^long x]
  (if (zero? x) 1 (- 64 (Long/numberOfLeadingZeros x))))

(defn precompute [pts]
  (let [n (count pts)
        index-bits (bit-length (long (max 1 (dec n))))
        index-mask (dec (bit-shift-left 1 index-bits))
        pair-shift (* 2 index-bits)
        xs (long-array n)
        ys (long-array n)
        zs (long-array n)
        edges (long-array (quot (* n (dec n)) 2))]
    (dotimes [i n]
      (let [[x y z] (pts i)]
        (aset-long xs i x)
        (aset-long ys i y)
        (aset-long zs i z)))
    (loop [i 0 edge-idx 0]
      (if (< i (dec n))
        (let [x1 (aget xs i)
              y1 (aget ys i)
              z1 (aget zs i)
              edge-idx' (loop [j (inc i) edge-idx edge-idx]
                          (if (< j n)
                            (let [dist2 (dist2-xyz x1 y1 z1 (aget xs j) (aget ys j) (aget zs j))
                                  packed (bit-or (bit-shift-left dist2 pair-shift)
                                                 (bit-shift-left i index-bits)
                                                 j)]
                              (aset-long edges edge-idx packed)
                              (recur (inc j) (inc edge-idx)))
                            edge-idx))]
          (recur (inc i) edge-idx'))
        (do
          (Arrays/sort edges)
          {:n n
           :xs xs
           :index-bits index-bits
           :index-mask index-mask
           :edges edges})))))

(defn make-dsu [n]
  (let [parent (int-array n)
        size (int-array n)]
    (dotimes [i n]
      (aset-int parent i i)
      (aset-int size i 1))
    {:parent parent :size size}))

(defn find-root ^long [^ints parent x]
  (loop [x x]
    (let [p (aget parent x)]
      (if (= p x)
        x
        (let [gp (aget parent p)]
          (aset-int parent x gp)
          (recur p))))))

(defn union! [^ints parent ^ints size a b]
  (let [ra (find-root parent a)
        rb (find-root parent b)]
    (if (= ra rb)
      false
      (do
        (if (< (aget size ra) (aget size rb))
          (do
            (aset-int parent ra rb)
            (aset-int size rb (+ (aget size rb) (aget size ra))))
          (do
            (aset-int parent rb ra)
            (aset-int size ra (+ (aget size ra) (aget size rb)))))
        true))))

(defn top3-product [^ints parent ^ints size n]
  (loop [i 0 a 0 b 0 c 0]
    (if (= i n)
      (* (long (max a 1)) (long (max b 1)) (long (max c 1)))
      (if (= i (find-root parent i))
        (let [s (aget size i)]
          (cond
            (>= s a) (recur (inc i) s a b)
            (>= s b) (recur (inc i) a s b)
            (> s c) (recur (inc i) a b s)
            :else (recur (inc i) a b c)))
        (recur (inc i) a b c)))))

(defn part1-data
  ([data] (part1-data data 1000))
  ([{:keys [n index-bits index-mask edges]} k]
   (let [{:keys [parent size]} (make-dsu n)
         edge-count (alength ^longs edges)
         limit (min edge-count k)]
     (loop [i 0]
       (if (= i limit)
         (top3-product parent size n)
         (let [packed (aget ^longs edges i)
               u (bit-and (unsigned-bit-shift-right packed index-bits) index-mask)
               v (bit-and packed index-mask)]
           (union! parent size u v)
           (recur (inc i))))))))

(defn part2-data [{:keys [n xs index-bits index-mask edges]}]
  (let [{:keys [parent size]} (make-dsu n)
        edge-count (alength ^longs edges)]
    (loop [i 0 comps n]
      (if (= i edge-count)
        0
        (let [packed (aget ^longs edges i)
              u (bit-and (unsigned-bit-shift-right packed index-bits) index-mask)
              v (bit-and packed index-mask)]
          (if (union! parent size u v)
            (if (= comps 2)
              (* (aget ^longs xs u) (aget ^longs xs v))
              (recur (inc i) (dec comps)))
            (recur (inc i) comps)))))))

(defn part1
  ([pts] (part1 pts 1000))
  ([pts k]
   (part1-data (precompute pts) k)))

(defn part2 [pts]
  (part2-data (precompute pts)))

(defn -main [& args]
  (let [path (or (first args) "../resources/day8-input.txt")
        pts (parse-input (slurp (io/file path)))
        data (precompute pts)]
    (println "Part 1:" (part1-data data))
    (println "Part 2:" (part2-data data))))
