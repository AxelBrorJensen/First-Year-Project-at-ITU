package dk.itu.models;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.HashMap;
import java.util.List;

public class OsmWay extends OsmElement {

    private final List<OsmNode> nodes;
    private final HashMap<String, String> tags;

    public OsmWay(long id, List<OsmNode> nodes, HashMap<String, String> tags) {
        super(id);
        this.nodes = nodes;
        this.tags = tags;
    }

    public List<OsmNode> getNodes() {
        return nodes;
    }

    public HashMap<String, String> getTags() {
        return tags;
    }

    public void draw(Graphics2D g) {

        if(nodes == null || nodes.size() < 2) return;

        Path2D path = new Path2D.Double();

        OsmNode first = nodes.get(0);
        if(first == null) return;

        path.moveTo(first.getLon(), -first.getLat());

        for(int i = 1; i < nodes.size(); i++){
            OsmNode node = nodes.get(i);
            path.lineTo(node.getLon(), -node.getLat());
        }
        g.setStroke(new BasicStroke(1));
        g.draw(path);
    }
}