# AIE 303 – Algorithm Design & Analysis Homework

This repository contains homework assignments and algorithm implementations developed for the **AIE 303 (Algorithm Design & Analysis)** course.

## Contents

- **[AIE303-HW1-Sorting](./AIE303-HW1-Sorting)**: Empirical runtime comparison and analysis of classic sorting algorithms (`Merge Sort`, `Quick Sort` with multiple pivot strategies, and `Heap Sort`) implemented in Java.
# AIE303 - HW1: Empirical Analysis of Sorting Algorithms

This project implements and benchmarks classic comparison-based sorting algorithms in Java across varying input sizes and array distributions.

## Implemented Algorithms & Strategies

- **Merge Sort** (`MergeSort.java`): Divide-and-conquer recursive sorting algorithm with $O(n \log n)$ worst-case time complexity.
- **Heap Sort** (`HeapSort.java`): In-place comparison-based sorting algorithm utilizing a binary heap structure.
- **Quick Sort** (`QuickSort.java`): Partition-based sorting algorithm supporting modular pivot selection via the `PivotStrategy` interface:
  - **First Element Pivot** (`FirstElementPivot.java`)
  - **Random Element Pivot** (`RandomElementPivot.java`)
  - **Median-of-Three Pivot** (`MidOfFirstMidLastPivot.java`)

## Project Structure

```text
AIE303-HW1-Sorting/
├── src/
│   ├── ArrayGenerator.java         # Generates random, sorted, reverse-sorted, and duplicate arrays
│   ├── SortingAlgorithm.java       # Common interface for sorting algorithms
│   ├── Sorters.java                # Wrapper/utility class for sorting execution
│   ├── MergeSort.java              # Merge Sort implementation
│   ├── HeapSort.java               # Heap Sort implementation
│   ├── QuickSort.java              # Quick Sort implementation
│   ├── PivotStrategy.java          # Strategy interface for Quick Sort pivot selection
│   ├── FirstElementPivot.java      # Selects the first element as pivot
│   ├── RandomElementPivot.java     # Selects a random element as pivot
│   ├── MidOfFirstMidLastPivot.java # Selects the median of first, middle, and last elements
│   └── Test.java                   # Benchmark runner and execution timer
└── README.md