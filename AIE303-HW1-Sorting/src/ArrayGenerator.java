import java.util.Random;

public final class ArrayGenerator {
    private static final long SEED = 42L;
    private ArrayGenerator() {}

    public static int[] equal(int n) {
        int[] a = new int[n];
        java.util.Arrays.fill(a, 7);
        return a;
    }

    public static int[] random(int n) {
        Random r = new Random(SEED);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = r.nextInt(1_000_000);
        return a;
    }

    public static int[] increasing(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i;
        return a;
    }

    public static int[] decreasing(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = n - i;
        return a;
    }
}
