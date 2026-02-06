(ns aoc2025.day04
  (:require [clojure.string :as str]
            [clojure.java.io :as io])
  (:import [java.util ArrayDeque Arrays]))

(def dirs [[-1 -1] [-1 0] [-1 1]
           [0 -1]          [0 1]
           [1 -1]  [1 0]   [1 1]])

(defn parse-input [s]
  (->> (str/split-lines s)
       (map str/trim)
       (remove str/blank?)
       vec))

(defn grid-dims [grid]
  [(count grid) (count (first grid))])

(defn idx [w r c]
  (+ c (* r w)))

(defn build-state [grid]
  (let [[h w] (grid-dims grid)
        n (* h w)
        alive (boolean-array n)
        counts (int-array n)]
    (dotimes [r h]
      (let [^String row (grid r)
            base (* r w)]
        (dotimes [c w]
          (when (= (.charAt row c) \@)
            (aset-boolean alive (+ base c) true)))))
    (dotimes [r h]
      (dotimes [c w]
        (let [i (idx w r c)]
          (when (aget alive i)
            (loop [dr -1 cnt 0]
              (if (> dr 1)
                (aset-int counts i cnt)
                (let [cnt' (loop [dc -1 cnt cnt]
                             (if (> dc 1)
                               cnt
                               (let [nr (+ r dr)
                                     nc (+ c dc)]
                                 (if (and (not (and (zero? dr) (zero? dc)))
                                          (<= 0 nr) (< nr h)
                                          (<= 0 nc) (< nc w)
                                          (aget alive (idx w nr nc)))
                                   (recur (inc dc) (inc cnt))
                                   (recur (inc dc) cnt)))))]
                  (recur (inc dr) cnt'))))))))
    {:grid grid :w w :h h :alive alive :counts counts}))

(defn part1-state [{:keys [alive counts]}]
  (let [^booleans alive alive
        ^ints counts counts
        n (alength counts)]
    (loop [i 0 total 0]
      (if (= i n)
        total
        (let [total' (if (and (aget alive i)
                              (< (aget counts i) 4))
                       (inc total)
                       total)]
          (recur (inc i) total'))))))

(defn part2-state [{:keys [w h alive counts]}]
  (let [^booleans alive alive
        ^ints counts counts
        q (ArrayDeque.)
        queued (boolean-array (alength counts))
        n (alength counts)]
    (doseq [i (range n)]
      (when (and (aget alive i)
                 (< (aget counts i) 4))
        (aset-boolean queued i true)
        (.add q i)))
    (loop [removed 0]
      (if (.isEmpty q)
        removed
        (let [i (.poll q)]
          (aset-boolean queued i false)
          (if (or (not (aget alive i))
                  (>= (aget counts i) 4))
            (recur removed)
            (do
              (aset-boolean alive i false)
              (let [r (quot i w)
                    c (mod i w)]
                (doseq [[dr dc] dirs]
                  (let [nr (+ r dr)
                        nc (+ c dc)]
                    (when (and (<= 0 nr) (< nr h)
                               (<= 0 nc) (< nc w))
                      (let [j (idx w nr nc)]
                        (when (aget alive j)
                          (let [newc (dec (aget counts j))]
                            (aset-int counts j newc)
                            (when (and (< newc 4)
                                       (not (aget queued j)))
                              (aset-boolean queued j true)
                              (.add q j)))))))))
              (recur (inc removed)))))))))

(defn part1 [grid]
  (part1-state (build-state grid)))

(defn part2 [grid]
  (part2-state (build-state grid)))

(defn -main [& args]
  (let [path (or (first args) "../resources/day4-input.txt")
        grid (parse-input (slurp (io/file path)))
        {:keys [w h alive counts] :as state} (build-state grid)]
    (println "Part 1:" (part1-state state))
    (println "Part 2:"
             (part2-state
              {:w w
               :h h
               :alive (Arrays/copyOf ^booleans alive (alength ^booleans alive))
               :counts (Arrays/copyOf ^ints counts (alength ^ints counts))}))))
