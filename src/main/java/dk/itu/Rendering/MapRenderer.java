package dk.itu.Rendering;

import dk.itu.models.OsmModels.Member;
import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmRelation;
import dk.itu.models.OsmModels.OsmWay;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class MapRenderer {

    private static final double LON_SCALE = 0.65;

    private static final Color ROAD_COLOR = Color.BLACK;
    private static final Color WATER_COLOR = new Color(150, 180, 255);
    private static final Color COASTLINE_COLOR = new Color(210, 235, 200);
    private static final Color FOREST_COLOR = new Color(0, 152, 0);
    private static final Color BEACH_COLOR = new Color(255, 255, 0);
    static final Color UNTAGGED_AREA_COLOR = Color.WHITE;
    static final Color OTHER_TAGGED_COLOR = new Color(200, 220, 190);

    private final List<OsmWay> roads = new ArrayList<>();
    private final List<OsmWay> water = new ArrayList<>();
    private final List<OsmWay> coastline = new ArrayList<>();
    private final List<OsmWay> forest = new ArrayList<>();
    private final List<OsmWay> beach = new ArrayList<>();
    private final List<OsmWay> untaggedWays = new ArrayList<>();
    private final List<OsmWay> otherTagged = new ArrayList<>();

    private final List<Path2D> coastlineRelationLandPolygons = new ArrayList<>();

    public MapRenderer(Map<Long, OsmWay> ways) {
        this(ways, new HashMap<>());
    }

    public MapRenderer(Map<Long, OsmWay> ways, Map<Long, OsmRelation> relations) {
        for (OsmWay way : ways.values()) {
            Map<String, String> tags = way.getTags();

            boolean classified = false;


            if (tags != null && tags.containsKey("highway")) {
                String highway = tags.get("highway");
                if (!"construction".equals(highway) && !"proposed".equals(highway)) {
                    roads.add(way);
                    classified = true;
                }
            }

            if (tags != null) {
                String natural = tags.get("natural");
                if ("coastline".equals(natural)) {
                    coastline.add(way);
                    classified = true;
                } else if ("water".equals(natural)) {
                    water.add(way);
                    classified = true;
                } else if ("beach".equals(natural)) {
                    beach.add(way);
                    classified = true;
                }

                String landuse = tags.get("landuse");
                if ("forest".equals(landuse)) {
                    forest.add(way);
                    classified = true;
                }
            }

            if (!classified && tags != null && !tags.isEmpty()) {
                otherTagged.add(way);
            } else if (!classified && (tags == null || tags.isEmpty())) {
                untaggedWays.add(way);
            }
        }


        buildCoastlineRelationLandPolygons(relations);

        System.out.println("Roads: " + roads.size());
        System.out.println("coastline: " + coastline.size());
        System.out.println("Water: " + water.size());
        System.out.println("Forest: " + forest.size());
        System.out.println("Beach: " + beach.size());
        System.out.println("Other tagged: " + otherTagged.size());
        System.out.println("Untagged ways: " + untaggedWays.size());
        System.out.println("Coastline relation land polygons: " + coastlineRelationLandPolygons.size());
    }


    public void draw(Graphics2D g) {
        g.setColor(new Color(200, 220, 255));
        g.fillRect(-1000, -1000, 5000, 5000);

        drawWater(g);
        drawCoastlineRelationLand(g);
        drawUntaggedWays(g);
        drawOtherTagged(g);
        drawCoast(g);
        drawForest(g);
        drawBeach(g);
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

    private void drawCoast(Graphics2D g) {
        for (OsmWay coast : coastline) {
            coast.draw(g, COASTLINE_COLOR, null);
        }
    }

    private void drawForest(Graphics2D g) {
        for (OsmWay treeArea : forest) {
            treeArea.draw(g, FOREST_COLOR, null);
        }
    }

    private void drawBeach(Graphics2D g) {
        for (OsmWay beachWay : beach) {
            beachWay.draw(g, BEACH_COLOR, null);
        }
    }

    private void drawOtherTagged(Graphics2D g) {
        for (OsmWay way : otherTagged) {
            way.draw(g, OTHER_TAGGED_COLOR, null);
        }
    }

    private void drawUntaggedWays(Graphics2D g) {
        for (OsmWay way : untaggedWays) {
            way.draw(g, UNTAGGED_AREA_COLOR, null);
        }
    }

    private void drawCoastlineRelationLand(Graphics2D g) {
        g.setColor(COASTLINE_COLOR);
        for (Path2D polygon : coastlineRelationLandPolygons) {
            g.fill(polygon);
        }
    }

    private void buildCoastlineRelationLandPolygons(Map<Long, OsmRelation> relations) {
        if (relations == null || relations.isEmpty()) {
            return;
        }

        for (OsmRelation relation : relations.values()) {
            if (!isCoastlineMultipolygonRelation(relation)) {
                continue;
            }

            List<OsmWay> outerWays = new ArrayList<>();
            List<OsmWay> innerWays = new ArrayList<>();

            for (Member member : relation.getMembers()) {
                if (!(member.getElement() instanceof OsmWay way)) {
                    continue;
                }
                String role = member.getRole();
                if ("inner".equals(role)) {
                    innerWays.add(way);
                } else {
                    outerWays.add(way);
                }
            }

            List<List<OsmNode>> outerRings = stitchWaysIntoClosedRings(outerWays);
            if (outerRings.isEmpty()) {
                continue;
            }

            List<List<OsmNode>> innerRings = stitchWaysIntoClosedRings(innerWays);

            Path2D relationPolygon = new Path2D.Double(Path2D.WIND_EVEN_ODD);
            for (List<OsmNode> ring : outerRings) {
                appendRing(relationPolygon, ring);
            }
            for (List<OsmNode> ring : innerRings) {
                appendRing(relationPolygon, ring);
            }

            coastlineRelationLandPolygons.add(relationPolygon);
        }
    }

    private boolean isCoastlineMultipolygonRelation(OsmRelation relation) {
        Map<String, String> tags = relation.getTags();
        if (tags == null) {
            return false;
        }

        String type = tags.get("type");
        if (!"multipolygon".equals(type) && !"boundary".equals(type)) {
            return false;
        }

        String natural = tags.get("natural");
        String place = tags.get("place");
        return "coastline".equals(natural) || "island".equals(place) || "islet".equals(place);
    }

    private List<List<OsmNode>> stitchWaysIntoClosedRings(List<OsmWay> ways) {
        List<List<OsmNode>> rings = new ArrayList<>();
        List<OsmWay> remaining = new ArrayList<>(ways);

        while (!remaining.isEmpty()) {
            OsmWay seed = remaining.remove(0);
            Deque<OsmNode> chain = new ArrayDeque<>(safeNodes(seed));
            if (chain.size() < 2) {
                continue;
            }

            boolean changed;
            do {
                changed = false;
                Iterator<OsmWay> it = remaining.iterator();
                while (it.hasNext()) {
                    OsmWay candidate = it.next();
                    List<OsmNode> nodes = safeNodes(candidate);
                    if (nodes.size() < 2) {
                        it.remove();
                        continue;
                    }

                    if (appendIfConnected(chain, nodes)) {
                        it.remove();
                        changed = true;
                    }
                }
            } while (changed);

            if (isClosed(chain)) {
                rings.add(new ArrayList<>(chain));
            }
        }

        return rings;
    }

    private boolean appendIfConnected(Deque<OsmNode> chain, List<OsmNode> nodes) {
        OsmNode head = chain.peekFirst();
        OsmNode tail = chain.peekLast();
        OsmNode first = nodes.get(0);
        OsmNode last = nodes.get(nodes.size() - 1);

        if (sameNodeId(tail, first)) {
            for (int i = 1; i < nodes.size(); i++) chain.addLast(nodes.get(i));
            return true;
        }
        if (sameNodeId(tail, last)) {
            for (int i = nodes.size() - 2; i >= 0; i--) chain.addLast(nodes.get(i));
            return true;
        }
        if (sameNodeId(head, last)) {
            for (int i = nodes.size() - 2; i >= 0; i--) chain.addFirst(nodes.get(i));
            return true;
        }
        if (sameNodeId(head, first)) {
            for (int i = 1; i < nodes.size(); i++) chain.addFirst(nodes.get(i));
            return true;
        }

        return false;
    }

    private List<OsmNode> safeNodes(OsmWay way) {
        List<OsmNode> list = new ArrayList<>();
        if (way == null || way.getNodes() == null) {
            return list;
        }
        for (OsmNode n : way.getNodes()) {
            if (n != null) {
                list.add(n);
            }
        }
        return list;
    }

    private boolean isClosed(Deque<OsmNode> chain) {
        if (chain.size() < 4) {
            return false;
        }
        return sameNodeId(chain.peekFirst(), chain.peekLast());
    }

    private boolean sameNodeId(OsmNode a, OsmNode b) {
        return a != null && b != null && a.getId() == b.getId();
    }

    private void appendRing(Path2D path, List<OsmNode> ring) {
        if (ring == null || ring.size() < 4) {
            return;
        }

        OsmNode first = ring.get(0);
        path.moveTo(first.getLon() * LON_SCALE, first.getLat());
        for (int i = 1; i < ring.size(); i++) {
            OsmNode n = ring.get(i);
            path.lineTo(n.getLon() * LON_SCALE, n.getLat());
        }
        path.closePath();
    }
}
