
public class MergeSort implements SortingAlgorithm {
    private final int parts;

    public MergeSort(int parts) {
        if (parts != 2 && parts != 3)
            throw new IllegalArgumentException("parts must be 2 or 3");
        this.parts = parts;
    }

    @Override
    public void sort(int[] a) {
        if (a.length < 2)
            return;
        int[] aux = new int[a.length];
        if (parts == 2)
            sort2(a, aux, 0, a.length);
        else
            sort3(a, aux, 0, a.length);
    }

    private void sort2(int[] a, int[] aux, int lo, int hi) {
        if (hi - lo < 2)
            return;
        int mid = lo + (hi - lo) / 2;
        sort2(a, aux, lo, mid);
        sort2(a, aux, mid, hi);
        merge2(a, aux, lo, mid, hi);
    }

    private void sort3(int[] a, int[] aux, int lo, int hi) {
        int len = hi - lo;
        if (len < 2)
            return;
        int m1 = lo + (len + 2) / 3;
        int m2 = lo + (2 * len + 2) / 3;
        sort3(a, aux, lo, m1);
        sort3(a, aux, m1, m2);
        sort3(a, aux, m2, hi);
        merge3(a, aux, lo, m1, m2, hi);
    }

    private static void merge2(int[] a, int[] aux, int lo, int mid, int hi) {
        System.arraycopy(a, lo, aux, lo, hi - lo);
        int i = lo, j = mid;
        for (int k = lo; k < hi; k++) {
            if (i >= mid)
                a[k] = aux[j++];
            else if (j >= hi)
                a[k] = aux[i++];
            else if (aux[j] < aux[i])
                a[k] = aux[j++];
            else
                a[k] = aux[i++];
        }
    }

    private static void merge3(int[] a, int[] aux, int lo, int m1, int m2, int hi) {
        System.arraycopy(a, lo, aux, lo, hi - lo);

        int i = lo, j = m1, l = m2;
        for (int k = lo; k < hi; k++) {
            boolean hasI = i < m1, hasJ = j < m2, hasL = l < hi;

            int best = -1;
            if (hasI)
                best = 0;
            if (hasJ && (best < 0 || aux[j] < aux[i]))
                best = 1;
            if (hasL && (best < 0 || (best == 0 ? aux[l] < aux[i] : aux[l] < aux[j])))
                best = 2;
            if (best == 0)
                a[k] = aux[i++];
            else if (best == 1)
                a[k] = aux[j++];
            else
                a[k] = aux[l++];
        }
    }
}
