package dk.itu.Benchmarking;

public class DrawAndRenderBenchmark {
    public static void main(String[] args) {
        String mapName = "tuna";

        //TODO:
        long start = System.nanoTime();

        long end = System.nanoTime();
        System.out.println("Drawing and Rendering " + mapName + " took " + (end - start)/1_000_000.0 + " ms.");
    }
}
