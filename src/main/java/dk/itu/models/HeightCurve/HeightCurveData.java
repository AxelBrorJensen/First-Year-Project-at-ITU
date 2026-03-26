package dk.itu.models.HeightCurve;

import dk.itu.models.OsmModels.OsmNode;

import java.util.ArrayList;
import java.util.List;

/**
 * Parsed height curve data.
 */
public class HeightCurveData {

    public final double minLat;
    public final double minLon;
    public final double maxLat;
    public final double maxLon;

    public final HeightCurve sea;

    public final List<HeightCurve> curves;

    public HeightCurve boundingBoxCurve;

    public HeightCurveData(double minLat, double minLon, double maxLat, double maxLon, HeightCurve sea, List<HeightCurve> curves,HeightCurve boundingBoxCurve) {
        this.minLat = minLat;
        this.minLon = minLon;
        this.maxLat = maxLat;
        this.maxLon = maxLon;
        this.sea = sea;
        this.curves = List.copyOf(curves);
        this.boundingBoxCurve = boundingBoxCurve;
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
