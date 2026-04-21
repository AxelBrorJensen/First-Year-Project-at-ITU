package dk.itu.Rendering;

import dk.itu.models.HeightCurve.BBox;
import dk.itu.models.HeightCurve.Coordinate;
import dk.itu.models.OsmModels.Member;
import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmRelation;
import dk.itu.models.OsmModels.OsmWay;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static dk.itu.App.LON_SCALE;

public class MapRenderer {
    private static final Color BACKGROUND_COLOR = new Color(200, 220, 255);
    private static final Color COASTLINE_LAND_COLOR = new Color(210, 235, 200);

    private final QuadTree roads;
    private final QuadTree water;
    private final QuadTree waterways;
    private final QuadTree coastline;
    private final QuadTree forest;
    private final QuadTree beach;
    private final QuadTree landuse;
    private final QuadTree leisure;
    private final QuadTree untaggedWays;
    private final QuadTree otherTagged;
    private final BBox worldBounds;

    private final List<Path2D> coastlineRelationLandPolygons = new ArrayList<>();

    public MapRenderer(Map<Long, OsmWay> ways) {
        this(ways, new HashMap<>());
    }

    public MapRenderer(Map<Long, OsmWay> ways, Map<Long, OsmRelation> relations) {
        worldBounds = computeWorldBounds(ways);

        roads = createTree(worldBounds);
        water = createTree(worldBounds);
        waterways = createTree(worldBounds);
        coastline = createTree(worldBounds);
        forest = createTree(worldBounds);
        beach = createTree(worldBounds);
        landuse = createTree(worldBounds);
        leisure = createTree(worldBounds);
        untaggedWays = createTree(worldBounds);
        otherTagged = createTree(worldBounds);

        for (OsmWay way : ways.values()) {
            Map<String, String> tags = way.getTags();
            boolean classified = false;

            // Roads
            if (tags != null && tags.containsKey("highway")) {
                String highway = tags.get("highway");

                /*if ("construction".equals(highway)
                        || "proposed".equals(highway)
                        || "track".equals(highway)
                        || "path".equals(highway)
                        || "footway".equals(highway)) {
                    continue;
                }*/

                addWay(roads, way);
                classified = true;
            }

            // Natur / land
            if (tags != null) {
                String natural = tags.get("natural");

                if ("coastline".equals(natural)) {
                    addWay(coastline, way);
                    classified = true;
                } else if ("water".equals(natural)) {
                    addWay(water, way);
                    classified = true;
                } else if ("beach".equals(natural) || "sand".equals(natural)) {
                    addWay(beach, way);
                    classified = true;
                } else if(natural != null){
                    addWay(otherTagged, way);
                    classified = true;
                }

                String landuseTag = tags.get("landuse");
                if(landuseTag !=null){
                    if("forest".equals(landuseTag)){
                        addWay(forest,way);
                    } else {
                        addWay(landuse,way);
                    }
                    classified = true;
                }

                String leisureTag = tags.get("leisure");
                if (leisureTag != null){
                    addWay(leisure,way);
                    classified = true;
                }

                String waterwayTag = tags.get("waterway");
                if (waterwayTag != null) {
                    addWay(waterways,way);
                    classified = true;
                }
            }

            if (!classified && tags != null && !tags.isEmpty()) {
                addWay(otherTagged, way);
            } else if (!classified) {
                addWay(untaggedWays, way);
            }
        }

        buildCoastlineRelationLandPolygons(relations);
    }

    public void draw(Graphics2D g) {
        draw(g, worldBounds, Double.POSITIVE_INFINITY);
    }

    public void draw(Graphics2D g, BBox visibleArea, double zoomLevel) {

        g.setColor(BACKGROUND_COLOR);
        g.fillRect(-1000, -1000, 5000, 5000);

        BBox area = visibleArea != null ? visibleArea : worldBounds;

        // Land polygons (coastline - MEGET vigtig)
        drawFilledPolygons(g,coastlineRelationLandPolygons, new Color(210, 235, 200));
        drawWays(g,coastline, area, zoomLevel);

        // Landuse and leisure (backround areas)
        drawWays(g, landuse, area, zoomLevel);
        drawWays(g, leisure, area, zoomLevel);

        //Natural areas
        drawWays(g, otherTagged, area, zoomLevel);
        drawWays(g, forest, area, zoomLevel);
        drawWays(g, beach, area, zoomLevel);

        // Water (on top of land
        drawWays(g, water, area, zoomLevel);
        drawWays(g, waterways, area, zoomLevel);

        drawWays(g, untaggedWays, area, zoomLevel);
        drawWays(g, roads, area, zoomLevel);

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

    private QuadTree createTree(BBox bounds) {
        return new QuadTree(bounds);
    }

    // Ways that should be force-rendered as ferry routes even though
    // their OSM tags say otherwise (e.g. historic/disused routes we want to keep visible)
    private static final long BORNHOLM_SE_FERRY_WAY_ID = 34392903L;

    private void addWay(QuadTree tree, OsmWay way) {
        BBox bbox = getWayBBox(way);
        if (bbox == null) {
            return;
        }

        Style style;
        if (way.getId() == BORNHOLM_SE_FERRY_WAY_ID) {
            // Force render as ferry (blue dashed), matching the other ferry lines
            style = new Style(new Color(100, 160, 230), 2, true, true);
        } else {
            style = StyleResolver.getStyle(way.getTags());
        }
        if (style == null || !style.visible) {
            return;
        }

        tree.insert(new RenderItem(way, bbox, style, style.minZoom));
    }

    private void drawWays(Graphics2D g, QuadTree tree, BBox visibleArea, double zoomLevel) {
        for (RenderItem item : tree.query(visibleArea)) {
            if (zoomLevel < item.minZoom) {continue;}
            item.way.draw(g, item.style.color, item.style.width, item.style.dashed);
        }
    }

    private void drawFilledPolygons(Graphics2D g, List<Path2D> polygons, Color color) {
        g.setColor(color);
        for (Path2D polygon : polygons) {
            g.fill(polygon);
        }
    }

    private BBox computeWorldBounds(Map<Long, OsmWay> ways) {
        double minLat = Double.POSITIVE_INFINITY;
        double maxLat = Double.NEGATIVE_INFINITY;
        double minLon = Double.POSITIVE_INFINITY;
        double maxLon = Double.NEGATIVE_INFINITY;

        for (OsmWay way : ways.values()) {
            BBox bbox = getWayBBox(way);
            if (bbox == null) {
                continue;
            }

            minLat = Math.min(minLat, bbox.minLat);
            maxLat = Math.max(maxLat, bbox.maxLat);
            minLon = Math.min(minLon, bbox.minLon);
            maxLon = Math.max(maxLon, bbox.maxLon);
        }

        if (!Double.isFinite(minLat) || !Double.isFinite(maxLat) || !Double.isFinite(minLon) || !Double.isFinite(maxLon)) {
            return new BBox(0, 1, 0, 1);
        }

        return new BBox(minLat, maxLat, minLon, maxLon);
    }

    private BBox getWayBBox(OsmWay way) {
        if (way == null || way.getNodes() == null || way.getNodes().isEmpty()) {
            return null;
        }

        List<Coordinate> coords = new ArrayList<>();
        for (OsmNode node : way.getNodes()) {
            if (node != null) {
                coords.add(new Coordinate(node.getLat(), node.getLon()));
            }
        }

        if (coords.isEmpty()) {
            return null;
        }

        return BBox.compute(coords);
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
}