package dk.itu.Benchmarking;

import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.Pathfinding.*;
import dk.itu.parser.OsmParser;

import java.io.PrintWriter;
import java.util.*;

public class RouteBenchmark {

    static final int WARMUP_RUNS   = 3;
    static final int MEASURED_RUNS = 5;
    static final int SAMPLE_PAIRS  = 20;
    static final long SEED         = 42L;

    public static void main(String[] args) throws Exception {
        OsmParser parser = new OsmParser("bornholm/bornholm.osm");
        parser.parse();

        OsmGraphBuilder builder = new OsmGraphBuilder(parser.getResult());
        EdgeWeightedDigraph graph = builder.buildGraph();

        RoadNetwork rn = new RoadNetwork();
        rn.graph      = graph;
        rn.indexToNode = builder.getIndexToNode();
        rn.osmIdToIndex = builder.getOsmIdToIndex();
        rn.maxSpeedKmh  = builder.getMaxSpeedKmh();

        int V = graph.V();
        List<OsmNode> nodes = rn.indexToNode;

        // Warm up JIT before any measurements
        System.err.println("Warming up JIT...");
        for (int i = 0; i < WARMUP_RUNS; i++) {
            int s = i * (V / WARMUP_RUNS), t = (s + V / 4) % V;
            new DijkstraSP(graph, s, t);
            new AStar(graph, (ArrayList<OsmNode>) nodes, s, t, rn.maxSpeedKmh);
        }

        // Sample valid (source, target) pairs — skip pairs with no path
        System.err.println("Sampling route pairs...");
        Random rng = new Random(SEED);
        List<int[]> pairs = new ArrayList<>();
        int attempts = 0;
        while (pairs.size() < SAMPLE_PAIRS && attempts < 10_000) {
            int s = rng.nextInt(V);
            int t = rng.nextInt(V);
            attempts++;
            if (s == t) continue;
            AStar probe = new AStar(graph, (ArrayList<OsmNode>) nodes, s, t, rn.maxSpeedKmh);
            if (probe.hasPathTo(t)) {
                pairs.add(new int[]{s, t});
                System.err.printf("  Pair %d/%d found (attempt %d)%n", pairs.size(), SAMPLE_PAIRS, attempts);
            }
        }

        // Sort by straight-line distance so CSV rows go short → long
        pairs.sort(Comparator.comparingDouble(a -> haversine(nodes.get(a[0]), nodes.get(a[1]))));

        System.err.println("Running benchmarks...");
        try (PrintWriter csv = new PrintWriter("route_benchmark.csv")) {
            csv.println("straight_line_km,dijkstra_ms,dijkstra_nodes,astar_ms,astar_nodes,paths_match");

            for (int[] pair : pairs) {
                int s = pair[0], t = pair[1];
                double distKm = haversine(nodes.get(s), nodes.get(t)) / 1000.0;

                // --- Dijkstra ---
                long[] dijkTimes = new long[MEASURED_RUNS];
                int dijkNodes = 0;
                double dijkDist = 0;
                for (int i = 0; i < MEASURED_RUNS; i++) {
                    long start = System.nanoTime();
                    DijkstraSP sp = new DijkstraSP(graph, s, t);
                    dijkTimes[i] = System.nanoTime() - start;
                    dijkNodes = sp.expanded;
                    dijkDist  = sp.distTo(t);
                }

                // --- A* ---
                long[] astarTimes = new long[MEASURED_RUNS];
                int astarNodes = 0;
                double astarDist = 0;
                for (int i = 0; i < MEASURED_RUNS; i++) {
                    long start = System.nanoTime();
                    AStar astar = new AStar(graph, (ArrayList<OsmNode>) nodes, s, t, rn.maxSpeedKmh);
                    astarTimes[i] = System.nanoTime() - start;
                    astarNodes = astar.expanded;
                    astarDist  = astar.distTo(t);
                }

                double dijkMs  = median(dijkTimes)  / 1e6;
                double astarMs = median(astarTimes) / 1e6;
                boolean match  = Math.abs(dijkDist - astarDist) < 1e-9;

                csv.printf("%.3f,%.3f,%d,%.3f,%d,%b%n",
                    distKm, dijkMs, dijkNodes, astarMs, astarNodes, match);

                System.err.printf("  %.1f km | Dijkstra %6.1f ms (%5d nodes) | A* %6.1f ms (%5d nodes) | match=%b%n",
                    distKm, dijkMs, dijkNodes, astarMs, astarNodes, match);
            }
        }

        System.err.println("Done — results written to route_benchmark.csv");
    }

    private static long median(long[] times) {
        long[] copy = Arrays.copyOf(times, times.length);
        Arrays.sort(copy);
        return copy[copy.length / 2];
    }

    private static double haversine(OsmNode a, OsmNode b) {
        double R    = 6_371_000.0;
        double dLat = Math.toRadians(b.getLat() - a.getLat());
        double dLon = Math.toRadians(b.getLon() - a.getLon());
        double lat1 = Math.toRadians(a.getLat());
        double lat2 = Math.toRadians(b.getLat());
        double x = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.sin(dLon / 2) * Math.sin(dLon / 2) * Math.cos(lat1) * Math.cos(lat2);
        return R * 2 * Math.atan2(Math.sqrt(x), Math.sqrt(1 - x));
    }
}
