package dk.itu.models.OsmModels;

import java.io.Serializable;

public abstract class OsmElement implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long id;

    public OsmElement(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
