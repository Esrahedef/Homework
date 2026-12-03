public class MidOfFirstMidLastPivot implements PivotStrategy {
    @Override
    public int choosePivotIndex(int[] a, int lo, int hi) {
        int mid = lo + (hi - lo) / 2;
        int x = a[lo], y = a[mid], z = a[hi];
        if ((x <= y && y <= z) || (z <= y && y <= x)) return mid;
        if ((y <= x && x <= z) || (z <= x && x <= y)) return lo;
        return hi;
    }
}
