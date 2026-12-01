(ns y2026.d1
  (:require [clojure.string :as str]))

(def input (slurp "data/y2026/d1.txt"))

(defn parse [s]
  (->> (str/split-lines s)
       (map parse-long)))

(def data (parse input))

(def dummy-data [57 57 55 57 76 78 57 45 43 78 43 76 43 78 57 45 57 76 43 43 76])

;; first try

;; (->> data
;;      frequencies
;;      (sort-by val >)
;;      (take 3)
;;      (map first)
;;      (reduce *))

(defn solve [cmp nums]
  (->> nums
       frequencies
       (sort-by val cmp)
       (take 3)
       (map key)
       (reduce *)))

(comment
  (solve > data)   ;; => 76923790
  (solve < data)   ;; => 117046800
  )