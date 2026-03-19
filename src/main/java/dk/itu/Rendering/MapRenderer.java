package dk.itu.Rendering;

import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmWay;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MapRenderer {


    private static final Color ROAD_COLOR = new Color(74, 79, 85);
    private static final Color WATER_COLOR = new Color(150, 180, 255);
    private static final Color LAND_COLOR = new Color(210, 235, 200);
    static final Color UNTAGGED_AREA_COLOR = new Color(205, 232, 195);

    private final List<OsmWay> roads = new ArrayList<>();
    private final List<OsmWay> water = new ArrayList<>();
    private final List<OsmWay> coastline = new ArrayList<>();
    private final List<OsmWay> untaggedAreas = new ArrayList<>();

    public MapRenderer(Map<Long, OsmWay> ways) {

        for (OsmWay way : ways.values()) {
            Map<String, String> tags = way.getTags();
            String natural = tags == null ? null : tags.get("natural");

            if (tags != null && tags.containsKey("highway")) {

                String highway = tags.get("highway");
                if ("construction".equals(highway) || "proposed".equals(highway)) {
                    continue;
                }
                roads.add(way);

            } else if ("coastline".equals(natural)) {
                coastline.add(way);
            } else if ("water".equals(natural)) {
                water.add(way);
            } else if (isArea(way)) {
                untaggedAreas.add(way);
            }
        }
        System.out.println("Roads: " + roads.size());
        System.out.println("coastline: " + coastline.size());
        System.out.println("Water: " + water.size());
        System.out.println("Untagged areas: " + untaggedAreas.size());
    }

    public void draw(Graphics2D g,  double zoomLevel) {

        g.setColor(new Color(200,220,255));
        g.fillRect(-1000,-1000,5000,5000);

        drawLand(g);
        drawWater(g);
        drawUntaggedAreas(g);
        drawRoads(g, zoomLevel);

    }


    private void drawRoads(Graphics2D g, double zoomLevel) {
        for (OsmWay road : roads) {
            Map<String, String> tags = road.getTags();
            if (tags == null) continue;

            String highway = tags.get("highway");
            if (highway == null) continue;

            if (zoomLevel < 2000) {
                if (!(highway.equals("motorway") || highway.equals("trunk"))) {
                    continue;
                }

            } else if (zoomLevel < 8000) {
                if (!(highway.equals("motorway") ||
                        highway.equals("trunk") ||
                        highway.equals("primary") ||
                        highway.equals("secondary") ||
                        highway.equals("tertiary"))) {
                    continue;
                }
            }


            Color color;
            int width;

            switch (highway) {

                case "motorway":
                case "trunk":
                    width = 4;
                    color = Color.BLACK;
                    break;

                case "primary":
                    width = 3;
                    color = new Color(60, 60, 60);
                    break;

                case "secondary":
                    width = 2;
                    color = new Color(90, 90, 90);
                    break;

                case "tertiary":
                    width = 2;
                    color = new Color(110, 110, 110);
                    break;

                case "residential":
                case "unclassified":
                case "living_street":
                    width = 1;
                    color = new Color(140, 140, 140);
                    break;

                case "service":
                    width = 1;
                    color = new Color(160, 160, 160);
                    break;

                default:
                    width = 1;
                    color = new Color(150, 150, 150);
            }
            if ("yes".equals(tags.get("tunnel"))) {
                color = new Color(120, 120, 120);
            }

            road.draw(g, color, width);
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

    private void drawUntaggedAreas(Graphics2D g) {
        for (OsmWay area : untaggedAreas) {
            area.draw(g, getUntaggedAreaColor(area), null);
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

    private Color getUntaggedAreaColor(OsmWay way) {
            return UNTAGGED_AREA_COLOR;
    }
}
