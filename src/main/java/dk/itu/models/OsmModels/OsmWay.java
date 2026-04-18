package dk.itu.models.OsmModels;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.util.HashMap;
import java.util.List;

import static dk.itu.App.LON_SCALE;

public class OsmWay extends OsmElement {


    private final List<OsmNode> nodes;
    private final HashMap<String, String> tags;
    public double maxLon, minLon,maxLat,minLat;

    public OsmWay(long id, List<OsmNode> nodes, HashMap<String, String> tags) {
        super(id);
        this.nodes = nodes;
        this.tags = tags;
    }

    public void setMinMax(double minLat, double minLon, double maxLat, double maxLon) {
        this.minLat = minLat;
        this.minLon = minLon;
        this.maxLat = maxLat;
        this.maxLon = maxLon;
    }

    public List<OsmNode> getNodes() {
        return nodes;
    }

    public HashMap<String, String> getTags() {
        return tags;
    }

    public void draw(Graphics2D g, Color color, Integer strokeWidth) {
        draw(g, color, strokeWidth, false);
    }

    public void draw(Graphics2D g, Color color, Integer strokeWidth, boolean dashed) {

        if (nodes == null || nodes.size() < 2) return;

        Path2D path = new Path2D.Double();

        OsmNode first = nodes.get(0);

        if (first == null) return;

        path.moveTo(first.getLon() * LON_SCALE, first.getLat());

        for (int i = 1; i < nodes.size(); i++) {
            OsmNode n = nodes.get(i);
            if (n == null) continue;
            path.lineTo(n.getLon() * LON_SCALE, n.getLat());
        }

        OsmNode last = nodes.get(nodes.size() - 1);
        boolean isPolygon = nodes.size() >= 3 && last != null && first.getId() == last.getId();

        g.setColor(color);

        if (isPolygon) {
            path.closePath();
            g.fill(path);
        } else {
            AffineTransform tx = g.getTransform();
            double det = Math.abs(tx.getDeterminant());
            float base = det > 0 ? (float) (1.0 / Math.sqrt(det)) : 1.0f;
            float width = strokeWidth != null ? strokeWidth * base : base;

            if (dashed) {
                float[] dashPattern = {6 * base, 4 * base};
                g.setStroke(new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, dashPattern, 0f));
            } else {
                g.setStroke(new BasicStroke(width));
            }
            g.draw(path);
        }

        AffineTransform tx = g.getTransform();
        double det = Math.abs(tx.getDeterminant());
        float base = det > 0 ? (float) (1.0 / Math.sqrt(det)) : 1.0f;
        g.setStroke(new BasicStroke(base));
    }
}
