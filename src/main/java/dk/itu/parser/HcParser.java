package dk.itu.parser;

import dk.itu.DataStructures.GridIndex;
import dk.itu.Interfaces_Abstract.FileParser;
import dk.itu.models.HeightCurve.*;
import dk.itu.models.OsmModels.OsmNode;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class HcParser extends FileParser {
    private final String fileName;
    private final HashMap<Long,OsmNode> osmNodeMap;
    private List<OsmNode> roadNodes;

    public HcParser(String fileName,HashMap<Long,OsmNode> osmNodeMap){ this.fileName = fileName;this.osmNodeMap = osmNodeMap;}
    public void setRoadNodes(List<OsmNode> list){roadNodes = list;}

    public HeightCurveData parse(){
        HeightCurveData hcd = null;
        try{
            InputStream is = HcParser.class.getResourceAsStream("/data/" + fileName);
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));

            String line;
            double minLat=Double.POSITIVE_INFINITY; double maxLat=Double.NEGATIVE_INFINITY;
            double minLon=Double.POSITIVE_INFINITY; double maxLon=Double.NEGATIVE_INFINITY;

            List<HeightCurve> curves = new ArrayList<>();

            HeightCurve boundingBoxCurve = null;
            ArrayList<Coordinate> seaCoords = new ArrayList<>();
            seaCoords.add(new Coordinate(-90, 180));
            seaCoords.add(new Coordinate(-90, -180));
            seaCoords.add(new Coordinate(90, 180));
            seaCoords.add(new Coordinate(90, -180));
            seaCoords.add(new Coordinate(-90, -180));

            // Empty sea heightcurve
            HeightCurve sea = new HeightCurve(0,0,seaCoords);

            // adds all heightcurves to curves list
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();

                if (trimmed.startsWith("<hc")) {  // use trimmed
                    long id = getAttributeLong(trimmed, "id");
                    double height = getAttributeDouble(trimmed, "height");

                    List<Coordinate> coords = new ArrayList<>();
                    List<OsmNode> nodes = new ArrayList<>();

                    boolean isBbox = false;

                    // read until end of this <hc> block
                    while ((line = br.readLine()) != null) {
                        String inner = line.trim();

                        if (inner.startsWith("</hc")) {
                            break;
                        }

                        if (inner.startsWith("<coords")) {
                            double lat = getAttributeDouble(inner, "lat");
                            double lon = getAttributeDouble(inner, "lon");

                            // skip global bbox junk
                            if (Math.abs(lat) == 90.0 || Math.abs(lon) == 180.0) {
                                isBbox = true;
                                continue;
                            }

                            // gem coordinate
                            coords.add(new Coordinate(lat, lon));

                            // opdater bbox KUN for valide points
                            if (lat < minLat) minLat = lat;
                            if (lat > maxLat) maxLat = lat;
                            if (lon < minLon) minLon = lon;
                            if (lon > maxLon) maxLon = lon;
                        }

                        // nd ref
                        if(inner.startsWith("<nd")) {
                            long nodeId = getAttributeLong(inner, "ref");
                            OsmNode node = null;
                            if(osmNodeMap != null){
                                node = osmNodeMap.get(nodeId);
                            }
                            nodes.add(node);
                            roadNodes.remove(node);
                        }
                    }

                    if(isBbox){
                        HeightCurve Bbox = new HeightCurve(id,height,null);
                        Bbox.addNodes(nodes);
                        boundingBoxCurve = Bbox;
                        continue;
                    }

                    // Only store normal curves
                    if (coords.size() >= 2) {
                        HeightCurve curve = new HeightCurve(id, height, coords);
                        curve.addNodes(nodes);
                        curves.add(curve);
                    }
                }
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
            // Sea gets unaccounted node references
            sea.setNodeReferences(roadNodes);
            for(OsmNode node : roadNodes){
                System.out.println("nd id: " +node.getId());
            }
            //make boundingBoxCurve the root and with sea as child
            hcd = new HeightCurveData(minLat,minLon, maxLat, maxLon,sea,curves,boundingBoxCurve);

        } catch (IOException e) {
            System.out.println("Error reading file " + fileName);
        }
        return hcd;
    }
}
