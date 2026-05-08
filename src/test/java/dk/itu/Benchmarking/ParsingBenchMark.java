package dk.itu.Benchmarking;

import dk.itu.parser.HcParser;
import dk.itu.parser.OsmParser;
import dk.itu.parser.ParserResult;

public class ParsingBenchMark {
    public static void main(String[] args) {
        String mapName = "samso";

        OsmParser osmParser = benchmarkOSM(mapName);
        benchmarkHC(mapName, osmParser.getResult());
    }

    public static OsmParser benchmarkOSM(String mapName) {
        long start = System.nanoTime();

        OsmParser osmParser = new OsmParser(mapName + "/" + mapName + ".osm");
        osmParser.parse();

        long end = System.nanoTime();

        System.out.println("OSM parse ms: " + ((end - start) / 1_000_000.0));

        return osmParser;
    }

    public static void benchmarkHC(String mapName, ParserResult result) {
        long start = System.nanoTime();

        HcParser hcParser = new HcParser(mapName + "/" + mapName + ".hc", result.getOsmNodeMap());
        hcParser.parse();

        long end = System.nanoTime();

        System.out.println("HC parse ms: " + ((end - start) / 1_000_000.0));
    }
}
