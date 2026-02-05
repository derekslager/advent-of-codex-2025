(ns aoc2025.runner
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [clojure.test :as t]))

(defn- strip-ext [s]
  (if (str/ends-with? s ".clj")
    (subs s 0 (- (count s) 4))
    s))

(defn- test-namespaces []
  (->> (file-seq (io/file "test"))
       (filter #(.isFile %))
       (map #(.getPath %))
       (filter #(str/ends-with? % "_test.clj"))
       (map #(-> %
                 (str/replace-first #"^test[\\/]" "")
                 strip-ext
                 (str/replace #"[\\/]" ".")
                 (str/replace "_" "-")
                 symbol))
       sort))

(defn -main [& _]
  (let [nses (test-namespaces)]
    (doseq [ns nses]
      (require ns))
    (let [result (apply t/run-tests nses)]
      (when (pos? (+ (:fail result) (:error result)))
        (System/exit 1)))))
