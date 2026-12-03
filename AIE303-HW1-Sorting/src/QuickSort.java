
public class QuickSort implements SortingAlgorithm {

    private final PivotStrategy pivotStrategy;

    public QuickSort(PivotStrategy pivotStrategy) {
        this.pivotStrategy = pivotStrategy;
    }

    @Override
    public void sort(int[] a) {
        if (a == null || a.length <= 1) {
            return;
        }

        quickSort(a, 0, a.length - 1);
    }

    private void quickSort(int[] a, int lo, int hi) {

        if (lo < hi) {

            int pivotIndex =
                    pivotStrategy.choosePivotIndex(a, lo, hi);

            swap(a, pivotIndex, hi);

            int q = partition(a, lo, hi);

            quickSort(a, lo, q - 1);
            quickSort(a, q + 1, hi);
        }
    }


    private int partition(int[] a, int lo, int hi) {

        int pivot = a[hi];
        int i = lo - 1;

        for (int j = lo; j < hi; j++) {

            if (a[j] <= pivot) {
                i++;
                swap(a, i, j);
            }
        }

        swap(a, i + 1, hi);

        return i + 1;
    }

    private static void swap(int[] a, int i, int j) {

        int temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }
}
