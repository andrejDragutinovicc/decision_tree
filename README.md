# Decision tree by Andrej Dragutinovic

Project was made as a class project whit help of my mentor and professor Dragan Djuric.

## Usage

Main usage of this project is predicting a target class out of a dataset using decision tree classification metod.

All steps are implemented directly in this project, from loading the data, ower splitting it into train and test, through training the tree to evaluating the metrics and performance. 

## Overview

There are tree(3) different implementations of the same algorithm. From naive approach to the optimal one. Each one represent my knowledge of decision tree algorithm and Clojure in general at the time. So this shows my personal improvement with both through the time.   

## First, naive, Implementation

The basic knowledge of the algorithm i got from the Stanford Machine Learning Lecture available on  [YouTube](https://www.youtube.com/watch?v=wr9gUr-eWdA). Based on that instructions i implement the first naive way of algorithm. 

Main point of this implementation is based on Gini formula and information gain. 

Program was finding best split by trying every possible one and calculating inf-gain.

[Formula]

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
This implementation follows the "book" and implements it right away with brute force. We can say that its a Inefficient way with the overall time complexity O (D*M*N^2), which is bad for usage but good for reference for next approaches.


## Secound, better, implemetation

 ### Idea
 The idea behind this implementation was to mathematically simplify gini formula in order to get better results. After multiple steps of modifying the formula I end up with this result. 

 [Slika iz sveske]

This formula doesn't calculate the exact value of gini, but it gave us an opportunity to compare all splits and get the best one without splitting each one. 

### Implementation

How it's done. In order to calculate the value of the split we just need to constant values, total (#total rows) and total-p(#rows with positive target column), and two relative values for each potential split, l and l-p (#of rows that potential goes to left split, Rl and # of positive rows that goes to left split).

This idea is implemented like this: for every column we are getting all possible splits by calculating sorted frequencies from the column, as well as the frequencies from just a positive rows. We use those two vectors to form a vector of cumulative frequencies for both "all" and "just positive" vales. So at the end we are left with a vector looking like this <br> [[value1 l1 l-p1] [value2 l2 l-p2] ...]


**value-i** - A distinct value of column<br>
**l-i** - Number of rows that have a column value smaller than value(i)  
**l-p-i** - Number of positive rows that have a column value smaller than value(i)

After getting the vector of cumulative values calculating the compact_gini index is constant time.

### Complexity and benchmarks

N - #rows <br>
M - #features <br>
K - number of distinct values in column


First we are going to analyze complexity of each split.<br>

Since the calculating the gini index is constant time, a whole complexity adds up to computing cumulative values vector.

Complexity of it is N(for mapping rows) + 2N(for getting frequencies one for positive one for all) + KLogK (for sorting the frequencies). Times the number of columns.

That is in BigO notation: O(M(N + KlogK))<br>But in the worst case scenario K can be equal to N so it adds up to:

#### **Time complexity: O(MNlogN)**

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
- 

