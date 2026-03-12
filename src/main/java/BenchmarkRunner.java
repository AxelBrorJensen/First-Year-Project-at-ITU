public class BenchmarkRunner {
    public static void main(String[] args) {
        long start = System.nanoTime();
        for (int i = 0; i < 1_000_000; i++) {}
        long end = System.nanoTime();
        System.out.println("Elapsed = " + (end - start));
    }
}