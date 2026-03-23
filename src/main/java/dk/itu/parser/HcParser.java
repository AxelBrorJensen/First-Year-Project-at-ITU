package dk.itu.parser;

import dk.itu.Interfaces_Abstract.FileParser;
import dk.itu.models.HeightCurve.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class HcParser extends FileParser {
    private final String fileName;
    public HcParser(String fileName){ this.fileName = fileName;}
    public HeightCurveData parse(){
        HeightCurveData hcd = null;
        try{
            InputStream is = HcParser.class.getResourceAsStream("/data/" + fileName);
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));

            String line;
            double minLat=Double.POSITIVE_INFINITY; double maxLat=Double.NEGATIVE_INFINITY;
            double minLon=Double.POSITIVE_INFINITY; double maxLon=Double.NEGATIVE_INFINITY;

            List<HeightCurve> curves = new ArrayList<>();

            // Empty sea heightcurve
            HeightCurve sea = new HeightCurve(0,-1,new ArrayList<>());

            // adds all heightcurves to curves list
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();

                if (trimmed.startsWith("<hc")) {  // use trimmed
                    long id = getAttributeLong(trimmed, "id");
                    double height = getAttributeDouble(trimmed, "height");

                    List<Coordinate> coords = new ArrayList<>();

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
                        // ignore all other tags like <nd ref="..."/>
                    }

                    // Only store normal curves
                    if (id >= 0) {
                        if (coords.size() >= 2) {
                            curves.add(new HeightCurve(id, height, coords));
                        }
                    }
                }
            }

            GridIndex<HeightCurve> grid = new GridIndex<>(512, minLat, maxLat, minLon, maxLon);
            for (HeightCurve c : curves){
                grid.insert(c);
            }

            // Iterate over curves
            for(HeightCurve curve : curves){
                //representative point
                if(curve.getCoords().isEmpty()) continue;
                Coordinate point = curve.getCoords().getFirst();
                double qx = point.getLon();
                double qy = point.getLat();
                List<HeightCurve> candidates = grid.query(point);

                // Bestparent
                HeightCurve best = null;

                for(HeightCurve hc : candidates){
                    //Skip same curve
                    if(hc==curve) continue;
                    if(hc.fastPoly != null && hc.getBBox().contains(point) && pointInPolygon(qx, qy, hc.fastPoly)){
                        //Choose smallest parent
                        if(best == null||hc.getHeight()>best.getHeight()){
                            best = hc;
                        }
                    }
                }
                // If curve doesn't have any possible parent, then sea is its parent
                Objects.requireNonNullElse(best, sea).getChildren().add(curve);
            }

            // TODO: ADD Node references to point to OsmNode objects

            hcd = new HeightCurveData(minLat,minLon, maxLat, maxLon,sea,curves);

        } catch (IOException e) {
            System.out.println("Error reading file " + fileName);
        }
        return hcd;
    }

    private boolean pointInPolygon(double qx, double qy, FastPolygon poly) {
        boolean inside = false;
        double[] xs = poly.xs;
        double[] ys = poly.ys;
        double[] slopes = poly.slopes;
        double[] minY = poly.minY;
        double[] maxY = poly.maxY;
        int n = poly.n;

        for (int i = 0, j = n - 1; i < n; j = i++) {

            // Fast Y-reject
            if (qy <= minY[i] || qy > maxY[i]) continue;

            // Compute intersection with precomputed slope
            double xIntersect = xs[i] + slopes[i] * (qy - ys[i]);

            if (qx < xIntersect)
                inside = !inside;
        }

        return inside;
    }


}
