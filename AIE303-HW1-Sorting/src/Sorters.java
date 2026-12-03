public final class Sorters {
    private Sorters() {}

    public static void mergeSort(int[] arrayToSort, String numberOfPartitions) {

        SortingAlgorithm alg;

        if ("TwoParts".equals(numberOfPartitions))
            alg = new MergeSort(2);
        else if ("ThreeParts".equals(numberOfPartitions))
            alg = new MergeSort(3);
        else throw new IllegalArgumentException("Invalid numberOfPartitions: " + numberOfPartitions);

        alg.sort(arrayToSort);
    }

    public static void heapSort(int[] arrayToSort) {

        new HeapSort().sort(arrayToSort);
    }

    public static void quickSort(int[] arrayToSort, String pivotType) {

        PivotStrategy p;

        if ("FirstElement".equals(pivotType))
            p = new FirstElementPivot();
        else if ("RandomElement".equals(pivotType))
            p = new RandomElementPivot();
        else if ("MidOfFirstMidLastElement".equals(pivotType))
            p = new MidOfFirstMidLastPivot();
        else throw new IllegalArgumentException("Invalid pivotType: " + pivotType);
        new QuickSort(p).sort(arrayToSort);
    }
}
