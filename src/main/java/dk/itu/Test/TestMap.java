package dk.itu;

import dk.itu.parser.OsmParser;
import dk.itu.Rendering.MapRenderer;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TestMap extends JPanel {

    private final MapRenderer renderer;
    private final SuperAffine transform = new SuperAffine();

    public TestMap() {

        // Parse Bornholm
        OsmParser parser = new OsmParser("bornholm/bornholm.osm");
        parser.parse();

        renderer = new MapRenderer(parser.getOsmWayMap());

        // Setup transform så Bornholm passer til vinduet
        List<Double> bbox = parser.getBoundingBox();

        double minLat = bbox.get(0);
        double minLon = bbox.get(1);
        double maxLat = bbox.get(2);
        double maxLon = bbox.get(3);

        double mapWidth = maxLon - minLon;
        double mapHeight = maxLat - minLat;

        double screenWidth = 1000;
        double screenHeight = 800;

        double scaleX = screenWidth / mapWidth;
        double scaleY = screenHeight / mapHeight;

        double scale = Math.min(scaleX, scaleY);

        transform.reset();
        transform.prependTranslation(-minLon, -maxLat);
        transform.prependScale(scale, scale);

        System.out.println("Nodes: " + parser.getOsmNodeMap().size());
        System.out.println("Ways: " + parser.getOsmWayMap().size());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(Color.WHITE);
        g2.fillRect(0,0,getWidth(),getHeight());

        g2.setTransform(transform);

        renderer.draw(g2);
    }

    public static void main(String[] args) {

        JFrame frame = new JFrame("Bornholm Map Test");
        TestMap panel = new TestMap();

        frame.add(panel);

        frame.setSize(1000, 800);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}