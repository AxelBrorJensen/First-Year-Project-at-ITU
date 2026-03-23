package dk.itu.Test;

import dk.itu.Rendering.MapRenderer;
import dk.itu.SuperAffine;
import dk.itu.parser.OsmParser;

import java.awt.*;
import java.util.List;

public class TestMap extends Canvas {

    private final MapRenderer renderer;
    private static final double LON_SCALE = 0.65;
    private final SuperAffine transform = new SuperAffine();

    public TestMap() {

        // Parse Bornholm
        OsmParser parser = new OsmParser("bornholm/bornholm.osm");
        parser.parse();

        renderer = new MapRenderer(parser.getOsmWayMap(), parser.getOsmRelationMap());

        // Bounding box
        List<Double> bbox = parser.getBoundingBox();

        double minLat = bbox.get(0);
        double minLon = bbox.get(1);
        double maxLat = bbox.get(2);
        double maxLon = bbox.get(3);

        double mapWidth = (maxLon - minLon) * LON_SCALE;
        double mapHeight = maxLat - minLat;

        double screenWidth = 1000;
        double screenHeight = 800;

        double scaleX = screenWidth / mapWidth;
        double scaleY = screenHeight / mapHeight;

        double scale = Math.min(scaleX, scaleY);

        // Setup transform
        transform.reset();
        transform.prependTranslation(-minLon, -maxLat);
        transform.prependScale(scale, -scale);

        System.out.println("Nodes: " + parser.getOsmNodeMap().size());
        System.out.println("Ways: " + parser.getOsmWayMap().size());
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        // Apply transform
        g2.setTransform(transform);

        double zoomLevel = transform.getScaleX();
        renderer.draw(g2, zoomLevel);
    }

    public static void main(String[] args) {
        Frame frame = new Frame("Bornholm Map Test");
        TestMap canvas = new TestMap();

        frame.add(canvas);
        frame.setSize(1000, 800);

        //Closing the window
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                frame.dispose();
            }
        });
        frame.setVisible(true);
    }
}