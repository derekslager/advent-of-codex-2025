(ns aoc2025.day12
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn rotate90 [[x y]]
  [(- 2 y) x])

(defn flipx [[x y]]
  [(- 2 x) y])

(defn normalize [cells]
  (let [minx (apply min (map first cells))
        miny (apply min (map second cells))
        norm (mapv (fn [[x y]] [(- x minx) (- y miny)]) cells)
        maxx (apply max (map first norm))
        maxy (apply max (map second norm))]
    {:cells norm :w (inc maxx) :h (inc maxy)}))

(defn shape-orientations [grid]
  (let [cells (for [y (range 3)
                    x (range 3)
                    :when (= (get (grid y) x) \#)]
                [x y])
        base (vec cells)
        rots (iterate (fn [cs] (mapv rotate90 cs)) base)
        all (concat (take 4 rots)
                    (take 4 (map (fn [cs] (mapv flipx cs)) rots)))
        normalized (map (fn [cs]
                          (let [{:keys [cells w h]} (normalize cs)]
                            {:cells cells :w w :h h}))
                        all)]
    (->> normalized
         (reduce (fn [acc o]
                   (if (some #(= (:cells %) (:cells o)) acc)
                     acc
                     (conj acc o)))
                 []))))

(defn parse-input [s]
  (let [lines (vec (str/split-lines s))
        n (count lines)
        region-line? #(re-matches #"\d+x\d+:.*" %)]
    (loop [i 0
           shape []
           shapes []]
      (if (or (= i n) (region-line? (lines i)))
        (let [shapes (cond-> shapes (seq shape) (conj shape))
              areas (mapv (fn [shape]
                            (reduce + (map #(count (filter #{\#} %)) shape)))
                          shapes)
              orientations (mapv shape-orientations shapes)
              regions (->> (subvec lines i)
                           (map str/trim)
                           (remove str/blank?)
                           (mapv (fn [line]
                                   (let [[wh counts] (str/split line #":")
                                         [w h] (mapv #(Long/parseLong %) (str/split wh #"x"))
                                         nums (mapv #(Long/parseLong %) (str/split (str/trim counts) #"\s+"))]
                                     {:w w :h h :counts nums}))))]
          {:areas areas :regions regions :orientations orientations})
        (let [line (str/trim (lines i))]
          (cond
            (str/blank? line)
            (recur (inc i) [] (cond-> shapes (seq shape) (conj shape)))

            (str/ends-with? line ":")
            (recur (inc i) [] shapes)

            :else
            (recur (inc i) (conj shape line) shapes)))))))

(defn placements [w h {:keys [cells] :as orient} shape-idx]
  (let [pw (:w orient)
        ph (:h orient)
        maxx (- w pw)
        maxy (- h ph)]
    (when (and (>= maxx 0) (>= maxy 0))
      (for [y (range (inc maxy))
            x (range (inc maxx))]
        (let [idxs (mapv (fn [[cx cy]] (+ (* (+ y cy) w) (+ x cx))) cells)
              mask (reduce (fn [m i] (bit-or m (bit-shift-left 1 i))) 0 idxs)]
          {:mask mask :shape shape-idx :cells idxs})))))

(defn can-pack-small? [w h counts orientations]
  (let [area (* w h)
        pieces (vec (mapcat (fn [[idx cnt]] (repeat cnt idx))
                            (map-indexed vector counts)))
        pcount (count pieces)
        placements-by-shape (mapv (fn [[idx orients]]
                                    (vec (mapcat #(placements w h % idx) orients)))
                                  (map-indexed vector orientations))
        rows (transient [])]
    (doseq [piece-id (range pcount)]
      (let [shape (pieces piece-id)]
        (doseq [{:keys [cells]} (placements-by-shape shape)]
          (let [cols (int-array (inc (count cells)))]
            (aset-int cols 0 piece-id)
            (dotimes [i (count cells)]
              (aset-int cols (inc i) (+ pcount (cells i))))
            (conj! rows cols)))))
    (let [rows (persistent! rows)
          rcount (count rows)
          col-count (+ pcount area)
          col-rows (vec (repeatedly col-count #(java.util.BitSet. rcount)))]
      (dotimes [r rcount]
        (let [cols ^ints (rows r)]
          (dotimes [i (alength cols)]
            (.set ^java.util.BitSet (col-rows (aget cols i)) r))))
      (let [conflicts (object-array rcount)]
        (dotimes [r rcount]
          (let [cols ^ints (rows r)
                bs (java.util.BitSet. rcount)]
            (dotimes [i (alength cols)]
              (.or bs ^java.util.BitSet (col-rows (aget cols i))))
            (aset conflicts r bs)))
        (let [available (java.util.BitSet. rcount)
              remaining (java.util.BitSet. pcount)]
          (.set available 0 rcount)
          (.set remaining 0 pcount)
          (letfn [(choose-col [^java.util.BitSet rem ^java.util.BitSet avail]
                    (loop [c (.nextSetBit rem 0) best -1 best-count Integer/MAX_VALUE]
                      (if (neg? c)
                        best
                        (let [tmp ^java.util.BitSet (.clone ^java.util.BitSet (col-rows c))]
                          (.and tmp avail)
                          (let [cnt (.cardinality tmp)]
                            (if (< cnt best-count)
                              (recur (.nextSetBit rem (inc c)) c cnt)
                              (recur (.nextSetBit rem (inc c)) best best-count)))))))
                  (search [^java.util.BitSet avail ^java.util.BitSet rem]
                    (if (.isEmpty rem)
                      true
                      (let [col (choose-col rem avail)
                            rows-for-col (doto ^java.util.BitSet (.clone ^java.util.BitSet (col-rows col))
                                           (.and avail))]
                        (if (.isEmpty rows-for-col)
                          false
                          (loop [r (.nextSetBit rows-for-col 0)]
                            (if (neg? r)
                              false
                              (let [avail2 ^java.util.BitSet (.clone avail)
                                    rem2 ^java.util.BitSet (.clone rem)]
                                (.andNot avail2 ^java.util.BitSet (aget conflicts r))
                                (.clear rem2 col)
                                (if (search avail2 rem2)
                                  true
                                  (recur (.nextSetBit rows-for-col (inc r)))))))))))]
            (search available remaining)))))))
(defn can-fit? [{:keys [areas orientations]} {:keys [w h counts]}]
  (let [total-area (reduce + (map * areas counts))
        area (* w h)]
    (if (<= area 64)
      (and (<= total-area area)
           (can-pack-small? w h counts orientations))
      (<= total-area area))))

(defn part1 [{:keys [areas regions orientations] :as data}]
  (reduce (fn [acc region]
            (if (can-fit? data region) (inc acc) acc))
          0
          regions))

(defn -main [& args]
  (let [path (or (first args) "../resources/day12-input.txt")
        data (parse-input (slurp (io/file path)))]
    (println "Part 1:" (part1 data))))
