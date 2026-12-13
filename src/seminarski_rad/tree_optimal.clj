(ns seminarski-rad.tree-optimal
  (:require [seminarski-rad.data :as data]
            [criterium.core :as crit]
            [seminarski-rad.tree :as oldTree]))




(defn get-sorted-frequenses
  "Returning a map with sorted key value"
  [rows column]
  (into (sorted-map) (frequencies (map column rows))))


(defn get-positiv
  "Returning a map with sorted key value"
  [rows column]
  (frequencies (map column (filter (fn [x] (= :yes (data/target x)) ) rows  ))))


(defn counting-positivs-from-ds
  "docstring"
  [rows kolona value]

  (count (filter (fn [d]
                   (and
                     (some? (kolona d)) (== value (kolona d) )
                              (= :yes (data/target d))))
                 rows)))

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



(defn cumulative-frequency
  "From two vectors of sorted frequences and positive frequences we form vector of acumulative values from bouth"
  [f p]
  (first
    (reduce (fn [[acc cum cum-p] [value cnt]]
              (let [cum   (+ cum cnt)
                    cum-p (+ cum-p (get p value 0))]
                [(conj acc [value cum cum-p]) cum cum-p]))
            [[] 0 0]
            f)))


(defn get-splits-from-column-numeric
  "Returning vector of questions like this question = {:column :age :value 30 :gain 208.90} for one column in a rows"
  [rows total total-p column]

  (let [cumulative (cumulative-frequency (get-sorted-frequenses rows column) (get-positiv rows column))
        ]


    (reduce (fn [acc x] (conj acc
                              {:column column :value (first x) :gain (inf-gain-compact total total-p (second x) (last x))  })
              ) [] cumulative)))

(defn get-splits-from-column-categorical
  "Returning all splits for categorical column"
  [rows total total-p column]
  (let [f (remove (fn [x] (= (second x) total)) (frequencies (map column rows)))
        f-p (frequencies (map column (filter (fn [x] (= :yes (data/target x)) ) rows  )))]


    (reduce (fn [acc x] (conj acc
                              {:column column :value (first x) :gain (inf-gain-compact total total-p (second x) (get f-p (first x) 0))}
                              ) ) [] f )))

(defn get-splits-from-column
  "Choosing between numeric and categoric function"
  [rows total total-p column]
  (if (number? (column (first rows)) ) (butlast (get-splits-from-column-numeric rows total total-p column))
                                       (get-splits-from-column-categorical rows total total-p column)))

(defn min-gain
  "returning min value of a sequence of questions ex: question = {:column :age :value 30 :gain 208.90}"
  [questions]
  (reduce (fn [m x] (if (< (:gain x) (:gain m)) x m))
          (first questions) (rest questions)))


(defn best-split [rows]
  (let [total (count rows)
        total-p (count (filter (fn [d] (= :yes (:survived d) ))rows))]
    (reduce (fn [m x](let [t (min-gain (get-splits-from-column rows total total-p x)) ]
                       (cond
                         (nil? t) m
                         (nil? m) t
                         (< (:gain m) (:gain t)) m
                         :else t)))
            nil
            data/columns)))

(defn leaf [rows]
  (if (empty? rows) {}
                    {:leaf true :n (count rows) :prediction (key (apply max-key val (frequencies (map data/target rows))))})
  )

(defn match-row
  "Da li red ide u levu granu, po konvenciji iz cumulative-frequency"
  [column value row]
  (let [v (column row)]
    (cond
      (nil? v)        false
      (number? value) (<= v value)
      :else           (= v value))))

 (defn split-rows
  "docstring"
  [column val rows]
  (let [g (group-by #(match-row column val %) rows)]
    [(vec (g true)) (vec (g false))])
  )

(defn build-tree
  "Buillding the tree"

  ([rows]
   (build-tree rows 6 0))

  ([rows m]
   (build-tree rows m 0))

  ([rows m n]
  (let [b-split (best-split rows)]
    (if (or (nil? b-split) (>= n m))
      (leaf rows)

      (let [[da ne] (split-rows (:column b-split) (:value b-split) rows )]
        {

         :n (count rows)
         :question b-split
         :yes (build-tree da m (+ 1 n))
         :no (build-tree ne m (+ 1 n)) })))))

(defn predict
  "Predicting outcome of the row via trained tree"
  [node row]
  (if (some? (:leaf node))
    (:prediction node)
    (let [q (:question node)]
      (if (match-row (:column q) (:value q) row)
        (predict (:yes node) row)
        (predict (:no node ) row)))))

(defn sample
  "Calculating probability for sample"
  [n m s j]
  (/ (- m s)
     (+ 1 (- n j))))

(defn split-train-test
  "spliting rows into train(1-p) and test(p) groups with same persentage of the target class"
  [rows p]
  (let [total-p (count (filter #(= :yes (:survived %)) rows)  )
        total-n (count (filter #(= :no (:survived %)) rows)  )
        m-p (int (* total-p p))
        m-n (int (* total-n p))
        ]
    (take 2 (reduce (fn [[test train s-p s-n j-p j-n ] x]
              (if (= :yes (:survived x))
                (if (< (rand) (sample total-p m-p s-p j-p))
                  [(conj test x) train  (inc s-p) s-n (inc j-p) j-n]
                  [test (conj train x)  s-p s-n (inc j-p) j-n])
                (if (< (rand) (sample total-n m-n s-n j-n))
                  [ (conj test x) train s-p (inc s-n) j-p (inc j-n)]
                  [ test (conj train x) s-p s-n j-p (inc j-n)])))
            [[] [] 0 0 1 1] rows))))

(defn get-confusion-matrix
  "returning Tp Tn Fp Fn matrix"
  [tree test-ds]

  (reduce (fn [[TP TN FP FN] x]
            (let [p (predict tree x)
                  actual (:survived x)]
              (case [actual p]
                [:yes :yes] [(inc TP) TN FP FN]
                [:yes :no] [TP TN FP (inc FN)]
                [:no :no] [TP (inc TN) FP FN]
                [:no :yes] [TP TN (inc FP) FN])))
          [0 0 0 0] test-ds))
(defn classification-metrics
  "Returning percisio, recall, accuracy, F1 metrics"
  [confision]
  (let [Tp (first confision)
        Tn (second confision)
        Fp (nth confision 2)
        Fn (nth confision 3)
        positiv (+ Tp Fn)
        all (reduce + confision)
        accuracy (/ (+ Tp Tn) all)
        percision (/ Tp (+ Tp Fp))
        recall (/ Tp positiv)]

    {
     :accuracy (double accuracy)
     :percision (double percision)
     :recall (double recall)
     :f1 (* 2.0 (/ (* percision recall) (+ percision recall)))
     }))
