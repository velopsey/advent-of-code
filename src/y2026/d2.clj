(ns y2026.d2
  (:require [clojure.string :as str]))

(def input (slurp "data/y2026/d2.txt"))

(defn parse [s] (str/trim-newline s))

(def data (parse input))

(def dummy-data "roygbv")
(def dummy-data1 "vbgyor")
(def dummy-data2 "vvvvvv")

;; (defn solve [col]
;;   (first (reduce
;;           (fn [[count prev] curr]
;;             [(+ count (dist (index prev col) (index curr col))) curr])
;;           [0 \r]
;;           col)))

(def position {\r 0, \o 1, \y 2, \g 3, \b 4, \v 5})

(defn dist [from to] (inc (mod (- to from 1) (count position))))

;; part 1
(defn part-one [program]
  (let [positions (map position (cons \r program))]
    (reduce + (map dist positions (rest positions)))))

(comment
  (part-one data) ;; 3400
  (part-one dummy-data)
  (part-one dummy-data1)
  (part-one dummy-data2))

(def dummy-data3 "vrvbvg") ;; rvvvbg / 33
(def dummy-data4 "groovyyoyo") ;; 55
(def dummy-data5 "roygbvroygbvroygbv")

(defn from-start [c]
  (dist (position \r) (position c)))

(defn part-two [program]
  (part-one (sort-by from-start > program)))

(comment
  (part-two dummy-data3)
  (part-two dummy-data4)
  (part-two dummy-data5)
  (part-two data) ;;  5599
  )
