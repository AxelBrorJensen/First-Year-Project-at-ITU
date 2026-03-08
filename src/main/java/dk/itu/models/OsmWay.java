package dk.itu.models;

import java.util.HashMap;
import java.util.List;

public class OsmWay extends OsmElement {

    private final List<dk.itu.models.OsmNode> nodes;
    private final HashMap<String, String> tags;

    public OsmWay(long id, List<dk.itu.models.OsmNode> nodes, HashMap<String, String> tags) {
        super(id);
        this.nodes = nodes;
        this.tags = tags;
    }

    public List<dk.itu.models.OsmNode> getNodes() {
        return nodes;
    }

    public HashMap<String, String> getTags() {
        return tags;
    }
}
