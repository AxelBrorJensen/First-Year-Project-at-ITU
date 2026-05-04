package dk.itu.Benchmarking;

import dk.itu.io.BinaryMapWriter;
import dk.itu.io.LoadedMapData;
import dk.itu.io.ResourceMapLoader;

import java.io.IOException;

public class BinaryWriteBenchmark {
    public static void main(String[] args) throws IOException {
        String mapName = "tuna";
        LoadedMapData data = new ResourceMapLoader(mapName).load();

        long start = System.nanoTime();

        new BinaryMapWriter().write("benchmark-"+ mapName+".bin", data);

        long end = System.nanoTime();
        System.out.println("Binary write ms: " + ((end - start) / 1_000_000.0));
    }
}
