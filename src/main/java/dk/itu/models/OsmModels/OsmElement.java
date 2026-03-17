package dk.itu.models.OsmModels;

public abstract class OsmElement {

    private final long id;

    public OsmElement(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
