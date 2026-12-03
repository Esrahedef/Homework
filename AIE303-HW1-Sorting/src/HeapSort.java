public class HeapSort implements SortingAlgorithm {
    @Override
    public void sort(int[] a) {
        int n = a.length;

        for (int i = n / 2 - 1; i >= 0; i--) siftDown(a, i, n);
        for (int end = n - 1; end > 0; end--) {
            int t = a[0]; a[0] = a[end]; a[end] = t;
            siftDown(a, 0, end);
        }
    }

    private static void siftDown(int[] a, int i, int size) {
        int v = a[i];

        while (true) {
            int child = 2 * i + 1;
            if (child >= size)
                break;
            if (child + 1 < size && a[child + 1] > a[child])
                child++;
            if (a[child] <= v)
                break;

            a[i] = a[child];
            i = child;
        }
        a[i] = v;
    }
}
