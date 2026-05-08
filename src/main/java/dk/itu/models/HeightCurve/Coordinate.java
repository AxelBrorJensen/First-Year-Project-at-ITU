package dk.itu.models.HeightCurve;

import java.io.Serializable;

public class Coordinate implements Serializable {
    private static final long serialVersionUID = 1L;

    private final double lat;
    private final double lon;

    public Coordinate(double lat, double lon) {
        this.lat = lat;
        this.lon = lon;
    }

    public double getLat() {
        return lat;
    }

    public double getLon() {
        return lon;
    }
}
