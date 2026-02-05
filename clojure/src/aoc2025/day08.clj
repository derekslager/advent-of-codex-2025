(ns aoc2025.day08
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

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

(defn dist2 [[x1 y1 z1] [x2 y2 z2]]
  (+ (sq (- x1 x2)) (sq (- y1 y2)) (sq (- z1 z2))))

(defn all-edges [pts]
  (let [n (count pts)
        edges (transient [])]
    (doseq [i (range n)
            j (range (inc i) n)]
      (conj! edges [(dist2 (pts i) (pts j)) i j]))
    (->> edges persistent!
         (sort-by first)
         vec)))

(defn make-dsu [n]
  {:parent (int-array (range n))
   :size (int-array (repeat n 1))})

(defn find-root [^ints parent x]
  (loop [x x path []]
    (let [p (aget parent x)]
      (if (= p x)
        (do
          (doseq [node path]
            (aset parent node x))
          x)
        (recur p (conj path x))))))

(defn union! [{:keys [^ints parent ^ints size]} a b]
  (let [ra (find-root parent a)
        rb (find-root parent b)]
    (when (not= ra rb)
      (if (< (aget size ra) (aget size rb))
        (do
          (aset parent ra rb)
          (aset size rb (+ (aget size rb) (aget size ra))))
        (do
          (aset parent rb ra)
          (aset size ra (+ (aget size ra) (aget size rb))))))
    [ra rb]))

(defn component-sizes [{:keys [^ints parent ^ints size]}]
  (let [n (alength parent)]
    (->> (range n)
         (map (fn [i]
                (when (= i (find-root parent i))
                  (aget size i))))
         (remove nil?)
         vec)))

(defn part1
  ([pts] (part1 pts 1000))
  ([pts k]
   (let [edges (all-edges pts)
         dsu (make-dsu (count pts))]
    (loop [i 0 left k]
      (if (or (zero? left) (= i (count edges)))
        (let [sizes (sort > (component-sizes dsu))]
          (reduce * 1 (take 3 sizes)))
        (let [[_ u v] (edges i)]
          (union! dsu u v)
          (recur (inc i) (dec left))))))))

(defn part2 [pts]
  (let [edges (all-edges pts)
        n (count pts)
        dsu (make-dsu n)]
    (loop [i 0 comps n last-edge nil]
      (if (or (= comps 1) (= i (count edges)))
        (let [[_ u v] last-edge
              [x1 _ _] (pts u)
              [x2 _ _] (pts v)]
          (* x1 x2))
        (let [[_ u v :as e] (edges i)
              [ru rv] (union! dsu u v)
              comps' (if (= ru rv) comps (dec comps))]
          (recur (inc i) comps' e))))))

(defn -main [& args]
  (let [path (or (first args) "../resources/day8-input.txt")
        pts (parse-input (slurp (io/file path)))]
    (println "Part 1:" (part1 pts))
    (println "Part 2:" (part2 pts))))
