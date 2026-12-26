(ns seminarski-rad.tree-optimal2
  (:require [seminarski-rad.data :as data]
            [criterium.core :as crit]))

;Mv - Dict in form {:feature1 []-M1 :feature2 []-M2 ... :target {}}

; Mi - Vector of dicts in form: [[v1, id] [v2 id] []...]. v1,v1.. is a sorted order of of the i-th feature
;and id is id of the row that that value is from;

;l - set of id-s who goes to left subtree
;r - set of id-s who goes to right subtree











(defn sort-column
  "From rows forming sorted vector [[value id] ...] for one column"
  [rows column]
  (vec (sort-by first
                (map-indexed (fn [id row] [(column row) id]) rows))))

(defn get-mv
  "From rows forming {:feature1 M1 :feature2 M2 ... :target [...]}"
  [rows]
  (reduce (fn [mv column]
            (assoc mv column (sort-column rows column)))
          {data/target (mapv data/target rows)}
          data/columns))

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



(defn leaf [mv]

  (let [target (data/target mv)
        n (count ((first data/columns) mv))
        n-p (count (filter #(= (get target (second %)) :yes) ((first data/columns) mv))) ]

    (if (zero? n) {}
                         {:leaf true :n n :prediction (if (>= n-p (/ n 2)) :yes :no) :probability (float (/ n-p n))})))

(defn inf-gain-compact
  "Calculating inf-gain with gini index but with simpify formula just with total, toatal+, l, l+"
  [total total-p l l-p]
  (let [l-n (- l l-p)
        r-p (- total-p l-p)
        r (- total l)
        r-n (- r r-p)]
    (+ (/ (double (* l-p l-n))
          l)
       (/ (double (* r-p r-n))
          r))))





(defn  count-possitive
  "Giving number of positive in a vector gr"
 [gr target]

  (reduce (fn [acc x]
            (if  (=  (get target (second x)) :yes)
              (inc acc)
              acc))0 gr) )

(defn best-question-from-column-categorical
  [m column target total total-p]
  (reduce (fn [best gr]
            (let [l (count gr)
                  l-p (count-possitive gr target)]
              (if (= l total)
                best
                (let [gain (inf-gain-compact total total-p l l-p)]
                  (if (or (nil? best) (< gain (:gain best)))
                    {:gain gain :column column :value (first (first gr))}
                    best)))))
          nil (partition-by first m))
  )
(defn best-question-for-column-numeric
  [m column target total total-p]
  (loop [q-m nil
         l 1
         l-p (if (= (get target (second (first m)) ) :yes) 1 0)
         prev-value (first (first m))
         ]
    (if (>= l total)
      q-m
      (let
        [t (nth m l)
         ]
        (if (= (first t) prev-value)
          (recur q-m (inc l) (if (= (get target (second t) ) :yes) (inc l-p) l-p ) prev-value)
          (let [gini (inf-gain-compact total total-p l l-p)]
            (cond
              (or (nil? q-m) (< gini (:gain q-m))) (recur {:gain gini :column column :value prev-value}
                                                          (inc l)
                                                          (if (= (get target (second t) ) :yes) (inc l-p) l-p )
                                                           (first t))
              :else (recur q-m
                           (inc l)
                           (if (= (get target (second t) ) :yes) (inc l-p) l-p )
                           (first t))
               )))))))


(defn best-question-for-column
  [m column target total total-p]
  (if (number? (first (first m)))
    (best-question-for-column-numeric m column target total total-p)
    (best-question-from-column-categorical m column target total total-p))
  )

(defn count-positive [m target]
  (reduce (fn [acc x]
            (if (= (get target x) :yes)
              (inc acc)
              acc)) 0 (map second m)))

(defn find-best-question
  [mv]
  (let [total (count ((first data/columns) mv))
        total-p (count-positive ((first data/columns) mv) (data/target mv))]
    (reduce (fn [m x]
            (let [q-m (x mv)
                  q-t (best-question-for-column q-m x (data/target mv) total total-p)]
              (cond
                (nil? q-t) m
                (nil? m) q-t
                (< (:gain m) (:gain q-t)) m
                :else q-t)))  nil  data/columns)))



(defn form-l-numeric
  "From question and vector m  forming set l"
      [question mi]
  (let [val (:value question)]
    (loop [v mi
           rez []]
          (if (and (seq v) (<= (first (first v)) val))
            (recur (rest v)
                   (conj rez (second (first v))))
            (set rez)))))

(defn form-l-categoric
  "From question and vector m  forming set l"
  [question mi]
  (let [val (:value question)]
    (set (map second
              (filter (fn [x] (= (first x) val)) mi)))))


(defn form-l [question mi]
  (if (number? (:value question))
    (form-l-numeric    question mi)
    (form-l-categoric question mi)))





(defn split-mv
  "Returning vector in format [ {question} mvl mvr]"
  [mv question]
(let [
      l (form-l question ((:column question) mv))
      target (data/target mv)]
      (conj (reduce (fn [[mvl mvr] x]
                  (let [mi (x mv)
                        s (split-m l mi)
                        mil (first s)
                        mir (second s)]
                       [(assoc mvl x mil) (assoc mvr x mir)] ))
              [{data/target target} {data/target target}] data/columns) question)))



(defn train
  ([mv]
   (train mv 6 0))
  ([mv d]
   (train mv d 0))
  ([mv d i]
   (let [question (when (< i d) (find-best-question mv))]
     (if (nil? question)
       (leaf mv)
       (let [[mvl mvr] (split-mv mv question)]
         {:n (count ((first data/columns) mv))
          :question question
          :yes  (train mvl d (inc i))
          :no (train mvr d (inc i))})))))






(defn build-tree
  ([rows]
   (let [mv (get-mv rows)]
     (train mv)
     ))
  ([rows d]
   (let [mv (get-mv rows)]
     (train mv d)
     )))