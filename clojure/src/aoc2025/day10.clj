(ns aoc2025.day10
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-line [line]
  (let [diagram (second (re-find #"\[([.#]+)\]" line))
        buttons (mapv (fn [m]
                        (let [s (second m)]
                          (if (str/blank? s)
                            []
                            (mapv #(Long/parseLong %) (str/split s #",")))))
                      (re-seq #"\(([^)]*)\)" line))
        joltage (mapv #(Long/parseLong %)
                      (str/split (second (re-find #"\{([^}]*)\}" line)) #","))]
    {:diagram diagram :buttons buttons :joltage joltage}))

(defn parse-input [s]
  (->> (str/split-lines s)
       (map str/trim)
       (remove str/blank?)
       (mapv parse-line)))

(defn diagram-target [diagram]
  (reduce (fn [mask [i ch]]
            (if (= ch \#)
              (bit-or mask (bit-shift-left 1 i))
              mask))
          0
          (map-indexed vector diagram)))

(defn button-mask [btn]
  (reduce (fn [mask idx]
            (bit-xor mask (bit-shift-left 1 idx)))
          0
          btn))

(defn min-presses-lights [diagram buttons]
  (let [target (diagram-target diagram)
        masks (mapv button-mask buttons)
        n (count masks)
        total (bit-shift-left 1 n)
        xor (int-array total)
        weight (byte-array total)]
    (dotimes [s total]
      (when (pos? s)
        (let [lsb (bit-and s (- s))
              prev (bit-xor s lsb)
              idx (Integer/numberOfTrailingZeros lsb)]
          (aset-int xor s (bit-xor (aget xor prev) (masks idx)))
          (aset-byte weight s (byte (inc (aget weight prev)))))))
    (loop [s 0 best Integer/MAX_VALUE]
      (if (= s total)
        best
        (let [best' (if (= (aget xor s) target)
                      (min best (aget weight s))
                      best)]
          (recur (inc s) best'))))))

(defn abs-int [x]
  (if (neg? x) (- x) x))

(defn gcd [a b]
  (loop [a (abs-int a) b (abs-int b)]
    (if (zero? b) a (recur b (mod a b)))))

(defn lcm [a b]
  (if (zero? a) b
      (/ (* a b) (gcd a b))))

(defn denom [x]
  (if (ratio? x) (denominator x) 1))

(defn num-val [x]
  (if (ratio? x) (numerator x) x))

(defn rref [mat rows cols]
  (loop [r 0 c 0 mat mat pivots []]
    (if (or (= r rows) (= c cols))
      {:mat mat :pivots pivots}
      (let [pivot-row (first (keep (fn [i]
                                     (when (not (zero? (get-in mat [i c]))) i))
                                   (range r rows)))]
        (if (nil? pivot-row)
          (recur r (inc c) mat pivots)
          (let [mat (if (not= pivot-row r)
                      (-> mat
                          (assoc r (mat pivot-row))
                          (assoc pivot-row (mat r)))
                      mat)
                pivot (get-in mat [r c])
                rowr (mapv #(/ % pivot) (mat r))
                mat (assoc mat r rowr)
                mat (reduce (fn [m i]
                              (if (= i r)
                                m
                                (let [factor (get-in m [i c])]
                                  (if (zero? factor)
                                    m
                                    (assoc m i (mapv #(- %1 (* factor %2)) (m i) rowr))))))
                            mat
                            (range rows))]
            (recur (inc r) (inc c) mat (conj pivots c))))))))

(defn pivot-equations [mat pivots free-cols]
  (mapv (fn [row]
          (let [const (get-in mat [row (dec (count (mat row)))])
                coeffs (mapv #(get-in mat [row %]) free-cols)
                den (reduce lcm 1N (map denom (cons const coeffs)))
                const-num (num-val (* const den))
                coeff-nums (mapv #(num-val (* % den)) coeffs)]
            {:den den :const const-num :coeffs coeff-nums}))
        (range (count pivots))))

(defn min-presses-joltage [buttons target]
  (let [m (count target)
        n (count buttons)
        A (vec (repeat m (vec (repeat n 0))))
        A (reduce (fn [mat [j btn]]
                    (reduce (fn [m idx]
                              (assoc-in m [idx j] 1))
                            mat
                            btn))
                  A
                  (map-indexed vector buttons))
        mat (mapv (fn [row b]
                    (conj (mapv #(long %) row) (long b)))
                  A target)
        mat (mapv (fn [row]
                    (mapv #(/ % 1) row))
                  mat)
        {:keys [mat pivots]} (rref mat m n)
        free-cols (vec (remove (set pivots) (range n)))
        eqs (pivot-equations mat pivots free-cols)
        bounds (mapv (fn [col]
                       (let [rows (keep (fn [i] (when (= 1 (get-in A [i col])) i)) (range m))]
                         (if (empty? rows) 0 (apply min (map target rows)))))
                     free-cols)
        free-count (count free-cols)]
    (when (some (fn [row]
                  (and (every? zero? (butlast row))
                       (not (zero? (last row)))))
                mat)
      (throw (ex-info "No solution" {})))
    (letfn [(pivot-sum [vals]
              (loop [i 0 total 0]
                (if (= i (count eqs))
                  total
                  (let [{:keys [den const coeffs]} (eqs i)
                        dot (reduce + (map * coeffs vals))
                        num (- const dot)]
                    (if (neg? num)
                      nil
                      (if (zero? (mod num den))
                        (let [v (quot num den)]
                          (recur (inc i) (+ total v)))
                        nil))))))]
      (case free-count
        0 (let [vals []
                psum (pivot-sum vals)]
            (or psum 0))
        1 (let [b0 (bounds 0)]
            (loop [v0 0 best Long/MAX_VALUE]
              (if (> v0 b0)
                best
                (let [sumfree v0]
                  (if (>= sumfree best)
                    (recur (inc v0) best)
                    (let [psum (pivot-sum [v0])]
                      (recur (inc v0) (if (nil? psum) best (min best (+ sumfree psum))))))))))
        2 (let [b0 (bounds 0) b1 (bounds 1)]
            (loop [v0 0 best Long/MAX_VALUE]
              (if (> v0 b0)
                best
                (let [best'
                      (if (>= v0 best)
                        best
                        (loop [v1 0 best best]
                          (if (> v1 b1)
                            best
                            (let [sumfree (+ v0 v1)]
                              (if (>= sumfree best)
                                (recur (inc v1) best)
                                (let [psum (pivot-sum [v0 v1])]
                                  (recur (inc v1)
                                         (if (nil? psum) best (min best (+ sumfree psum))))))))))]
                  (recur (inc v0) best')))))
        3 (let [b0 (bounds 0) b1 (bounds 1) b2 (bounds 2)]
            (loop [v0 0 best Long/MAX_VALUE]
              (if (> v0 b0)
                best
                (let [best'
                      (if (>= v0 best)
                        best
                        (loop [v1 0 best best]
                          (if (> v1 b1)
                            best
                            (let [sum01 (+ v0 v1)]
                              (if (>= sum01 best)
                                (recur (inc v1) best)
                                (let [best''
                                      (loop [v2 0 best best]
                                        (if (> v2 b2)
                                          best
                                          (let [sumfree (+ sum01 v2)]
                                            (if (>= sumfree best)
                                              (recur (inc v2) best)
                                              (let [psum (pivot-sum [v0 v1 v2])]
                                                (recur (inc v2)
                                                       (if (nil? psum) best (min best (+ sumfree psum)))))))))]
                                  (recur (inc v1) best'')))))))]
                  (recur (inc v0) best')))))
        (throw (ex-info "Too many free variables" {:free free-count}))))))

(defn part1 [machines]
  (reduce + (map (fn [{:keys [diagram buttons]}]
                   (min-presses-lights diagram buttons))
                 machines)))

(defn part2 [machines]
  (reduce + (map (fn [{:keys [buttons joltage]}]
                   (min-presses-joltage buttons joltage))
                 machines)))

(defn -main [& args]
  (let [path (or (first args) "../resources/day10-input.txt")
        machines (parse-input (slurp (io/file path)))]
    (println "Part 1:" (part1 machines))
    (println "Part 2:" (part2 machines))))
