package dk.itu.ioBenchMarking;

import dk.itu.io.BinaryMapLoader;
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

    public static class LoadBenchmark {
        public static void main(String[] args) {
            String mapName = "bornholm";
            String binaryFile = mapName + ".bin";

            int warmupRuns = 3;
            int benchmarkRuns = 10;

            System.out.println("Benchmarking: " + mapName);
            System.out.println();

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
