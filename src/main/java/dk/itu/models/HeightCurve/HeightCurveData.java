package dk.itu.models.HeightCurve;

import java.io.Serializable;
import java.util.List;

/**
 * Parsed height curve data.
 */
public class HeightCurveData implements Serializable {
    private static final long serialVersionUID = 1;

    public final double minLat;
    public final double minLon;
    public final double maxLat;
    public final double maxLon;

    public final HeightCurve sea;

    public final List<HeightCurve> curves;

    public HeightCurve boundingBoxCurve;

    public HeightCurveData(double minLat, double minLon, double maxLat, double maxLon, HeightCurve sea, List<HeightCurve> curves) {
        this.minLat = minLat;
        this.minLon = minLon;
        this.maxLat = maxLat;
        this.maxLon = maxLon;
        this.sea = sea;
        this.curves = List.copyOf(curves);
    }

    public HeightCurve getSea() {
        return this.sea;
    }

    public double getMinLat() {
        return minLat;
    }

    public double getMaxLat() {
        return maxLat;
    }

    public double getMinLon() {
        return minLon;
    }

    public double getMaxLon() {
        return maxLon;
    }

    public List<HeightCurve> getCurves() {
        return curves;
    }
}
