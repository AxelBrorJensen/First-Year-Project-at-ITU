package dk.itu.models.HeightCurve;

import java.io.Serializable;
import java.util.List;

public class FastPolygon implements Serializable {
    private static final long serialVersionUID = 1L;

    public final double[] xs;      // longitudes
    public final double[] ys;      // latitudes
    public final double[] slopes;  // (xj - xi) / (yj - yi)
    public final double[] minY;
    public final double[] maxY;
    public final int n;

    public FastPolygon(List<Coordinate> coords) {
        n = coords.size();
        xs = new double[n];
        ys = new double[n];
        slopes = new double[n];
        minY = new double[n];
        maxY = new double[n];

        for (int i = 0; i < n; i++) {
            xs[i] = coords.get(i).getLon();
            ys[i] = coords.get(i).getLat();
        }

        // Precompute edge values
        for (int i = 0, j = n - 1; i < n; j = i++) {
            double yi = ys[i], yj = ys[j];
            double xi = xs[i], xj = xs[j];

            minY[i] = Math.min(yi, yj);
            maxY[i] = Math.max(yi, yj);
            slopes[i] = (xj - xi) / (yj - yi);  // precompute expensive division
        }
    }
    public boolean pointInPolygon(double qx, double qy, FastPolygon poly) {
        boolean inside = false;
        double[] xs = poly.xs;
        double[] ys = poly.ys;
        double[] slopes = poly.slopes;
        double[] minY = poly.minY;
        double[] maxY = poly.maxY;
        int n = poly.n;

        for (int i = 0, j = n - 1; i < n; j = i++) {

            // Fast Y-reject
            if (qy <= minY[i] || qy > maxY[i]) continue;

            // Compute intersection with precomputed slope
            double xIntersect = xs[i] + slopes[i] * (qy - ys[i]);

            if (qx < xIntersect)
                inside = !inside;
        }

        return inside;
    }
}
