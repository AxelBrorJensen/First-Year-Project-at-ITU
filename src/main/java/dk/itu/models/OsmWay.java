package dk.itu.models;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.HashMap;
import java.util.List;

public class OsmWay extends OsmElement {

    private final List<OsmNode> nodes;
    private final HashMap<String, String> tags;
    private double area = 0.0;

    public OsmWay(long id, List<OsmNode> nodes, HashMap<String, String> tags) {
        super(id);
        this.nodes = nodes;
        this.tags = tags;

        if (nodes != null && nodes.size() >= 3) {

            OsmNode first = nodes.get(0);
            OsmNode last = nodes.get(nodes.size() - 1);

            if (first.getId() == last.getId()) {

                double minLon = Double.POSITIVE_INFINITY;
                double maxLon = Double.NEGATIVE_INFINITY;
                double minLat = Double.POSITIVE_INFINITY;
                double maxLat = Double.NEGATIVE_INFINITY;

                for (OsmNode n : nodes) {
                    double lon = n.getLon();
                    double lat = n.getLat();

                    if (lon < minLon) minLon = lon;
                    if (lon > maxLon) maxLon = lon;
                    if (lat < minLat) minLat = lat;
                    if (lat > maxLat) maxLat = lat;
                }

                area = (maxLon - minLon) * (maxLat - minLat);
            }
        }
    }

    public double getArea(){
        return area;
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