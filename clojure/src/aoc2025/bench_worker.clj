(ns aoc2025.bench-worker
  (:require [clojure.string :as str]))

(defn- run-day! [day]
  (let [day-num (long day)
        ns-sym (symbol (format "aoc2025.day%02d" day-num))
        input-path (format "../resources/day%d-input.txt" day-num)]
    (require ns-sym)
    (let [main-fn (ns-resolve ns-sym '-main)]
      (when-not main-fn
        (throw (ex-info "missing -main function" {:day day-num :ns ns-sym})))
      (binding [*out* (java.io.StringWriter.)
                *err* (java.io.StringWriter.)]
        (main-fn input-path)))))

(defn -main [& _]
  (println "READY")
  (flush)
  (loop []
    (when-let [raw (read-line)]
      (let [line (str/trim raw)]
        (if (= line "QUIT")
          (do
            (println "BYE")
            (flush))
          (do
            (try
              (let [day (Long/parseLong line)]
                (run-day! day)
                (println "OK"))
              (catch Throwable t
                (println (str "ERR " (.getMessage t)))))
            (flush)
            (recur)))))))
