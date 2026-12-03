import java.util.Random;

public class RandomElementPivot implements PivotStrategy {
    private final Random random = new Random(12345);

    @Override
    public int choosePivotIndex(int[] a, int lo, int hi) {
        return lo + random.nextInt(hi - lo + 1);
    }
}
