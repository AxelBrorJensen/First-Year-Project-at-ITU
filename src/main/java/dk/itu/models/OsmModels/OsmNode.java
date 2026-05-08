package dk.itu.models.OsmModels;

public class OsmNode extends OsmElement {
    private static final long serialVersionUID = 1L;

    private final double lat, lon;

    public boolean submerged;

    public OsmNode(long id, double lat, double lon) {
        super(id);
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
