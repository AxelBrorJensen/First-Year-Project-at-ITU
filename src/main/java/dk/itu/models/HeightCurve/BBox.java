package dk.itu.models.HeightCurve;

import java.io.Serializable;
import java.util.List;

public class BBox implements Serializable {
    private static final long serialVersionUID = 1L;

    public final double minLat;
    public final double maxLat;
    public final double minLon;
    public final double maxLon;

    public BBox(double minLat, double maxLat, double minLon, double maxLon){
        this.minLat = minLat; this.maxLat = maxLat; this.minLon = minLon; this.maxLon = maxLon;
    }

    public static BBox compute(List<Coordinate> coords){
        double minLat = Double.POSITIVE_INFINITY;
        double maxLat = Double.NEGATIVE_INFINITY;
        double minLon = Double.POSITIVE_INFINITY;
        double maxLon = Double.NEGATIVE_INFINITY;

        for (Coordinate c : coords) {
            if (c.getLat() < minLat) minLat = c.getLat();
            if (c.getLat() > maxLat) maxLat = c.getLat();
            if (c.getLon() < minLon) minLon = c.getLon();
            if (c.getLon() > maxLon) maxLon = c.getLon();
        }

        return new BBox(minLat, maxLat, minLon, maxLon);

    }

    public boolean contains(Coordinate p){
        return p.getLat() >= minLat && p.getLat() <= maxLat && p.getLon() >= minLon && p.getLon() <= maxLon;
    }

    public boolean intersects(BBox other) {
        return other != null
                && this.maxLat >= other.minLat
                && this.minLat <= other.maxLat
                && this.maxLon >= other.minLon
                && this.minLon <= other.maxLon;
    }

}
