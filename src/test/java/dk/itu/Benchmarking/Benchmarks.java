package dk.itu.Benchmarking;

import dk.itu.parser.OsmParser;

import java.io.FileNotFoundException;
import java.io.PrintStream;

import static dk.itu.Benchmarking.Benchmark.Mark7;

public class Benchmarks {
    private static OsmParser parser;

    public static void main(String[] args) throws FileNotFoundException {
        PrintStream fileOut = new PrintStream("benchmark_output.txt");
        System.setOut(fileOut);
        parser = new OsmParser("/test-small.osm");
        parser.parse();

        //benchMarkMultiply(); //sanity check
        benchmarkCountNodes();

    }

    public static void benchMarkMultiply(){
        Mark7("multiply", Benchmark::multiply);
    }
    public static void benchmarkCountNodes(){
        Mark7("count-nodes", i -> {
            return (double) parser.getResult().getNodes().size();
        });
    }
}
