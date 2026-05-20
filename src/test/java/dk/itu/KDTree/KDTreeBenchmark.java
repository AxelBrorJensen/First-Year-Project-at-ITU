package dk.itu.KDTree;

import dk.itu.Benchmarking.Benchmark;
import dk.itu.DataStructures.BalancedKDTree;
import dk.itu.DataStructures.KDNode;
import dk.itu.DataStructures.KDTree;
import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmWay;
import dk.itu.parser.OsmParser;
import dk.itu.parser.ParserResult;

import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class KDTreeBenchmark {
    public static void main(String[] args) throws Exception {
        OsmParser osmParser = new OsmParser("bornholm/bornholm.osm");
        osmParser.parse();
        ParserResult result = osmParser.getResult();

        List<KDNode<OsmNode>> nodes = new ArrayList<>();
        for(OsmWay road : result.getRoads()){
            for(OsmNode node : road.getNodes()){
                nodes.add(new KDNode<>(node.getLon(), node.getLat(),node,true));
            }
        }

        //benchmarkBuild(nodes);
        //benchmarkBuildGrowth(nodes);
        //visualizeExplosion();
        //benchmarkSearchGrowth(nodes);
        shuffledKD(nodes);
    }
    public static void benchmarkBuild(List<KDNode<OsmNode>> nodes) throws FileNotFoundException {


        try (PrintWriter csv = new PrintWriter("KD_build_benchmark.csv")) {
            csv.println("type,time_ns");

            // Unbalanced Linked list implementation can be O(N^2) in worst case
            Benchmark.Mark7("Unbalanced KDTree", i -> {

                long start = System.nanoTime();

                KDTree<OsmNode> kdTree = new KDTree<>();
                for(KDNode<OsmNode> n : nodes){
                    kdTree.insert(n.getX(), n.getY(), n.getValue());
                }

                long time = System.nanoTime() - start;
                csv.printf("unbalanced,%d\n", time);
                return 0;
            });
            // Balanced should add in O(N log N)
            Benchmark.Mark7("Balanced KDTree", i ->  {

                long start = System.nanoTime();

                BalancedKDTree<OsmNode> balancedKDTree = new BalancedKDTree<>();
                balancedKDTree.setRoot(balancedKDTree.buildBalanced(nodes,0));

                long time = System.nanoTime() - start;
                csv.printf("balanced,%d\n", time);
                return 0;
            });

            System.err.println("Done — results written to KD_build_benchmark.csv");

        }
    }
    public static void benchmarkBuildGrowth(List<KDNode<OsmNode>> nodes) throws FileNotFoundException {

        int[] sizes = {1000, 5000, 10000, 20000, 50000};

        try (PrintWriter csv = new PrintWriter("kdtree_growth.csv")) {

            csv.println("size;type;time_ns");

            for (int size : sizes) {

                List<KDNode<OsmNode>> subset = nodes.subList(0, size);

                //Unbalanced
                Benchmark.Mark7("Unbalanced size " + size, i -> {
                    KDTree<OsmNode> kd = new KDTree<>();
                    for (KDNode<OsmNode> n : subset) {
                        kd.insert(n.getX(), n.getY(), n.getValue());
                    }
                    return 0;
                });

                long start = System.nanoTime();
                KDTree<OsmNode> kd = new KDTree<>();
                for (KDNode<OsmNode> n : subset) {
                    kd.insert(n.getX(), n.getY(), n.getValue());
                }
                long t1 = System.nanoTime() - start;

                csv.printf("%d;unbalanced;%d\n", size, t1);


                //Balanced
                Benchmark.Mark7("Balanced size " + size, i -> {
                    BalancedKDTree<OsmNode> bal = new BalancedKDTree<>();
                    bal.setRoot(bal.buildBalanced(new ArrayList<>(subset), 0));
                    return 0;
                });

                start = System.nanoTime();
                BalancedKDTree<OsmNode> bal = new BalancedKDTree<>();
                bal.setRoot(bal.buildBalanced(new ArrayList<>(subset), 0));
                long t2 = System.nanoTime() - start;

                csv.printf("%d;balanced;%d\n", size, t2);
            }
        }
    }
    public static void visualizeExplosion() throws FileNotFoundException {
        int[] sizes = {1000, 5000, 10000};
        List<KDNode<Integer>> nodes = new ArrayList<>();

        for (int i = 0; i < 20000; i++) {
            nodes.add(new KDNode<>(i, i, i, true));
        }

        try (PrintWriter csv = new PrintWriter("kdtree_explosion.csv")) {

            csv.println("size;type;time_ns");

            for (int size : sizes) {

                List<KDNode<Integer>> subset = nodes.subList(0, size);

                //Unbalanced
                long start = System.nanoTime();
                KDTree<Integer> kd = new KDTree<>();
                for (KDNode<Integer> n : subset) {
                    kd.insert(n.getX(), n.getY(), n.getValue());
                }
                long t1 = System.nanoTime() - start;

                csv.printf("%d;unbalanced;%d\n", size, t1);


                //Balanced
                start = System.nanoTime();
                BalancedKDTree<Integer> bal = new BalancedKDTree<>();
                bal.setRoot(bal.buildBalanced(new ArrayList<>(subset), 0));
                long t2 = System.nanoTime() - start;

                csv.printf("%d;balanced;%d\n", size, t2);
            }
        }
    }
    public static void benchmarkSearchGrowth(List<KDNode<OsmNode>> nodes) throws FileNotFoundException {
        int[] sizes = {1000, 5000, 10000, 20000, 50000};

        try (PrintWriter csv = new PrintWriter("kdtree_search_growth.csv")) {
            csv.println("size;type;time_ns");

            for (int size : sizes) {
                List<KDNode<OsmNode>> subset = nodes.subList(0, size);

                KDTree<OsmNode> unbalancedKD = new KDTree<>();
                BalancedKDTree<OsmNode> balancedKD = new BalancedKDTree<>();

                //Build tree
                for (KDNode<OsmNode> n : subset) {
                    unbalancedKD.insert(n.getX(), n.getY(), n.getValue());
                }

                balancedKD.setRoot(
                        balancedKD.buildBalanced(new ArrayList<>(subset), 0)
                );

                double dx = 0.00001;
                double dy = 0.00001;

                //Benchmark unbalanced
                long start = System.nanoTime();
                for (int i = 0; i < subset.size(); i++) {
                    KDNode<OsmNode> q = subset.get(i % subset.size());
                    unbalancedKD.nearestSearch(q.getX() + dx, q.getY() + dy);
                }
                long tUnbalanced = System.nanoTime() - start;
                csv.printf("%d;unbalanced;%d%n", size, tUnbalanced);

                //Benchmark balanced
                start = System.nanoTime();
                for (int i = 0; i < subset.size(); i++) {
                    KDNode<OsmNode> q = subset.get(i % subset.size());
                    balancedKD.nearestSearch(q.getX() + dx, q.getY() + dy);
                }
                long tBalanced = System.nanoTime() - start;
                csv.printf("%d;balanced;%d%n", size, tBalanced);

                System.err.println("Done size " + size);
            }
        }
    }
    public static void shuffledKD(List<KDNode<OsmNode>> nodes) throws FileNotFoundException {
        try (PrintWriter csv = new PrintWriter("KD_build_shuffled.csv")) {
            csv.println("type,time_ns");

                long start = System.nanoTime();

                KDTree<OsmNode> kdTree = new KDTree<>();
                for(KDNode<OsmNode> n : nodes){
                    kdTree.insert(n.getX(), n.getY(), n.getValue());
                }

                long time = System.nanoTime() - start;
                csv.printf("unShuffled,%d\n", time);

                Collections.shuffle(nodes);

                long start2 = System.nanoTime();
                KDTree<OsmNode> kdTreeShuffled = new KDTree<>();
                for(KDNode<OsmNode> n : nodes){
                    kdTreeShuffled.insert(n.getX(), n.getY(), n.getValue());
                }

                long time2 = System.nanoTime() - start2;
                csv.printf("Shuffled,%d\n", time2);

            System.err.println("Done — results written to KD_build_benchmark.csv");

        }
    }

}
