# Decision tree by Andrej Dragutinovic

Project was made as a class project whit help of my mentor and professor Dragan Djuric.

## Usage

Main usage of this project is predicting a target class out of a dataset using decision tree classification metod.

All steps are implemented directly in this project, from loading the data, ower splitting it into train and test, through training the tree to evaluating the metrics and performance. 

## Overview

There are tree(3) different implementations of the same algorithm. From naive approach to the optimal one. Each one represent my knowledge of decision tree algorithm as well as Clojure in general at the time. So this shows my personal improvement with both through the time.   

## First, naive, Implementation

The basic knowledge of the algorithm i got from the Stanford Machine Learning Lecture available on  [YouTube](https://www.youtube.com/watch?v=wr9gUr-eWdA). Based on that instructions i implement the first naive way of algorithm. 

Main point of this implementation is based on Gini formula and information gain. 

Program was finding best split by trying every possible one and calculating inf-gain.

```math
Gini(R) = 1 - \sum_{i=1}^{C} p_i^2
```

```math
InfGain(R) = Gini(R) - \left( \frac{|R_l|}{|R|} \cdot Gini(R_l) + \frac{|R_r|}{|R|} \cdot Gini(R_r) \right)
```

For one with the highest inf-gain value we use for making split/decision. Process continue in a recursive way on both sides of a split until we reach a max-depth of a tree or inf-gain is relevantly small and inefficient to do.

### Complexity and benchmarks
We will firstly analyze the time complexity of one single split of N rows M features and K different values for each feature (K<=N). 
Fuction best-split takes: N*M (for gettig all distinct values from all columns) + K*M*3*N (for every potencial question, K*M, we are first spliting the rows, N, and calculating inf-gain, 2*N, one for gini (Rn) and other for gini(Rl)+ gini(Rr)). 

All together adds up to N*M + K*M*3*N, whit having worst case scenario in mind K=N => TC = N*M + M*N^2. 
#### **That is O(M*N^2) in bigO notation.**

Important think to mention is that algorithm use lot of extra space for splitting every question.

#### Benchmarking
For benchmark tests we are going use a famous Titanic dataset from [GitHub](https://github.com/datasciencedojo/datasets/blob/master/titanic.csv) with maximum depth of 6. The numbers differ from the hardware, for the reference i run it on apple M5 chip and use criterium.core quick_bench function.

#### Results:
- Evaluation count : 18 in 6 samples of 3 calls.
- **Execution time mean : 45.036892 ms**
- Execution time std-deviation : 204.961259 µs
- Execution time lower quantile : 44.788137 ms ( 2.5%)
- Execution time upper quantile : 45.235018 ms (97.5%)
- Overhead used : 1.596982 ns

#### Classification metrics:
` =>{:accuracy 0.8122, :percision 0.7875, :recall 0.7326, :f1 0.7590}`

### Conclusion 
This implementation follows the "book" and implements it right away with brute force. We can say that its a inefficient way with the overall time complexity O (D*M*N^2), which is bad for usage but good for reference for next approaches.


## Secound, better, implemetation

 ### Idea
 The idea behind this implementation was to mathematically simplify gini formula in order to get better results. After multiple steps of modifying the formula I end up with this result. 

<img src="./images/slika1.0.jpg" alt="Izvodjenje" width="400">
<img src="./images/slika1.jpg" alt="Izvodjenje" width="400">

This formula doesn't calculate the exact value of gini, but it gave us an opportunity to compare all splits and get the best one without splitting each one. 

### Implementation

How it's done. In order to calculate the value of the split we just need two constant values, total (#total rows) and total-p(#rows with positive target column), and two relative values for each potential split, l and l-p (#of rows that potential goes to left split, Rl and # of positive rows that goes to left split).

This idea is implemented like this: for every column we are getting all possible splits by calculating sorted frequencies from the column, as well as the frequencies from just a positive rows. We use those two vectors to form a vector of cumulative frequencies for both "all" and "just positive" vales. So at the end we are left with a vector looking like this <br> [[value1 l1 l-p1] [value2 l2 l-p2] ...]


**value-i** - A distinct value of column<br>
**l-i** - Number of rows that have a column value smaller than value(i)  
**l-p-i** - Number of positive rows that have a column value smaller than value(i)

After getting the vector of cumulative values calculating the compact_gini index is constant time. Farther, splitting and training tree is trivial.

### Complexity and benchmarks

N - #rows <br>
M - #features <br>
K - number of distinct values in column<br>
D - Depth of the tree


First we are going to analyze complexity of each split.<br>

Since the calculating the gini index is constant time, a whole complexity adds up to computing cumulative values vector.

Complexity of it is N(for mapping rows) + 2N(for getting frequencies one for positive one for all) + KLogK (for sorting the frequencies). Times the number of columns.

That is in BigO notation: O(M(N + KlogK))<br>But in the worst case scenario K can be equal to N so it adds up to:

#### **Time complexity: O(MNlogN) for one split => O(DMNlogN) for hole tree**

#### Benchmarking

For benchmarking we used the same dataset as well as the same maximum depth of the tree which is 6. Also, I use criterium.core quick_bench function on an apple M5 chip.

- Evaluation count : 204 in 6 samples of 34 calls.
- **Execution time mean : 3.038025 ms**
- Execution time std-deviation : 42.656650 µs
- Execution time lower quantile : 3.005639 ms ( 2.5%)
- Execution time upper quantile : 3.107372 ms (97.5%)
- Overhead used : 1.596982 ns

#### Classification metrics:
`=> {:accuracy 0.8028169, :percision 0.85483871, :recall 0.6162791, :f1 0.71621621}`


We can assume tha the metrics are almost the same as a previous, witch is expected because we didn't change the algorithm we just simplify the way we got the best split at the time. Differance between those two implementation comes from differ in the training and test sets.

### Conclusion 
The overall tie complexity of the algorithm is O(DMNlogN) witch is much batter then the first one. On my example its about 14 times faster. The idea of simplifying the gini formula and the implementation of it really worked out. One at this point I was keep thinking about an algorithm and one think keep striking my mind, after every split we are sorting values again and again. I saw an opportunity in this but at the time I didnt know how to implement it. It took me a time to realize the way to do it, so i did it in the next chapter.


## Third, optimal, implementation

### Idea

As we discuss the main drawback in the previous implementation is obligation to sort the data in every split. As you can imagine there is a repeated work and we are losing the data/knollage that we sorted already in the previous iteration.

Optimal idea is to avoid sorting in every iteration. In order to keep our quick way of calculating ing-gain we still need the data in the increasing array. That means that we can not avoid sorting. Obvious idea is to sort data ones and somehow keep everything in order during the training. 

In order to implement this mechanism i needed to change the way of loading the data. I stopped memorizing the rows like a vector of dicts and started doing it like a M sorted vectors of values. So for every feature i keep the sorted values with duplicates. The problem that appeared is after finding best split how to split the data to keep it in sorted vector. The solution that i found is to introduce rows indexing. This way I can keep track of all id-s that goes to left split, so all the others goes to right. So when i form l, that is set of id-s that goes to left split, i can split every M features into two sorted vectors and form the data for next run in linear time.

### Notation 

- Mv - the representation of all data in form of dict with keys being features and values being Mi
- Mi - the sorted vector by values, whith the id of the row that value is from. In form of vector of vectors like [value1 id1] 
- Mil/Mir - Vectors like Mi but just with values that goes to Lieft/Right split.
- set-l - from form-l = set of id-s that goes to left split

### Implementation 

First and most time consumig art of the algorithm is to form Mv. Algorithm is going throw every feature (M) and indexing rows and sorting them by value. That way we can get desired dict in form of {:column1 M1 :column2 M2...}

This process takes O (MNLogN) (for every M we need to sort N values)

The splitting idea after getting Mv is pretty simple. We are finding best question with the same formula as last implementation, the difference is that the values are already sorted so we dont have to pay additional LogK (logN at worst case) at every split. So we are going throw every column and finding best split for each and comparing each one to find the optimal split for hole set. Since we have a duplicates at Mi its more challenging to keep truck of the duplicates so implementations of those functions are more complex byt still in linear time.

The main trick is the splitting Mv into two Mvl and Mvr after finding best question. We keep truck of the column that we got best question from lets say column i. So in order to form set of all id-s that goes left (set-l) we are going throw the Mi and memorizing all id-s that have value smaller or equal than the one in best question. This is the fastest way to for set-l. After that we are going throw every Mj and if id-j is in set-l we are putting it in Mjl otherwise in MJr. And at the end we are forming Mvl and Mvr out of all Mj=jl ad Mjr. This process is not very expensive we are just going throw every value of the set ones for finding best questio ones for splitting Mv.

Other than spitting the process is similar to the previous implementations.

### Complexity and benchmarks

N - #rows <br>
M - #features <br>
K - number of distinct values in column<br>
D - Depth of the tree

As we discuss before the most expensive part is sorting in the beginning that takes O(M*N*LogN).
And for the rest of the training is O(M*N) so the hole complexity of the algorithm is:

#### Time complexity in BigO notation O (M*N*LogN + M*N*D) => O (M*N*(LogN + D))

This complexity seems better than the previous (O (D*M*NLogN)) but that is in the worst case scenario. In the other case the previous solution has O(D*M*N*LogK). So when we compare this two solutions we got O((D+logN)/(D*LogK)) => <img src="./images/izvodjenjePNG.png" alt="Izvodjenje" width="400">

We can see that this algorithm is better that the previous one if we have big enough K or D. So for the data sets with a lot of numerical values the implementation 3 is better or for deep tree-s. And the secound one is better if we have lot of data (N) with same values (small K)


#### Benchmarking

For benchmarking we used the same dataset as well as the same maximum depth of the tree which is 6. Also, I use criterium.core quick_bench function on an apple M5 chip.

- Evaluation count : 22380 in 60 samples of 373 calls.
- **Execution time mean : 2.713241 ms**
- Execution time std-deviation : 24.361831 µs
- Execution time lower quantile : 2.690127 ms ( 2.5%)
- Execution time upper quantile : 2.779180 ms (97.5%)
- Overhead used : 1.598889 ns

As we can see the results are not deffer a lot. That is because of the dataset that is trained on 499 rows with big K value only in 2 features. 


#### Classification metrics:

=> {:accuracy 0.80751173, :percision 0.868852459, :recall 0.616279, :f1 0.7210884}<br>
As we expected the results are pretty much the same since we use same formula but different  approach.



### Conclusion 

In worst case scenario the third implementation is better since the complexity O(M*N*(LogN + D)) is smaller than O(D*M*N*LogN). But there are real datasets that will give worse results than the secund implementation. So in theory third implementation is the best, but in practise that might not be the case for everi data set.


## Honorable mentions 

### Random sampling

Splitting dataset into train and test is done by function that i wrote. I is done in a way that both train and test contains same percentage witch is important for evaluating results. Sampling formula that i used is from book [Pearls of Algorithm Engineering, prof Poalo Ferragina](https://www.cambridge.org/core/books/pearls-of-algorithm-engineering/95061352D7263CCCBD4F243018236EB2), its a book that is used in a class of Advanced algorithm engineering that i was a part of.

### Comparing to a sk-learn library


When we talk about prediction metrics they are the same in all tree implementations as well as in sk-learn library. The differance becomes noticeable in time needed for tanning. Mine two best implementations have 3.04 and 2.72ms mean time, on the other hand mean for sk-learn algorithm is 0.68ms. That is about 4-5 times faster than mine. There is probably way to speed up algorithm by using different data structures. Since the sk-learn is compiled library that is being optimized for years by the team of programmers, i am happy with the results in Clojure. I am also proud of me figuring out way to optimize algorithm and implementing it.