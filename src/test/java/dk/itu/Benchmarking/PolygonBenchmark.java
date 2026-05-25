package dk.itu.Benchmarking;

import dk.itu.models.HeightCurve.Coordinate;
import dk.itu.models.HeightCurve.FastPolygon;
import dk.itu.models.HeightCurve.HeightCurve;
import dk.itu.models.HeightCurve.HeightCurveData;
import dk.itu.parser.HcParser;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static dk.itu.Benchmarking.Benchmark.Mark7;

public class PolygonBenchmark {

    // Simple 4-vertex square in the Bornholm region
    private static final List<Coordinate> SQUARE = new ArrayList<>(Arrays.asList(
        new Coordinate(55.0, 14.0),
        new Coordinate(55.0, 15.0),
        new Coordinate(56.0, 15.0),
        new Coordinate(56.0, 14.0)
    ));

    private static final double SQUARE_IN_X  = 14.5, SQUARE_IN_Y  = 55.5; // inside
    private static final double SQUARE_OUT_X = 14.5, SQUARE_OUT_Y = 57.0; // outside

    public static void main(String[] args) throws Exception {
        PrintStream fileOut = new PrintStream("polygon_benchmark.txt");
        System.setOut(fileOut);

        // Simple square setup
        FastPolygon squareFast = new FastPolygon(SQUARE);
        double[] squareXs = SQUARE.stream().mapToDouble(Coordinate::getLon).toArray();
        double[] squareYs = SQUARE.stream().mapToDouble(Coordinate::getLat).toArray();

        // large real polygon - biggest curve in bornholm.hc
        HcParser parser = new HcParser("bornholm/bornholm.hc", null);
        HeightCurveData data = parser.parse();
        HeightCurve largest = data.getCurves().stream()
            .max(Comparator.comparingInt(c -> c.getCoords().size()))
            .orElseThrow();

        List<Coordinate> largeCoords = largest.getCoords();
        FastPolygon largeFast = largest.fastPoly;
        double[] largeXs = largeCoords.stream().mapToDouble(Coordinate::getLon).toArray();
        double[] largeYs = largeCoords.stream().mapToDouble(Coordinate::getLat).toArray();

        double largeInX  = (largest.getBBox().minLon + largest.getBBox().maxLon) / 2;
        double largeInY  = (largest.getBBox().minLat + largest.getBBox().maxLat) / 2;
        double largeOutX = 10.0, largeOutY = 50.0; // clearly outside Bornholm

        System.out.println("Largest curve: " + largeCoords.size() + " vertices");
        System.out.printf("%s;%s;%s;%s%n", "Benchmark", "ns/op", "stddev", "count");

        Mark7("naive square inside",  i -> naivePointInPolygon(SQUARE_IN_X,  SQUARE_IN_Y,  squareXs, squareYs) ? 1.0 : 0.0);
        Mark7("fast  square inside",  i -> squareFast.pointInPolygon(SQUARE_IN_X,  SQUARE_IN_Y,  squareFast) ? 1.0 : 0.0);
        Mark7("naive square outside", i -> naivePointInPolygon(SQUARE_OUT_X, SQUARE_OUT_Y, squareXs, squareYs) ? 1.0 : 0.0);
        Mark7("fast  square outside", i -> squareFast.pointInPolygon(SQUARE_OUT_X, SQUARE_OUT_Y, squareFast) ? 1.0 : 0.0);

        Mark7("naive large inside",   i -> naivePointInPolygon(largeInX,  largeInY,  largeXs, largeYs) ? 1.0 : 0.0);
        Mark7("fast  large inside",   i -> largeFast.pointInPolygon(largeInX,  largeInY,  largeFast) ? 1.0 : 0.0);
        Mark7("naive large outside",  i -> naivePointInPolygon(largeOutX, largeOutY, largeXs, largeYs) ? 1.0 : 0.0);
        Mark7("fast  large outside",  i -> largeFast.pointInPolygon(largeOutX, largeOutY, largeFast) ? 1.0 : 0.0);

        fileOut.close();

        PrintStream scalingOut = new PrintStream("polygon_scaling_benchmark.txt");
        System.setOut(scalingOut);
        benchmarkScaling();
        scalingOut.close();
    }

    private static void benchmarkScaling() {
        int[] sizes = {4, 8, 16, 32, 64, 128, 256, 512, 1024, 2048};

        // Center and a point clearly outside all generated polygons
        double inX = 0.0, inY = 0.0;
        double outX = 10.0, outY = 10.0;

        System.out.println();
        System.out.printf("%s;%s;%s;%s;%s%n", "vertices", "algo", "point", "ns/op", "stddev");

        for (int n : sizes) {
            List<Coordinate> coords = regularPolygon(n, 0.0, 0.0, 1.0);
            FastPolygon fast = new FastPolygon(coords);
            double[] xs = coords.stream().mapToDouble(Coordinate::getLon).toArray();
            double[] ys = coords.stream().mapToDouble(Coordinate::getLat).toArray();

            mark7Last(n + ";naive;inside",   i -> naivePointInPolygon(inX,  inY,  xs, ys) ? 1.0 : 0.0);
            mark7Last(n + ";fast;inside",    i -> fast.pointInPolygon(inX,  inY,  fast)    ? 1.0 : 0.0);
            mark7Last(n + ";naive;outside",  i -> naivePointInPolygon(outX, outY, xs, ys) ? 1.0 : 0.0);
            mark7Last(n + ";fast;outside",   i -> fast.pointInPolygon(outX, outY, fast)    ? 1.0 : 0.0);
        }
    }

    // Runs Mark7 but only prints the final row
    private static void mark7Last(String msg, Benchmark.IntToDoubleFunction f) {
        PrintStream real = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buf));
        Mark7(msg, f);
        System.setOut(real);
        String[] lines = buf.toString().trim().split("\n");
        System.out.println(lines[lines.length - 1]);
    }

    // Generates a regular polygon with n vertices centered at centerLon, centerLat
    private static List<Coordinate> regularPolygon(int n, double centerLat, double centerLon, double radius) {
        List<Coordinate> coords = new ArrayList<>();
        for (int k = 0; k < n; k++) {
            double angle = 2 * Math.PI * k / n;
            coords.add(new Coordinate(centerLat + radius * Math.sin(angle),
                                      centerLon + radius * Math.cos(angle)));
        }
        return coords;
    }

    private static boolean naivePointInPolygon(double qx, double qy, double[] xs, double[] ys) {
        boolean inside = false;
        int n = xs.length;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            double xi = xs[i], yi = ys[i];
            double xj = xs[j], yj = ys[j];
            if (((yi > qy && yj <= qy) || (yj > qy && yi <= qy)) && (qx < (xj - xi) * (qy - yi) / (yj - yi) + xi))
                inside = !inside;
        }
        return inside;
    }
}
