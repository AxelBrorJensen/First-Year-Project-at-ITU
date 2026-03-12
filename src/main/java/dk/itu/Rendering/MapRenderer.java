package dk.itu.Rendering;

import dk.itu.models.OsmNode;
import dk.itu.models.OsmWay;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MapRenderer {

    private static final Color ROAD_COLOR = Color.BLACK;
    private static final Color WATER_COLOR = new Color(150, 180, 255);
    private static final Color LAND_COLOR = new Color(230, 230, 210);
    static final Color HEIGHT_BASE_COLOR = new Color(186, 209, 160);

    private final List<OsmWay> roads = new ArrayList<>();
    private final List<OsmWay> water = new ArrayList<>();
    private final List<OsmWay> coastline = new ArrayList<>();
    private final List<OsmWay> heightAreas = new ArrayList<>();

    public MapRenderer(Map<Long, OsmWay> ways) {
        for (OsmWay way : ways.values()) {
            Map<String, String> tags = way.getTags();
            String natural = tags == null ? null : tags.get("natural");

            if (tags != null && tags.containsKey("highway")) {
                roads.add(way);
            } else if ("coastline".equals(natural)) {
                coastline.add(way);
            } else if ("water".equals(natural)) {
                water.add(way);
            } else if (isArea(way)) {
                // Closed areas with no supported tag are rendered as terrain.
                heightAreas.add(way);
            }
        }

        System.out.println("Roads: " + roads.size());
        System.out.println("coastline: " + coastline.size());
        System.out.println("Water: " + water.size());
        System.out.println("Height areas: " + heightAreas.size());
    }

    public void draw(Graphics2D g) {
        drawWater(g);
        drawLand(g);
        drawHeightAreas(g);
        drawRoads(g);
    }

    private void drawRoads(Graphics2D g) {
        for (OsmWay road : roads) {
            road.draw(g, ROAD_COLOR, 1);
        }
    }

    private void drawWater(Graphics2D g) {
        for (OsmWay w : water) {
            w.draw(g, WATER_COLOR, null);
        }
    }

    private void drawLand(Graphics2D g) {
        for (OsmWay coast : coastline) {
            coast.draw(g, LAND_COLOR, null);
        }
    }

    private void drawHeightAreas(Graphics2D g) {
        for (OsmWay area : heightAreas) {
            area.draw(g, getHeightCurveColor(area), null);
        }
    }


    private boolean isArea(OsmWay way) {
        List<OsmNode> nodes = way.getNodes();
        if (nodes == null || nodes.size() < 3) {
            return false;
        }
        OsmNode first = nodes.get(0);
        OsmNode last = nodes.get(nodes.size() - 1);
        return first != null && last != null && first.getId() == last.getId();
    }

    private Color getHeightCurveColor(OsmWay way) {
        Map<String, String> tags = way.getTags();
        if (tags == null) {
            return HEIGHT_BASE_COLOR;
        }

        String rawElevation = tags.get("ele");
        if (rawElevation == null) {
            return HEIGHT_BASE_COLOR;
        }
        // skal nok ændres  fik bare ai til at komme med en ide imens jeg ventede på hcdata reader ting
        try {
            String cleaned = rawElevation.replace(',', '.').replaceAll("[^0-9+\\-.]", "");
            if (cleaned.isBlank()) {
                return HEIGHT_BASE_COLOR;
            }

            double elevation = Double.parseDouble(cleaned);
            double t = Math.max(0.0, Math.min(1.0, (elevation + 50.0) / 1000.0));

            int r = clamp((int) Math.round(186 + 48 * t));
            int g = clamp((int) Math.round(209 - 90 * t));
            int b = clamp((int) Math.round(160 - 110 * t));

            return new Color(r, g, b);
        } catch (NumberFormatException ignored) {
            return HEIGHT_BASE_COLOR;
        }
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
