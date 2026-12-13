(ns seminarski-rad.tree-optimal2
  (:require [seminarski-rad.data :as data]
            [criterium.core :as crit])
  (:import (javax.management MBeanTrustPermission)))

;Mv - Dict in form {:feature1 []-M1 :feature2 []-M2 ... :target []}

; Mi - Vector of dicts in form: [[v1, id] [v2 id] []...]. v1,v1.. is a sorted order of of the i-th feature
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
            (let [
                  id (second x)]
              (if (contains? l id)
                [(conj ml x) mr]
                [ml (conj mr x)]
                )))
          [[] []] m))



;TODO Odluciti na koji nacin skladistim surrvived da li pravim recnik ili vektor u MV
(defn leaf [m-target]

  (let [n (count m-target)
        n-p (count (filter #(= % 1) m-target) )]

    (if (empty m-target) {}
                         {:leaf true :n n :prediction (if (>= n-p (/ n 2)) 1 0) :probability (float (/ n-p n))})))



(defn find-best-question
  [mv]
  )



(defn form-l-numeric
  "From question and vector m  forming set l"
      [question mi]
  (let [val (:value question)]
    (loop [v mi
           rez []]
          (if (and (seq v) (<= (first (first v)) val))
            (recur (rest v)
                   (conj rez (second (first v))))
            (set rez)))
    ))

(defn form-l-categoric
  "From question and vector m  forming set l"
  [question mi]
  (let [val (:value question)]
    (loop [v mi
           rez []]
      (if (and (seq v) (= (first (first v)) val))
        (recur (rest v)
               (conj rez (second (first v))))
        (set rez)))
    ))

(defn form-l [question mi]
  (if (number? (:value question))
    (form-l-numeric    (:value question) mi)
    (form-l-categoric (:value question) mi)))

(defn split-mv
  "Returning vector in format [ {question} mvl mvr]"
  [mv]
(let [question (find-best-question mv)
      l (form-l question ((:column question) mv))]
      (conj (reduce (fn [[mvl mvr] x]
                  (let [mi (x mv)
                        s (split-m l mi)
                        mil (first s)
                        mir (second s)]
                       [(assoc mvl x mil) (assoc mvr x mir)] ))
              [{} {}] data/columns) question)
  ))

(defn train
  ([mv]
   (train mv 6 0))
  ([mv d]
   (train mv d 0))
  ([mv d i]
   (if (or (= d i) (=  0 1))
     ;TODO Obratiti paznju na surrvived/ target klasu

     (leaf (data/target mv))
     (let [split (split-mv mv)
           mvl (nth split 0)
           mvr (nth split 1)
           question (last split)]

       {
        :n (count (data/target mv))
        :question question
        :left (train mvl d (inc i))
        :right (train mvr d (inc i))
        })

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