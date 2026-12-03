public class FirstElementPivot implements PivotStrategy {
    @Override
    public int choosePivotIndex(int[] a, int lo, int hi) {
        return lo;
    }
}
