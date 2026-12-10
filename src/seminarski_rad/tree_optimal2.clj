(ns seminarski-rad.tree-optimal2
  (:require [seminarski-rad.data :as data]
            [criterium.core :as crit]))

;Mv - Dict in form {:feature1 []-M1 :feature2 []-M2 ... :target []}

; Mi - Vector of dicts in form: [{v1, id} {v2 id} {}...]. v1,v1.. is a sorted order of of the i-th feature
;and id is id of the row that that value is from;

;l - set of id-s who goes to left subtree
;r - set of id-s who goes to right subtree











(defn get-mv
  "returning vector of m-s from rows"
  [rows]

  )

(defn split-m
  "Splitting Mi into Mir and Mil (right-left)"
  [l m]
  (reduce (fn [[ml mr] x]
            (let [v (first x)
                  id (second x)]
              (if (contains? l id)
                (conj ml x)
                (conj mr x)))) m))




(defn leaf [mv]
  )

(defn train
  ([mv]
   (train mv 6 0))
  ([mv d]
   (train mv d 0))
  ([mv d i]
   (if (or (= d i) (=  0 1))
     (leaf (data/target mv))
     ()

     )))






(defn build-tree
  ([rows]
   (let [mv (get-mv rows)]
     (train mv)
     ))
  ([rows d]
   (let [mv (get-mv rows)]
     (train mv d)
     ))

  )