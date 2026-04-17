package dk.itu.Rendering;

import dk.itu.models.OsmModels.Member;
import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmRelation;
import dk.itu.models.OsmModels.OsmWay;
import javafx.scene.layout.Background;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.*;
import java.util.List;

import static dk.itu.App.LON_SCALE;

public class MapRenderer {

    private final List<OsmWay> roads = new ArrayList<>();
    private final List<OsmWay> water = new ArrayList<>();
    private final List<OsmWay> waterways = new ArrayList<>();
    private final List<OsmWay> coastline = new ArrayList<>();
    private final List<OsmWay> forest = new ArrayList<>();
    private final List<OsmWay> beach = new ArrayList<>();
    private final List<OsmWay> landuse = new ArrayList<>();
    private final List<OsmWay> leisure = new ArrayList<>();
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

            // Roads
            if (tags != null && tags.containsKey("highway")) {
                String highway = tags.get("highway");

                if ("construction".equals(highway) ||
                        "proposed".equals(highway) ||
                        "track".equals(highway) ||
                        "path".equals(highway) ||
                        "footway".equals(highway)) {
                    continue;
                }

                roads.add(way);
                classified = true;
            }

            // Natur / land
            if (tags != null) {
                String natural = tags.get("natural");

                if ("coastline".equals(natural)) {
                    coastline.add(way);
                    classified = true;
                } else if ("water".equals(natural)) {
                    water.add(way);
                    classified = true;
                } else if ("beach".equals(natural) || "sand".equals(natural)) {
                    beach.add(way);
                    classified = true;
                } else if (natural != null) {
                    otherTagged.add(way);
                    classified = true;
                }

                String landuseTag = tags.get("landuse");
                if (landuseTag != null) {
                    if ("forest".equals(landuseTag)) {
                        forest.add(way);
                    } else {
                        landuse.add(way);
                    }
                    classified = true;
                }

                String leisureTag = tags.get("leisure");
                if (leisureTag != null) {
                    leisure.add(way);
                    classified = true;
                }

                String waterwayTag = tags.get("waterway");
                if (waterwayTag != null) {
                    waterways.add(way);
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
    }

    public void draw(Graphics2D g) {


        // Background (vand)
        g.setColor(new Color(200, 220, 255));
        g.fillRect(-1000, -1000, 5000, 5000);

        // Land polygons (coastline - MEGET vigtig)
        drawFilledPolygons(g, coastlineRelationLandPolygons, new Color(210, 235, 200));
        drawWays(g,coastline);

        // Landuse & leisure (background areas)
        drawWays(g, landuse);
        drawWays(g, leisure);

        // Natural areas
        drawWays(g, otherTagged);
        drawWays(g, beach);
        drawWays(g, forest);

        // Water (on top of land)
        drawWays(g, water);
        drawWays(g, waterways);

        drawWays(g, untaggedWays);
        drawWays(g, roads);

        // Optional view of rectangles for Roads R-tree
        /*
        for (OsmWay way : roads) {
            Path2D path = new Path2D.Double();
            path.moveTo(way.minLon*LON_SCALE, way.minLat);
            path.lineTo(way.maxLon*LON_SCALE, way.minLat);
            path.lineTo(way.maxLon*LON_SCALE, way.maxLat);
            path.lineTo(way.minLon*LON_SCALE, way.maxLat);
            path.lineTo(way.minLon*LON_SCALE, way.minLat);
            path.closePath();
            g.setStroke(new BasicStroke((float)0.000001));
            g.setColor(new Color(0,0,0));
            g.draw(path);
            g.setColor(new Color(170, 180, 255,60));
            g.fill(path);
        }
        */
    }

    private void drawWays(Graphics2D g, List<OsmWay> ways) {
        for (OsmWay way : ways) {
            Style style = StyleResolver.getStyle(way.getTags());
            if (!style.visible) continue;
            way.draw(g, style.color, style.width, style.dashed);
        }
    }

    private void drawFilledPolygons(Graphics2D g, List<Path2D> polygons, Color color) {
        g.setColor(color);
        for (Path2D polygon : polygons) {
            g.fill(polygon);
        }
    }

    /*
    Går igennem alle relations
    Vælger kun coastline-multipolygoner via isCoastlineMultipolygonRelation()
    Samler realtions i Inner-/OuterWays Lister
    outerWays
    Kalder StichWaysIntoClosedRings()
    */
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
        if (tags == null) return false;

        String type = tags.get("type");
        if (!"multipolygon".equals(type) && !"boundary".equals(type)) return false;

        String natural = tags.get("natural");
        String place = tags.get("place");

        return "coastline".equals(natural) ||
                "island".equals(place) ||
                "islet".equals(place);
    }

    //Syr/lukker Inner-/Outerways listerne til lukkede ringe
    private List<List<OsmNode>> stitchWaysIntoClosedRings(List<OsmWay> ways) {
        List<List<OsmNode>> rings = new ArrayList<>();
        List<OsmWay> remaining = new ArrayList<>(ways);

        while (!remaining.isEmpty()) {
            OsmWay seed = remaining.remove(0);
            Deque<OsmNode> chain = new ArrayDeque<>(safeNodes(seed));

            if (chain.size() < 2) continue;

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

    //Forbinder ways ud fra deres endne noder, og ikke ud fra deres placering i fileren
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
        if (way == null || way.getNodes() == null) return list;

        for (OsmNode n : way.getNodes()) {
            if (n != null) list.add(n);
        }

        return list;
    }

    private boolean isClosed(Deque<OsmNode> chain) {
        if (chain.size() < 4) return false;
        return sameNodeId(chain.peekFirst(), chain.peekLast());
    }

    private boolean sameNodeId(OsmNode a, OsmNode b) {
        return a != null && b != null && a.getId() == b.getId();
    }

    //laver nodernes koordinater om til en Path2D.
    private void appendRing(Path2D path, List<OsmNode> ring) {
        if (ring == null || ring.size() < 4) return;

        OsmNode first = ring.get(0);
        path.moveTo(first.getLon() * LON_SCALE, first.getLat());

        for (int i = 1; i < ring.size(); i++) {
            OsmNode n = ring.get(i);
            path.lineTo(n.getLon() * LON_SCALE, n.getLat());
        }

        path.closePath();
    }
    public List<OsmWay> getRoads() {
        return roads;
    }
}