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

    public void draw(Graphics2D g, Color color, Integer strokeWidth) {

        if(nodes == null || nodes.size() < 2) return;

        Path2D path = new Path2D.Double();

        OsmNode first = nodes.get(0);
        if(first == null) return;

        path.moveTo(first.getLon(), first.getLat());

        for(int i = 1; i < nodes.size(); i++){
            OsmNode n = nodes.get(i);
            path.lineTo(n.getLon(), n.getLat());
        }
        OsmNode last = nodes.get(nodes.size() - 1);
        boolean isPolygon = nodes.size() >= 3 && first.getId() == last.getId();

        g.setColor(color);

        if(isPolygon) {
            path.closePath();
            g.fill(path);
        } else {
            if (strokeWidth != null) {
                g.setStroke(new BasicStroke(strokeWidth));
            }
            g.draw(path);
        }
        g.setStroke(new BasicStroke(1));
    }
}