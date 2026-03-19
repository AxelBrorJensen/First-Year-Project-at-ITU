package dk.itu.Rendering;

import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmWay;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MapRendererTest {

    @Test
    void drawRendersWays() {
        // creates ways with tags + one without a tag
        SpyWay road = new SpyWay(1L, lineNodes(1), tags("highway", "residential"));
        SpyWay water = new SpyWay(2L, closedAreaNodes(2), tags("natural", "water"));
        SpyWay coast = new SpyWay(3L, closedAreaNodes(3), tags("natural", "coastline"));
        SpyWay noTagArea = new SpyWay(4L, closedAreaNodes(4), new HashMap<>());

        Map<Long, OsmWay> ways = new LinkedHashMap<>();
        ways.put(road.getId(), road);
        ways.put(water.getId(), water);
        ways.put(coast.getId(), coast);
        ways.put(noTagArea.getId(), noTagArea);

        MapRenderer renderer = new MapRenderer(ways);
        Graphics2D g = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB).createGraphics();

        assertDoesNotThrow(() -> renderer.draw(g, 1.0));

        assertEquals(1, road.drawCalls);
        assertEquals(1, water.drawCalls);
        assertEquals(1, coast.drawCalls);
        assertEquals(1, noTagArea.drawCalls);

        assertEquals(Color.BLACK, road.lastColor);
        assertEquals(new Color(150, 180, 255), water.lastColor);
        assertEquals(new Color(210, 235, 200), coast.lastColor);
        assertEquals(new Color(205, 232, 195), noTagArea.lastColor);
    }

    private static HashMap<String, String> tags(String key, String value) {
        HashMap<String, String> map = new HashMap<>();
        map.put(key, value);
        return map;
    }

    private static List<OsmNode> lineNodes(long baseId) {
        List<OsmNode> nodes = new ArrayList<>();
        nodes.add(new OsmNode(baseId * 100 + 1, 0.0, 0.0));
        nodes.add(new OsmNode(baseId * 100 + 2, 1.0, 1.0));
        return nodes;
    }

    private static List<OsmNode> closedAreaNodes(long baseId) {
        List<OsmNode> nodes = new ArrayList<>();
        OsmNode first = new OsmNode(baseId * 100 + 1, 0.0, 0.0);
        nodes.add(first);
        nodes.add(new OsmNode(baseId * 100 + 2, 0.0, 1.0));
        nodes.add(new OsmNode(baseId * 100 + 3, 1.0, 1.0));
        nodes.add(first);
        return nodes;
    }

    static class SpyWay extends OsmWay {
        int drawCalls = 0;
        Color lastColor;

        SpyWay(long id, List<OsmNode> nodes, HashMap<String, String> tags) {
            super(id, nodes, tags);
        }

        @Override
        public void draw(Graphics2D g, Color color, Integer strokeWidth) {
            drawCalls++;
            lastColor = color;
        }
    }
}
