package dk.itu.Benchmarking;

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
        BenchmarkHcParsing();

    }

    public static void benchMarkMultiply(){
        Mark7("multiply", Benchmark::multiply);
    }
    public static void benchmarkCountNodes(){
        Mark7("count-nodes", i -> {
            return (double) parser.getResult().getNodes().size();
        });
    }
    public static void  BenchmarkHcParsing(){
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
}
