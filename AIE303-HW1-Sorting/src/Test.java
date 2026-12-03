
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Consumer;


public class Test {

    private static final int RUNS = 5;
    private static final int[] SIZES = {1000, 10000, 100000};

    private static final int ALGORITHM_WIDTH = 44;
    private static final int CELL_WIDTH = 12;

    static boolean isSorted(int[] array) {
        for (int i = 1; i < array.length; i++) {
            if (array[i - 1] > array[i]) {
                return false;
            }
        }
        return true;
    }


    static double measure(Consumer<int[]> sorter, int[] original) {
        double total = 0;

        for (int run = 0; run <= RUNS; run++) {

            int[] copy = original.clone();

            long start = System.nanoTime();

            try {
                sorter.accept(copy);
            } catch (StackOverflowError error) {
                return -1;
            }

            double elapsedMs =
                    (System.nanoTime() - start) / 1_000_000.0;

            if (!isSorted(copy)) {
                throw new IllegalStateException("Array is not sorted!");
            }

            if (run > 0) {
                total += elapsedMs;
            }
        }

        return total / RUNS;
    }

    static void correctnessTests() {

        java.util.Random random = new java.util.Random(1);

        for (int n = 0; n <= 40; n++) {

            for (int test = 0; test < 20; test++) {

                int[] array = new int[n];

                for (int i = 0; i < n; i++) {
                    array[i] = random.nextInt(10);
                }

                int[] reference = array.clone();
                Arrays.sort(reference);

                for (String partition :
                        new String[]{"TwoParts", "ThreeParts"}) {

                    int[] copy = array.clone();

                    Sorters.mergeSort(copy, partition);

                    if (!Arrays.equals(copy, reference)) {
                        throw new AssertionError(
                                "MergeSort failed: " + partition
                                        + ", n=" + n);
                    }
                }

                int[] heapCopy = array.clone();
                Sorters.heapSort(heapCopy);

                if (!Arrays.equals(heapCopy, reference)) {
                    throw new AssertionError(
                            "HeapSort failed, n=" + n);
                }

                for (String pivot :
                        new String[]{
                                "FirstElement",
                                "RandomElement",
                                "MidOfFirstMidLastElement"
                        }) {

                    int[] copy = array.clone();

                    Sorters.quickSort(copy, pivot);

                    if (!Arrays.equals(copy, reference)) {
                        throw new AssertionError(
                                "QuickSort failed: " + pivot
                                        + ", n=" + n);
                    }
                }
            }
        }

        try {
            Sorters.mergeSort(new int[3], "FourParts");
            throw new AssertionError(
                    "Invalid partition was accepted.");
        } catch (IllegalArgumentException expected) {
        }

        try {
            Sorters.quickSort(new int[3], "LastElement");
            throw new AssertionError(
                    "Invalid pivot was accepted.");
        }
        catch (IllegalArgumentException expected) {
        }

        System.out.println("All correctness tests passed.\n");
    }


    private static void printTableBorder() {

        System.out.print(
                "+" + "-".repeat(ALGORITHM_WIDTH + 2) + "+"
        );

        for (int i = 0; i < 12; i++) {
            System.out.print(
                    "-".repeat(CELL_WIDTH + 4) + "+"
            );
        }

        System.out.println();
    }


    private static String center(String text, int width) {

        int padding = Math.max(0, width - text.length());

        int left = padding / 2;
        int right = padding - left;

        return " ".repeat(left)
                + text
                + " ".repeat(right);
    }


    private static void printResults(
            String[] types,
            String[] names,
            double[][] table) {

        System.out.println(
                "APPENDIX A - RUNNING TIME COMPARISON"
        );

        System.out.println(
                "Average running time (ms), "
                        + RUNS
                        + " runs after 1 warm-up."
        );

        System.out.println(
                "SO = StackOverflowError\n"
        );

        printTableBorder();

        System.out.printf(
                Locale.US,
                "| %-44s |",
                "Algorithm"
        );

        int groupWidth = 3 * (CELL_WIDTH + 4);

        for (String type : types) {

            String heading = type + " INTEGERS";

            System.out.print(
                    center(heading, groupWidth) + "|"
            );
        }

        System.out.println();

        System.out.printf(
                Locale.US,
                "| %-44s |",
                ""
        );

        for (int t = 0; t < types.length; t++) {

            for (int size : SIZES) {

                System.out.printf(
                        Locale.US,
                        " %" + CELL_WIDTH + "s |",
                        String.format(Locale.US, "%,d", size)
                );
            }
        }

        System.out.println();

        printTableBorder();

        for (int a = 0; a < names.length; a++) {

            System.out.printf(
                    Locale.US,
                    "| %-44s |",
                    names[a]
            );

            for (double value : table[a]) {

                String result;

                if (value < 0) {
                    result = "SO";
                } else {
                    result = String.format(
                            Locale.US,
                            "%.3f",
                            value
                    );
                }

                System.out.printf(
                        Locale.US,
                        " %" + CELL_WIDTH + "s |",
                        result
                );
            }

            System.out.println();
        }

        printTableBorder();
    }

    public static void main(String[] args) {

        correctnessTests();

        String[] names = {
                "mergeSort - TwoParts",
                "mergeSort - ThreeParts",
                "heapSort",
                "quickSort - FirstElement",
                "quickSort - RandomElement",
                "quickSort - MidOfFirstMidLastElement",
                "Arrays.sort (reference)"
        };

        @SuppressWarnings("unchecked")
        Consumer<int[]>[] algorithms = new Consumer[]{
                (Consumer<int[]>) array ->
                        Sorters.mergeSort(array, "TwoParts"),

                (Consumer<int[]>) array ->
                        Sorters.mergeSort(array, "ThreeParts"),

                (Consumer<int[]>) array ->
                        Sorters.heapSort(array),

                (Consumer<int[]>) array ->
                        Sorters.quickSort(array, "FirstElement"),

                (Consumer<int[]>) array ->
                        Sorters.quickSort(array, "RandomElement"),

                (Consumer<int[]>) array ->
                        Sorters.quickSort(
                                array,
                                "MidOfFirstMidLastElement"
                        ),

                (Consumer<int[]>) Arrays::sort
        };

        String[] types = {
                "EQUAL",
                "RANDOM",
                "INCREASING",
                "DECREASING"
        };

        double[][] results =
                new double[algorithms.length]
                        [types.length * SIZES.length];

        for (int t = 0; t < types.length; t++) {

            for (int s = 0; s < SIZES.length; s++) {

                int n = SIZES[s];
                int[] input;

                switch (t) {

                    case 0:
                        input = ArrayGenerator.equal(n);
                        break;

                    case 1:
                        input = ArrayGenerator.random(n);
                        break;

                    case 2:
                        input = ArrayGenerator.increasing(n);
                        break;

                    default:
                        input = ArrayGenerator.decreasing(n);
                        break;
                }

                for (int a = 0; a < algorithms.length; a++) {

                    results[a][t * SIZES.length + s] =
                            measure(algorithms[a], input);
                }
            }
        }

        printResults(types, names, results);
    }
}
