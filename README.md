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
#### **That is O(M*N^2) i bigO notation.**

Important think to mention is that algorithm use lot of extra space for splitting every question.

#### Benchmarking
For benchmark tests we are going use a famous Titanic dataset from [GitHub](https://github.com/datasciencedojo/datasets/blob/master/titanic.csv) with maximum depth of 6. The numbers differ from the hardware, for the reference i run it on apple M5 chip and use criterium.core quick_bench function.

#### Results:
- Evaluation count : 48 in 6 samples of 8 calls.  
- **Execution time mean : 11.837833 ms**   
- Execution time std-deviation : 298.443852 µs  
- Execution time lower quantile : 11.605769 ms ( 2.5%)  
- Execution time upper quantile : 12.309528 ms (97.5%)
- Overhead used : 1.608642 ns

#### Classification metrics:
`=> {:accuracy 0.7214, :percision 0.6364, :recall 0.7277, :f1 0.67898}`

### Conclusion 
This implementation follows the "book" and implements it right away with brute force. We can say that its a Inefficient way with the overall time complexity O( (D*M*N^2), which is bad for usage but good for reference for next approaches.



