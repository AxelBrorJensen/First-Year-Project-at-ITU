package dk.itu.Benchmarking;

import dk.itu.DataStructures.GridIndex;
import dk.itu.models.HeightCurve.Coordinate;
import dk.itu.models.HeightCurve.HeightCurve;
import dk.itu.models.HeightCurve.HeightCurveData;
import dk.itu.parser.HcParser;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/*
 Benchmarks the parent-finding phase of HcParser using FastPolygon vs naive
 ray-casting.
 */
public class HCParserPolygonBenchmark {

    private static final int WARMUP_RUNS = 3;
    private static final int BENCHMARK_RUNS = 10;

    public static void main(String[] args) throws Exception {
        PrintStream out = new PrintStream("hcparser_polygon_benchmark.txt");
        System.setOut(out);

        String[] maps = {"bornholm/bornholm.hc", "samso/samso.hc"};

        System.out.printf("%-45s %10s %10s %10s%n", "benchmark", "mean_ms", "stddev_ms", "runs");
        System.out.println("-".repeat(80));

        for (String map : maps) {
            HcParser parser = new HcParser(map, null);
            HeightCurveData data = parser.parse();

            if (data == null) {
                System.out.println("Could not parse: " + map);
                continue;
            }

            List<HeightCurve> curves = data.getCurves();
            double minLat = data.minLat, maxLat = data.maxLat;
            double minLon = data.minLon, maxLon = data.maxLon;

            String label = map.replaceAll(".*/", "").replace(".hc", "");
            System.out.println("# " + label + "  (" + curves.size() + " curves)");

            // Warmup both variants
            for (int i = 0; i < WARMUP_RUNS; i++) {
                GridIndex<HeightCurve> grid = buildGrid(curves, minLat, maxLat, minLon, maxLon);
                HeightCurve sea = freshSea();
                runFast(curves, grid, sea);

                grid = buildGrid(curves, minLat, maxLat, minLon, maxLon);
                sea = freshSea();
                runNaive(curves, grid, sea);
            }

            // Benchmark FastPolygon
            double[] fastTimes = new double[BENCHMARK_RUNS];
            for (int i = 0; i < BENCHMARK_RUNS; i++) {
                GridIndex<HeightCurve> grid = buildGrid(curves, minLat, maxLat, minLon, maxLon);
                HeightCurve sea = freshSea();
                resetChildren(curves);

                long t0 = System.nanoTime();
                runFast(curves, grid, sea);
                fastTimes[i] = (System.nanoTime() - t0) / 1_000_000.0;
            }

            // Benchmark naive ray-casting
            double[] naiveTimes = new double[BENCHMARK_RUNS];
            for (int i = 0; i < BENCHMARK_RUNS; i++) {
                GridIndex<HeightCurve> grid = buildGrid(curves, minLat, maxLat, minLon, maxLon);
                HeightCurve sea = freshSea();
                resetChildren(curves);

                long t0 = System.nanoTime();
                runNaive(curves, grid, sea);
                naiveTimes[i] = (System.nanoTime() - t0) / 1_000_000.0;
            }

            printResult(label + " fast",  fastTimes);
            printResult(label + " naive", naiveTimes);

            double speedup = mean(naiveTimes) / mean(fastTimes);
            System.out.printf("  -> FastPolygon speedup: %.2fx%n%n", speedup);
        }

        out.close();
    }

    private static void runFast(List<HeightCurve> curves, GridIndex<HeightCurve> grid, HeightCurve sea) {
        for (HeightCurve curve : curves) {
            if (curve.getCoords().isEmpty()) continue;
            Coordinate point = curve.getCoords().getFirst();
            double qx = point.getLon(), qy = point.getLat();

            HeightCurve best = null;
            double smallestArea = Double.MAX_VALUE;
            for (HeightCurve hc : grid.query(point)) {
                if (hc == curve) continue;
                if (hc.fastPoly != null && hc.getBBox().contains(point) && hc.fastPoly.pointInPolygon(qx, qy, hc.fastPoly)) {
                    double area = shoelaceArea(hc.getCoords());
                    if (area < smallestArea) { smallestArea = area; best = hc; }
                }
            }
            Objects.requireNonNullElse(best, sea).getChildren().add(curve);
        }
    }

    private static void runNaive(List<HeightCurve> curves, GridIndex<HeightCurve> grid, HeightCurve sea) {
        for (HeightCurve curve : curves) {
            if (curve.getCoords().isEmpty()) continue;
            Coordinate point = curve.getCoords().getFirst();
            double qx = point.getLon(), qy = point.getLat();

            HeightCurve best = null;
            double smallestArea = Double.MAX_VALUE;
            for (HeightCurve hc : grid.query(point)) {
                if (hc == curve) continue;
                if (hc.getBBox().contains(point) && naivePointInPolygon(qx, qy, hc.getCoords())) {
                    double area = shoelaceArea(hc.getCoords());
                    if (area < smallestArea) { smallestArea = area; best = hc; }
                }
            }
            Objects.requireNonNullElse(best, sea).getChildren().add(curve);
        }
    }

    private static boolean naivePointInPolygon(double qx, double qy, List<Coordinate> coords) {
        boolean inside = false;
        int n = coords.size();
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            double xi = coords.get(i).getLon(), yi = coords.get(i).getLat();
            double xj = coords.get(j).getLon(), yj = coords.get(j).getLat();
            if (((yi > qy && yj <= qy) || (yj > qy && yi <= qy)) && (qx < (xj - xi) * (qy - yi) / (yj - yi) + xi))
                inside = !inside;
        }
        return inside;
    }

    private static double shoelaceArea(List<Coordinate> coords) {
        double area = 0;
        int n = coords.size();
        for (int i = 0; i < n; i++) {
            Coordinate a = coords.get(i), b = coords.get((i + 1) % n);
            area += a.getLon() * b.getLat() - b.getLon() * a.getLat();
        }
        return Math.abs(area) / 2.0;
    }

    private static GridIndex<HeightCurve> buildGrid(List<HeightCurve> curves,
                                                     double minLat, double maxLat,
                                                     double minLon, double maxLon) {
        GridIndex<HeightCurve> grid = new GridIndex<>(512, minLat, maxLat, minLon, maxLon);
        for (HeightCurve c : curves) grid.insert(c);
        return grid;
    }

    private static HeightCurve freshSea() {
        ArrayList<Coordinate> seaCoords = new ArrayList<>();
        seaCoords.add(new Coordinate(-90,  180));
        seaCoords.add(new Coordinate(-90, -180));
        seaCoords.add(new Coordinate( 90,  180));
        seaCoords.add(new Coordinate( 90, -180));
        seaCoords.add(new Coordinate(-90, -180));
        return new HeightCurve(0, 0, seaCoords);
    }

    private static void resetChildren(List<HeightCurve> curves) {
        for (HeightCurve c : curves) c.getChildren().clear();
    }

    private static void printResult(String label, double[] times) {
        double m = mean(times), sd = stddev(times, m);
        System.out.printf("%-45s %10.2f %10.2f %10d%n", label, m, sd, BENCHMARK_RUNS);
    }

    private static double mean(double[] xs) {
        double sum = 0; for (double x : xs) sum += x; return sum / xs.length;
    }

    private static double stddev(double[] xs, double m) {
        double sum = 0; for (double x : xs) sum += (x - m) * (x - m);
        return Math.sqrt(sum / (xs.length - 1));
    }
}
