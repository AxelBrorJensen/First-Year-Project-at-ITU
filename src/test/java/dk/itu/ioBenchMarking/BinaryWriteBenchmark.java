package dk.itu.ioBenchMarking;

import dk.itu.io.BinaryMapLoader;
import dk.itu.io.BinaryMapWriter;
import dk.itu.io.LoadedMapData;
import dk.itu.io.ResourceMapLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BinaryWriteBenchmark {
    public static void main(String[] args) throws IOException {
        String mapName = "tuna";
        LoadedMapData data = new ResourceMapLoader(mapName).load();
        Path binaryPath = Path.of("Binary_Files", "benchmark-" + mapName + ".bin");

        long start = System.nanoTime();

        Files.createDirectories(binaryPath.getParent());
        new BinaryMapWriter().write(binaryPath.toString(), data);

        long end = System.nanoTime();
        System.out.println("Binary write ms: " + ((end - start) / 1_000_000.0));
    }

    public static class LoadBenchmark {
        public static void main(String[] args) throws IOException {
            String mapName = "bornholm";
            Path binaryPath = Path.of("Binary_Files", mapName + ".bin");
            String binaryFile = binaryPath.toString();

            int warmupRuns = 3;
            int benchmarkRuns = 10;

            System.out.println("Benchmarking: " + mapName);
            System.out.println();

            Files.createDirectories(binaryPath.getParent());
            if (Files.notExists(binaryPath)) {
                LoadedMapData data = new ResourceMapLoader(mapName).load();
                new BinaryMapWriter().write(binaryFile, data);
            }

            // Warmup
            for (int i = 0; i < warmupRuns; i++) {
                new ResourceMapLoader(mapName).load();
                new BinaryMapLoader(binaryFile).load();
            }

            double resourceTotalMs = 0;
            double binaryTotalMs = 0;

            for (int i = 0; i < benchmarkRuns; i++) {
                long resourceStart = System.nanoTime();
                LoadedMapData resourceData = new ResourceMapLoader(mapName).load();
                long resourceEnd = System.nanoTime();

                double resourceMs = (resourceEnd - resourceStart) / 1_000_000.0;
                resourceTotalMs += resourceMs;

                System.out.println(
                        "Resource run " + (i + 1) +
                                ": " + resourceMs + " ms" +
                                ", nodes=" + resourceData.getOsmNodeMap().size() +
                                ", ways=" + resourceData.getOsmWayMap().size()
                );

                long binaryStart = System.nanoTime();
                LoadedMapData binaryData = new BinaryMapLoader(binaryFile).load();
                long binaryEnd = System.nanoTime();

                double binaryMs = (binaryEnd - binaryStart) / 1_000_000.0;
                binaryTotalMs += binaryMs;

                System.out.println(
                        "Binary run   " + (i + 1) +
                                ": " + binaryMs + " ms" +
                                ", nodes=" + binaryData.getOsmNodeMap().size() +
                                ", ways=" + binaryData.getOsmWayMap().size()
                );

                System.out.println();
            }

            double resourceAverage = resourceTotalMs / benchmarkRuns;
            double binaryAverage = binaryTotalMs / benchmarkRuns;

            System.out.println("Average resource load: " + resourceAverage + " ms");
            System.out.println("Average binary load:   " + binaryAverage + " ms");
            System.out.println("Binary speedup:        " + (resourceAverage / binaryAverage) + "x");
        }
    }
}
