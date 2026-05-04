package dk.itu.Benchmarking;

import dk.itu.DataStructures.KDimensionTree;
import dk.itu.io.BinaryMapLoader;
import dk.itu.io.LoadedMapData;
import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmWay;
import dk.itu.parser.ParserResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class KDTreeBenchmark {
    public static void main(String[] args) {
        String binaryFile = "samso.bin";

        LoadedMapData data = new BinaryMapLoader(binaryFile).load();
        ParserResult result = data.getParserResult();

        List<OsmNode> roadNodes = collectRoadNodes(result);

        System.out.println("Road nodes: " + roadNodes.size());

        benchmarkBuild(roadNodes);
        benchmarkNearestSearch(roadNodes);
    }

    private static List<OsmNode> collectRoadNodes(ParserResult result) {
        List<OsmNode> roadNodes = new ArrayList<>();

        for (OsmWay road : result.getRoads()) {
            for (OsmNode node : road.getNodes()) {
                if (node != null && !node.submerged) {
                    roadNodes.add(node);
                }
            }
        }

        return roadNodes;
    }

    private static void benchmarkBuild(List<OsmNode> roadNodes) {
        int runs = 5;
        double totalMs = 0;

        for (int run = 0; run < runs; run++) {
            long start = System.nanoTime();

            KDimensionTree<OsmNode> tree = new KDimensionTree<>();

            for (OsmNode node : roadNodes) {
                tree.insert(node.getLon(), node.getLat(), node);
            }

            long end = System.nanoTime();

            double ms = (end - start) / 1_000_000.0;
            totalMs += ms;

            System.out.println("KD-tree build run " + (run + 1) + ": " + ms + " ms");
        }

        System.out.println("KD-tree build average: " + (totalMs / runs) + " ms");
    }

    private static void benchmarkNearestSearch(List<OsmNode> roadNodes) {
        KDimensionTree<OsmNode> tree = new KDimensionTree<>();

        for (OsmNode node : roadNodes) {
            tree.insert(node.getLon(), node.getLat(), node);
        }

        int queries = 10_000;
        Random random = new Random(1234);

        double minLat = Double.MAX_VALUE;
        double maxLat = -Double.MAX_VALUE;
        double minLon = Double.MAX_VALUE;
        double maxLon = -Double.MAX_VALUE;

        for (OsmNode node : roadNodes) {
            minLat = Math.min(minLat, node.getLat());
            maxLat = Math.max(maxLat, node.getLat());
            minLon = Math.min(minLon, node.getLon());
            maxLon = Math.max(maxLon, node.getLon());
        }

        long start = System.nanoTime();

        for (int i = 0; i < queries; i++) {
            double lat = minLat + random.nextDouble() * (maxLat - minLat);
            double lon = minLon + random.nextDouble() * (maxLon - minLon);

            tree.nearestSearch(lon, lat);
        }

        long end = System.nanoTime();

        double totalMs = (end - start) / 1_000_000.0;
        double averageNs = (end - start) / (double) queries;

        System.out.println("Nearest searches: " + queries);
        System.out.println("Nearest total ms: " + totalMs);
        System.out.println("Nearest avg ns:   " + averageNs);
    }
}
