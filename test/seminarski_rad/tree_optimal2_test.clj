(ns seminarski-rad.tree-optimal2-test
  (:require [midje.sweet :refer :all]
            [seminarski-rad.data :as data]
            [seminarski-rad.tree-optimal :as optimal]
            [seminarski-rad.tree-optimal2 :as tree]))

(def rows
  [{:pclass 3.0 :sex :male   :age 10.0 :fare 7.0  :embarked :southampton :survived :no}
   {:pclass 1.0 :sex :male :age 20.0 :fare 70.0 :embarked :cherbourg   :survived :yes}
   {:pclass 2.0 :sex :female :age 3.0 :fare 8.0  :embarked :southampton :survived :yes}
   {:pclass 3.0 :sex :female   :age 40.0 :fare 10.0  :embarked :queenstown  :survived :no}])

(def mv (tree/get-mv rows))

(facts "get-mv"
       (:age mv) => [[3.0 2] [10.0 0] [20.0 1] [40.0 3]]
       (:sex mv) => [[:female 2] [:female 3] [:male 0] [:male 1]]
       (:survived mv) => [:no :yes :yes :no])

(facts "split-m - id-s from set goes left others goes rigth"
       (tree/split-m #{0 1} (:age mv))=> [[[10.0 0] [20.0 1]]   [[3.0 2] [40.0 3]]] )


(tabular
  (facts "inf-gain formula"
         (tree/inf-gain-compact 4 2 ?l ?l-p ) => (roughly ?gain 0.001))
  ?l ?l-p ?gain
  2 2 0.0
  2 1 1.0
  1 1 0.666)

(facts "form-l Returning set of id values that goes to left split "
       (tree/form-l {:column :age :value 10} (:age mv) ) => #{2 0}
       (tree/form-l {:column :embarked :value :southampton} (:embarked mv)) => #{0 2})

(facts "count-positive from mi counting positive target class"
       (tree/count-positive (:age mv) (:target mv)) => 2
       (tree/count-positive (:sex mv) (:target mv)) => 2)

(fact "best-question-for-column"
      TODO)

(facts "split-mv")

