package dk.itu.Benchmarking;

import dk.itu.models.Pathfinding.*;
import dk.itu.parser.HcParser;
import dk.itu.parser.OsmParser;

import java.io.FileNotFoundException;
import java.io.PrintStream;

import static dk.itu.Benchmarking.Benchmark.Mark7;

public class Benchmarks {
    private static OsmParser parser;
    private static HcParser hcParser;

    public static void main(String[] args) throws FileNotFoundException {
        PrintStream fileOut = new PrintStream("benchmark_output.txt");
        System.setOut(fileOut);
        //parser = new OsmParser("/test-small.osm");
        //parser.parse();

        //benchMarkMultiply(); //sanity check
        //benchmarkCountNodes();
        try {
            benchmarkPathfinding();
        } catch (Exception e) {
            e.printStackTrace(System.err);
        } finally {
            fileOut.close();
        }

    }

    public static void benchMarkMultiply(){
        Mark7("multiply", Benchmark::multiply);
    }
    public static void benchmarkCountNodes(){
        Mark7("count-nodes", i -> {
            return (double) parser.getResult().getNodes().size();
        });
    }
    public static void  benchmarkHcParsing(){
        final String path = "tuna/tuna.hc";

        Mark7("HcParser.parse(file)", i -> {
            try {
                HcParser p =  new HcParser(path,null);
                var result = p.parse();
                int size = 0;
                if(result != null){
                    size=1;
                }
                return (double) size;
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    public static void benchmarkPathfinding() {
        OsmParser parser = new OsmParser("bornholm/bornholm.osm");
        parser.parse();

        OsmGraphBuilder builder = new OsmGraphBuilder(parser.getResult());
        EdgeWeightedDigraph graph = builder.buildGraph();

        RoadNetwork rn = new RoadNetwork();
        rn.graph = graph;
        rn.indexToNode = builder.getIndexToNode();
        rn.osmIdToIndex = builder.getOsmIdToIndex();
        rn.maxSpeedKmh = builder.getMaxSpeedKmh();

        int s = rn.osmIdToIndex.get(330518931L);
        int t = rn.osmIdToIndex.get(4815716298L);

        double maxSpeed = builder.getMaxSpeedKmh();
        System.err.println("Max speed in graph: " + maxSpeed + " km/h");

        DijkstraSP diagDijk = new DijkstraSP(rn.graph, s, t);
        System.err.println("Dijkstra dist=" + diagDijk.distTo(t) + "  nodes expanded=" + diagDijk.expanded);
        AStar diagAstar = new AStar(rn.graph, rn.indexToNode, s, t, maxSpeed);
        System.err.println("A*       dist=" + diagAstar.distTo(t) + "  nodes expanded=" + diagAstar.expanded);

        Mark7("Dijkstra", i -> {
            DijkstraSP sp = new DijkstraSP(rn.graph, s, t);
            return sp.distTo(t);
        });

        Mark7("A*", i -> {
            AStar astar = new AStar(rn.graph, rn.indexToNode, s, t, maxSpeed);
            return astar.distTo(t);
        });
    }
}
