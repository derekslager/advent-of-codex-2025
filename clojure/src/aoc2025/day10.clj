(ns aoc2025.day10
  (:require [clojure.string :as str]
            [clojure.java.io :as io]))

(defn parse-csv-ints [^String s]
  (if (str/blank? s)
    (int-array 0)
    (int-array (map #(Integer/parseInt ^String (str/trim %)) (str/split s #",")))))

(defn parse-csv-longs [^String s]
  (if (str/blank? s)
    (long-array 0)
    (long-array (map #(Long/parseLong ^String (str/trim %)) (str/split s #",")))))

(defn parse-line [line]
  (let [^String line line
        lbr (.indexOf line "[")
        rbr (.indexOf line "]")
        lcur (.indexOf line "{")
        rcur (.indexOf line "}")
        diagram (.substring line (inc lbr) rbr)
        buttons (loop [idx (inc rbr)
                       acc (transient [])]
                  (let [lp (.indexOf line "(" idx)]
                    (if (or (neg? lp) (>= lp lcur))
                      (persistent! acc)
                      (let [rp (.indexOf line ")" lp)
                            content (.substring line (inc lp) rp)]
                        (recur (inc rp) (conj! acc (parse-csv-ints content)))))))
        joltage (parse-csv-longs (.substring line (inc lcur) rcur))]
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
  (let [^ints btn btn
        len (alength btn)]
    (loop [i 0 mask 0]
      (if (= i len)
        mask
        (recur (inc i) (bit-xor mask (bit-shift-left 1 (aget btn i))))))))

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

(def ^:const eps 1.0e-9)

(defn min-presses-joltage [buttons ^longs target]
  (let [m (alength target)
        n (count buttons)
        ^objects matrix (make-array Double/TYPE m n)
        ^doubles rhs (double-array m)
        ^ints pivot-cols (int-array m)]
    (dotimes [i m]
      (aset-double rhs i (double (aget target i)))
      (aset-int pivot-cols i -1))
    (dotimes [j n]
      (let [^ints btn (buttons j)
            btn-len (alength btn)]
        (loop [k 0]
          (when (< k btn-len)
            (let [idx (aget btn k)
                  ^doubles row (aget matrix idx)]
              (aset-double row j 1.0)
              (recur (inc k)))))))
    (let [rank (loop [row 0 col 0]
                 (if (or (= row m) (= col n))
                   row
                   (let [pivot (loop [r row]
                                 (if (= r m)
                                   -1
                                   (let [^doubles rrow (aget matrix r)]
                                     (if (> (Math/abs (aget rrow col)) eps)
                                       r
                                       (recur (inc r))))))]
                     (if (neg? pivot)
                       (recur row (inc col))
                       (do
                         (when (not= pivot row)
                           (let [tmp-row (aget matrix pivot)
                                 tmp-val (aget rhs pivot)]
                             (aset matrix pivot (aget matrix row))
                             (aset matrix row tmp-row)
                             (aset-double rhs pivot (aget rhs row))
                             (aset-double rhs row tmp-val)))
                         (let [^doubles prow (aget matrix row)
                               pivot-val (aget prow col)]
                           (loop [c col]
                             (when (< c n)
                               (aset-double prow c (/ (aget prow c) pivot-val))
                               (recur (inc c))))
                           (aset-double rhs row (/ (aget rhs row) pivot-val))
                           (dotimes [r m]
                             (when (not= r row)
                               (let [^doubles rrow (aget matrix r)
                                     factor (aget rrow col)]
                                 (when (> (Math/abs factor) eps)
                                   (loop [c col]
                                     (when (< c n)
                                       (aset-double rrow c
                                                    (- (aget rrow c)
                                                       (* factor (aget prow c))))
                                       (recur (inc c))))
                                   (aset-double rhs r
                                                (- (aget rhs r) (* factor (aget rhs row))))))))
                           (aset-int pivot-cols row col)
                           (recur (inc row) (inc col))))))))]
      (loop [r rank]
        (when (< r m)
          (let [^doubles rrow (aget matrix r)
                all-zero? (loop [c 0]
                            (if (= c n)
                              true
                              (if (> (Math/abs (aget rrow c)) eps)
                                false
                                (recur (inc c)))))]
            (when (and all-zero? (> (Math/abs (aget rhs r)) eps))
              (throw (ex-info "No solution" {}))))
          (recur (inc r))))
      (let [is-pivot (boolean-array n)
            sum-targets (loop [i 0 total 0]
                          (if (= i m)
                            total
                            (recur (inc i) (+ total (aget target i)))))
            ^longs bounds (long-array n)]
        (dotimes [i rank]
          (aset-boolean is-pivot (aget pivot-cols i) true))
        (dotimes [i n]
          (let [^ints btn (buttons i)
                blen (alength btn)]
            (if (zero? blen)
              (aset-long bounds i 0)
              (loop [k 0 best Long/MAX_VALUE]
                (if (= k blen)
                  (aset-long bounds i (long (min best sum-targets)))
                  (recur (inc k) (min best (aget target (aget btn k)))))))))
        (let [free-cols-vec (->> (range n)
                                 (remove #(aget is-pivot %))
                                 (sort-by #(aget bounds %))
                                 vec)
              free-count (count free-cols-vec)
              ^ints free-cols (int-array free-cols-vec)
              ^longs free-bounds (long-array free-count)
              ^doubles bases (double-array rank)
              ^doubles c0 (double-array rank)
              ^doubles c1 (double-array rank)
              ^doubles c2 (double-array rank)]
          (dotimes [i free-count]
            (aset-long free-bounds i (aget bounds (aget free-cols i))))
          (dotimes [r rank]
            (aset-double bases r (aget rhs r))
            (let [^doubles rrow (aget matrix r)]
              (when (>= free-count 1)
                (aset-double c0 r (aget rrow (aget free-cols 0))))
              (when (>= free-count 2)
                (aset-double c1 r (aget rrow (aget free-cols 1))))
              (when (>= free-count 3)
                (aset-double c2 r (aget rrow (aget free-cols 2))))))
          (if (> free-count 3)
            (throw (ex-info "Too many free variables" {:free free-count}))
            (letfn [(eval0 [sum-free best]
                      (loop [r 0 total sum-free]
                        (if (= r rank)
                          total
                          (let [value (aget bases r)]
                            (if (< value (- eps))
                              Long/MAX_VALUE
                              (let [iv (Math/round value)]
                                (if (> (Math/abs (- value (double iv))) eps)
                                  Long/MAX_VALUE
                                  (let [next-total (+ total iv)]
                                    (if (>= next-total best)
                                      Long/MAX_VALUE
                                      (recur (inc r) next-total))))))))))
                    (eval1 [v0 sum-free best]
                      (loop [r 0 total sum-free]
                        (if (= r rank)
                          total
                          (let [value (- (aget bases r)
                                         (* (aget c0 r) (double v0)))]
                            (if (< value (- eps))
                              Long/MAX_VALUE
                              (let [iv (Math/round value)]
                                (if (> (Math/abs (- value (double iv))) eps)
                                  Long/MAX_VALUE
                                  (let [next-total (+ total iv)]
                                    (if (>= next-total best)
                                      Long/MAX_VALUE
                                      (recur (inc r) next-total))))))))))
                    (eval2 [v0 v1 sum-free best]
                      (loop [r 0 total sum-free]
                        (if (= r rank)
                          total
                          (let [value (- (- (aget bases r)
                                            (* (aget c0 r) (double v0)))
                                         (* (aget c1 r) (double v1)))]
                            (if (< value (- eps))
                              Long/MAX_VALUE
                              (let [iv (Math/round value)]
                                (if (> (Math/abs (- value (double iv))) eps)
                                  Long/MAX_VALUE
                                  (let [next-total (+ total iv)]
                                    (if (>= next-total best)
                                      Long/MAX_VALUE
                                      (recur (inc r) next-total))))))))))
                    (eval3 [v0 v1 v2 sum-free best]
                      (loop [r 0 total sum-free]
                        (if (= r rank)
                          total
                          (let [value (- (- (- (aget bases r)
                                               (* (aget c0 r) (double v0)))
                                            (* (aget c1 r) (double v1)))
                                         (* (aget c2 r) (double v2)))]
                            (if (< value (- eps))
                              Long/MAX_VALUE
                              (let [iv (Math/round value)]
                                (if (> (Math/abs (- value (double iv))) eps)
                                  Long/MAX_VALUE
                                  (let [next-total (+ total iv)]
                                    (if (>= next-total best)
                                      Long/MAX_VALUE
                                      (recur (inc r) next-total))))))))))
                    (search1 []
                      (let [bound0 (aget free-bounds 0)]
                        (loop [v0 0 best Long/MAX_VALUE]
                          (if (> v0 bound0)
                            best
                            (if (>= v0 best)
                              best
                              (let [candidate (eval1 v0 v0 best)]
                                (recur (inc v0) (min best candidate))))))))
                    (search2 []
                      (let [bound0 (aget free-bounds 0)
                            bound1 (aget free-bounds 1)]
                        (loop [v0 0 best Long/MAX_VALUE]
                          (if (> v0 bound0)
                            best
                            (if (>= v0 best)
                              best
                              (let [best' (loop [v1 0 best best]
                                            (if (> v1 bound1)
                                              best
                                              (let [sum-free (+ v0 v1)]
                                                (if (>= sum-free best)
                                                  best
                                                  (let [candidate (eval2 v0 v1 sum-free best)]
                                                    (recur (inc v1) (min best candidate)))))))]
                                (recur (inc v0) best')))))))
                    (search3 []
                      (let [bound0 (aget free-bounds 0)
                            bound1 (aget free-bounds 1)
                            bound2 (aget free-bounds 2)]
                        (loop [v0 0 best Long/MAX_VALUE]
                          (if (> v0 bound0)
                            best
                            (if (>= v0 best)
                              best
                              (let [best' (loop [v1 0 best best]
                                            (if (> v1 bound1)
                                              best
                                              (let [sum01 (+ v0 v1)]
                                                (if (>= sum01 best)
                                                  best
                                                  (let [best'' (loop [v2 0 best best]
                                                                 (if (> v2 bound2)
                                                                   best
                                                                   (let [sum-free (+ sum01 v2)]
                                                                     (if (>= sum-free best)
                                                                       best
                                                                       (let [candidate (eval3 v0 v1 v2 sum-free best)]
                                                                         (recur (inc v2) (min best candidate)))))))]
                                                    (recur (inc v1) best''))))))]
                                (recur (inc v0) best')))))))]
              (let [best (case free-count
                           0 (eval0 0 Long/MAX_VALUE)
                           1 (search1)
                           2 (search2)
                           3 (search3))]
                (if (= best Long/MAX_VALUE) 0 best)))))))))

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
