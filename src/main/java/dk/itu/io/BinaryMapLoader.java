package dk.itu.io;

import dk.itu.DataStructures.GridIndex;
import dk.itu.models.HeightCurve.Coordinate;
import dk.itu.models.HeightCurve.HeightCurve;
import dk.itu.models.HeightCurve.HeightCurveData;
import dk.itu.models.OsmModels.Member;
import dk.itu.models.OsmModels.OsmElement;
import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmRelation;
import dk.itu.models.OsmModels.OsmWay;
import dk.itu.parser.ParserResult;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class BinaryMapLoader implements MapDataLoader {
    private final String filepath;

    public BinaryMapLoader(String filepath) {
        this.filepath = filepath;
    }

    @Override
    public LoadedMapData load() {
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new FileInputStream(filepath)))) {

            readHeader(in);

            List<Double> boundingBox = readBoundingBox(in);
            HashMap<Long, OsmNode> osmNodeMap = readNodes(in);
            HashMap<Long, OsmWay> osmWayMap = readWays(in, osmNodeMap);
            HashMap<Long, OsmRelation> osmRelationMap = readRelations(in, osmNodeMap, osmWayMap);
            HeightCurveData heightCurveData = readHeightCurveData(in, osmNodeMap);

            ParserResult parserResult = buildParserResult(osmNodeMap, osmWayMap, osmRelationMap);

            return new LoadedMapData(
                    parserResult,
                    osmNodeMap,
                    osmWayMap,
                    osmRelationMap,
                    boundingBox,
                    heightCurveData
            );

        } catch (IOException e) {
            throw new RuntimeException("Failed to load binary map from " + filepath, e);
        }
    }

    //Læser header og tjekker om filen er den rigtige type og version
    private void readHeader(DataInputStream in) throws IOException {
        int magic = in.readInt();
        int version = in.readInt();

        // "MAP"
        int expectedHexNum = 0x4D4150;
        if (magic != expectedHexNum) {
            throw new IOException("Invalid file format");
        }

        int expectedVersion = 1;
        if (version != expectedVersion) {
            throw new IOException("Unsupported file version: " + version);
        }
    }

    //Læser boundingbox og gemmer alle doubles i en liste
    private List<Double> readBoundingBox(DataInputStream in) throws IOException {
        int size = in.readInt();
        List<Double> boundingBox = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            boundingBox.add(in.readDouble());
        }
        return boundingBox;
    }

    //Læser nodes og gemmer dem i et map med id som nøgle
    private HashMap<Long, OsmNode> readNodes(DataInputStream in) throws IOException {
        int size = in.readInt();
        HashMap<Long, OsmNode> osmNodeMap = new HashMap<>();

        for (int i = 0; i < size; i++) {
            long id = in.readLong();
            double lat = in.readDouble();
            double lon = in.readDouble();

            OsmNode node = new OsmNode(id, lat, lon);
            osmNodeMap.put(id, node);
        }

        return osmNodeMap;
    }

    //Læser ways og bygger dem op ud fra node-id'er og tags
    private HashMap<Long, OsmWay> readWays(DataInputStream in, HashMap<Long, OsmNode> osmNodeMap) throws IOException {
        int size = in.readInt();
        HashMap<Long, OsmWay> osmWayMap = new HashMap<>();

        for (int i = 0; i < size; i++) {
            long wayId = in.readLong();

            int nodeCount = in.readInt();
            List<OsmNode> nodes = new ArrayList<>();
            for (int j = 0; j < nodeCount; j++) {
                long nodeId = in.readLong();
                nodes.add(osmNodeMap.get(nodeId));
            }

            HashMap<String, String> tags = readTags(in);

            OsmWay way = new OsmWay(wayId, nodes, tags);
            osmWayMap.put(wayId, way);
        }

        return osmWayMap;
    }

    //Læser tags og gemmer dem som key/value i et map
    private HashMap<String, String> readTags(DataInputStream in) throws IOException {
        int size = in.readInt();
        HashMap<String, String> tags = new HashMap<>();

        for (int i = 0; i < size; i++) {
            String key = in.readUTF();
            String value = in.readUTF();
            tags.put(key, value);
        }

        return tags;
    }

    //Læser relationer og bygger members op ud fra type, reference-id og role
    private HashMap<Long, OsmRelation> readRelations(
            DataInputStream in,
            HashMap<Long, OsmNode> osmNodeMap,
            HashMap<Long, OsmWay> osmWayMap
    ) throws IOException {
        int size = in.readInt();
        HashMap<Long, OsmRelation> osmRelationMap = new HashMap<>();

        for (int i = 0; i < size; i++) {
            long relationId = in.readLong();

            int memberCount = in.readInt();
            List<Member> members = new ArrayList<>();

            for (int j = 0; j < memberCount; j++) {
                byte type = in.readByte();
                long refId = in.readLong();
                String role = in.readUTF();

                OsmElement element;

                if (type == 1) {
                    element = osmNodeMap.get(refId);
                } else if (type == 2) {
                    element = osmWayMap.get(refId);
                } else if (type == 3) {
                    element = osmRelationMap.get(refId);
                    if (element == null) {
                        element = new OsmRelation(refId, new ArrayList<>(), new HashMap<>());
                        osmRelationMap.put(refId, (OsmRelation) element);
                    }
                } else {
                    throw new IOException("Unknown relation member type: " + type);
                }
                members.add(new Member(element, role));
            }

            HashMap<String, String> tags = readTags(in);

            //Placeholder
            OsmRelation existing = osmRelationMap.get(relationId);
            if (existing != null) {
                existing.setMembers(members);
                existing.setTags(tags);
            } else {
                OsmRelation relation = new OsmRelation(relationId, members, tags);
                osmRelationMap.put(relationId, relation);
            }
        }

        return osmRelationMap;
    }

    //Læser heightcurveData og bygger sea, boundingBoxCurve og alle curves op
    private HeightCurveData readHeightCurveData(DataInputStream in, HashMap<Long, OsmNode> osmNodeMap) throws IOException {
        double minLat = in.readDouble(); // step 1
        double minLon = in.readDouble(); // step 2
        double maxLat = in.readDouble(); // step 3
        double maxLon = in.readDouble(); // step 4


        HeightCurve boundingBoxCurve = readCurveBbox(in,osmNodeMap); // step 5

        HeightCurve sea = readHeightCurve(in, osmNodeMap); // step 6

        int curveCount = in.readInt(); // step 7

        List<HeightCurve> curves = new ArrayList<>();
        for (int i = 0; i < curveCount; i++) {
            curves.add(readHeightCurve(in, osmNodeMap)); // 8n
        }

        buildHeightCurveChildren(sea,curves,minLat,minLon,maxLat,maxLon);

        return new HeightCurveData(minLat, minLon, maxLat, maxLon, sea, curves, boundingBoxCurve);
    }

    private HeightCurve readCurveBbox(DataInputStream in, HashMap<Long, OsmNode> osmNodeMap) throws IOException {
        long id = in.readLong();
        double height = in.readDouble();

        int coordCount = in.readInt();
        HeightCurve boundingBoxCurve = new  HeightCurve(id, coordCount, null);

        int nodeReferenceCount = in.readInt();
        List<OsmNode> nodeReferences = new ArrayList<>();
        for (int i = 0; i < nodeReferenceCount; i++) {
            long nodeId = in.readLong();
            nodeReferences.add(osmNodeMap.get(nodeId));
        }

        boundingBoxCurve.addNodes(nodeReferences);

        return boundingBoxCurve;
    }

    //Læser en heightcurve og bygger den op med coordinates og node references
    private HeightCurve readHeightCurve(DataInputStream in, HashMap<Long, OsmNode> osmNodeMap) throws IOException {
        long id = in.readLong();
        double height = in.readDouble();

        int coordinateCount = in.readInt();
        List<Coordinate> coordinates = new ArrayList<>();
        for (int i = 0; i < coordinateCount; i++) {
            double lat = in.readDouble();
            double lon = in.readDouble();
            coordinates.add(new Coordinate(lat, lon));
        }

        HeightCurve heightCurve = new HeightCurve(id, height, coordinates);

        int nodeReferenceCount = in.readInt();
        List<OsmNode> nodeReferences = new ArrayList<>();
        for (int i = 0; i < nodeReferenceCount; i++) {
            long nodeId = in.readLong();
            nodeReferences.add(osmNodeMap.get(nodeId));
        }

        heightCurve.addNodes(nodeReferences);

        return heightCurve;
    }

    //Bygger ParserResult op igen ud fra de indlæste maps
    private ParserResult buildParserResult(
            HashMap<Long, OsmNode> osmNodeMap,
            HashMap<Long, OsmWay> osmWayMap,
            HashMap<Long, OsmRelation> osmRelationMap) {

        ParserResult parserResult = new ParserResult();
        for (OsmNode node : osmNodeMap.values()) {
            parserResult.addNode(node);
        }
        for (OsmWay way : osmWayMap.values()) {
            parserResult.addWay(way);
        }
        for (OsmRelation relation : osmRelationMap.values()) {
            parserResult.addRelation(relation);
        }
        return parserResult;
    }

    private void buildHeightCurveChildren(HeightCurve sea, List<HeightCurve> curves,double minLat, double minLon, double maxLat, double maxLon) {
        sea.getChildren().clear();
        for (HeightCurve curve : curves) {
            curve.getChildren().clear();
        }
        GridIndex<HeightCurve> grid = new GridIndex<>(512, minLat, maxLat, minLon, maxLon);
        for (HeightCurve c : curves){
            grid.insert(c);
        }

        // Iterate over curves
        for(HeightCurve curve : curves){
            if(curve.getCoords().isEmpty()) continue;
            //representative point
            Coordinate point = curve.getCoords().getFirst();

            double qx = point.getLon();
            double qy = point.getLat();
            List<HeightCurve> candidates = grid.query(point);

            // Bestparent
            HeightCurve best = null;
            double smallestArea = Double.MAX_VALUE;
            for(HeightCurve hc : candidates){
                //Skip same curve
                if (hc == curve) continue;
                if(hc.fastPoly != null && hc.getBBox().contains(point) && hc.fastPoly.pointInPolygon(qx, qy, hc.fastPoly)){
                    //Choose smallest parent
                    List <Coordinate> coords = hc.getCoords();
                    int n = coords.size();
                    double area = 0;
                    for (int i = 0; i < n; i++){
                        Coordinate current = coords.get(i);
                        Coordinate next = coords.get((i+1) % n); //%n used to wrap around
                        area += current.getLon() * next.getLat();
                        area -= next.getLon() * current.getLat();
                    }
                    area = Math.abs(area) / 2.0;

                    if(area < smallestArea){
                        smallestArea = area;
                        best = hc;
                    }
                }
            }
            // If curve doesn't have any possible parent, then sea is its parent
            Objects.requireNonNullElse(best, sea).getChildren().add(curve);
        }
    }
}
