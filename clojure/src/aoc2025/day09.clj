(ns aoc2025.day09
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-input [s]
  (->> (str/split-lines s)
       (map str/trim)
       (remove str/blank?)
       (mapv (fn [line]
               (let [[a b] (str/split line #",")]
                 [(Long/parseLong a) (Long/parseLong b)])))))

(defn max-area [pts]
  (let [n (count pts)]
    (loop [i 0 best 0]
      (if (= i n)
        best
        (let [[x1 y1] (pts i)]
          (let [best'
                (loop [j (inc i) best best]
                  (if (= j n)
                    best
                    (let [[x2 y2] (pts j)
                          area (* (inc (long (Math/abs (- x2 x1))))
                                  (inc (long (Math/abs (- y2 y1)))))]
                      (recur (inc j) (max best area)))))]
            (recur (inc i) best')))))))

(defn build-segments [coords]
  (let [sorted (vec (sort (distinct coords)))
        n (count sorted)]
    (loop [i 0
           segs []
           idx {}]
      (let [x (sorted i)
            segs1 (conj segs [x x])
            idx1 (assoc idx x (dec (count segs1)))]
        (if (= i (dec n))
          {:segs segs1
           :idx idx1
           :lens (mapv (fn [[s e]] (inc (- e s))) segs1)}
          (let [nextx (sorted (inc i))
                segs2 (if (> nextx (inc x))
                        (conj segs1 [(inc x) (dec nextx)])
                        segs1)]
            (recur (inc i) segs2 idx1)))))))

(defn polygon-edges [pts]
  (map vector pts (concat (rest pts) [(first pts)])))

(defn vertical-edges [pts]
  (->> (polygon-edges pts)
       (keep (fn [[[x1 y1] [x2 y2]]]
               (when (= x1 x2)
                 (let [ymin (min y1 y2)
                       ymax (max y1 y2)]
                   (when (not= ymin ymax)
                     [x1 ymin ymax])))))
       vec))

(defn horizontal-edges [pts]
  (reduce (fn [m [[x1 y1] [x2 y2]]]
            (if (= y1 y2)
              (let [xmin (min x1 x2)
                    xmax (max x1 x2)]
                (update m y1 (fnil conj []) [xmin xmax]))
              m))
          {}
          (polygon-edges pts)))

(defn merge-segments [segs]
  (if (empty? segs)
    []
    (let [sorted (sort-by first segs)]
      (reduce (fn [acc [s e]]
                (if (empty? acc)
                  [[s e]]
                  (let [[ls le] (peek acc)]
                    (if (<= s (inc le))
                      (conj (pop acc) [ls (max le e)])
                      (conj acc [s e])))))
              []
              sorted))))

(defn inside-segments-for-y [y verticals horizontals]
  (let [xs (->> verticals
                (keep (fn [[x ymin ymax]]
                        (when (and (<= ymin y) (< y ymax))
                          x)))
                sort)
        segs (map (fn [[a b]] [(min a b) (max a b)]) (partition 2 xs))
        segs (concat segs (get horizontals y))]
    (merge-segments segs)))

(defn build-prefix [x-segs x-lens y-segs y-lens verticals horizontals]
  (let [X (count x-segs)
        Y (count y-segs)
        stride (inc X)
        pref (long-array (* (inc Y) (inc X)))]
    (loop [y 0]
      (when (< y Y)
        (let [y0 (first (y-segs y))
              ylen (long (y-lens y))
              inside (vec (inside-segments-for-y y0 verticals horizontals))
              inside-count (count inside)]
          (loop [x 0 segi 0]
            (when (< x X)
              (let [[xs xe] (x-segs x)
                    segi' (loop [k segi]
                            (if (and (< k inside-count)
                                     (< (second (inside k)) xs))
                              (recur (inc k))
                              k))
                    seg (when (< segi' inside-count) (inside segi'))
                    [s e] (when seg seg)
                    inside? (and seg (<= s xs) (>= e xe))
                    weight (if inside? 0 (unchecked-multiply (long (x-lens x)) ylen))
                    idx (+ (inc x) (* (inc y) stride))
                    left (aget pref (dec idx))
                    up (aget pref (- idx stride))
                    diag (aget pref (- idx stride 1))
                    val (unchecked-add (unchecked-add weight left)
                                       (unchecked-subtract up diag))]
                (aset-long pref idx val)
                (recur (inc x) segi')))))
        (recur (inc y))))
    {:pref pref :stride stride}))

(defn rect-outside [^longs pref stride x-idx y-idx x1 x2 y1 y2]
  (let [xlo (x-idx (min x1 x2))
        xhi (x-idx (max x1 x2))
        ylo (y-idx (min y1 y2))
        yhi (y-idx (max y1 y2))
        a (+ (inc xhi) (* (inc yhi) stride))
        b (+ (inc xhi) (* ylo stride))
        c (+ xlo (* (inc yhi) stride))
        d (+ xlo (* ylo stride))]
    (unchecked-subtract
     (unchecked-subtract
      (unchecked-add (aget pref a) (aget pref d))
      (aget pref b))
     (aget pref c))))

(defn part2 [pts]
  (let [xs (map first pts)
        ys (map second pts)
        {:keys [segs idx lens]} (build-segments xs)
        x-segs segs
        x-idx idx
        x-lens lens
        {:keys [segs idx lens]} (build-segments ys)
        y-segs segs
        y-idx idx
        y-lens lens
        verticals (vertical-edges pts)
        horizontals (horizontal-edges pts)
        {:keys [pref stride]} (build-prefix x-segs x-lens y-segs y-lens verticals horizontals)
        n (count pts)]
    (loop [i 0 best 0]
      (if (= i n)
        best
        (let [[x1 y1] (pts i)]
          (let [best'
                (loop [j (inc i) best best]
                  (if (= j n)
                    best
                    (let [[x2 y2] (pts j)
                          area (* (inc (long (Math/abs (- x2 x1))))
                                  (inc (long (Math/abs (- y2 y1)))))]
                      (if (<= area best)
                        (recur (inc j) best)
                        (let [outside (rect-outside pref stride x-idx y-idx x1 x2 y1 y2)]
                          (recur (inc j) (if (zero? outside) (max best area) best)))))))]
            (recur (inc i) best')))))))

(defn part1 [pts]
  (max-area pts))

(defn -main [& args]
  (let [path (or (first args) "../resources/day9-input.txt")
        pts (parse-input (slurp (io/file path)))]
    (println "Part 1:" (part1 pts))
    (println "Part 2:" (part2 pts))))
