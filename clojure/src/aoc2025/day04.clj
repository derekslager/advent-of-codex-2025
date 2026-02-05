(ns aoc2025.day04
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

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
    (doseq [r (range h)
            c (range w)]
      (when (= (.charAt ^String (grid r) c) \@)
        (let [i (idx w r c)
              cnt (reduce (fn [acc [dr dc]]
                            (let [nr (+ r dr)
                                  nc (+ c dc)]
                              (if (and (<= 0 nr) (< nr h)
                                       (<= 0 nc) (< nc w)
                                       (= (.charAt ^String (grid nr) nc) \@))
                                (inc acc)
                                acc)))
                          0
                          dirs)]
          (aset-boolean alive i true)
          (aset-int counts i cnt))))
    {:grid grid :w w :h h :alive alive :counts counts}))

(defn part1 [grid]
  (let [{:keys [alive counts]} (build-state grid)
        n (alength counts)]
    (loop [i 0 total 0]
      (if (= i n)
        total
        (let [total' (if (and (aget alive i)
                              (< (aget counts i) 4))
                       (inc total)
                       total)]
          (recur (inc i) total'))))))

(defn part2 [grid]
  (let [{:keys [w h alive counts]} (build-state grid)
        q (java.util.ArrayDeque.)
        n (alength counts)]
    (doseq [i (range n)]
      (when (and (aget alive i)
                 (< (aget counts i) 4))
        (.add q i)))
    (loop [removed 0]
      (if (.isEmpty q)
        removed
        (let [i (.poll q)]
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
                            (when (< newc 4)
                              (.add q j)))))))))
              (recur (inc removed)))))))))

(defn -main [& args]
  (let [path (or (first args) "../resources/day4-input.txt")
        grid (parse-input (slurp (io/file path)))]
    (println "Part 1:" (part1 grid))
    (println "Part 2:" (part2 grid))))
