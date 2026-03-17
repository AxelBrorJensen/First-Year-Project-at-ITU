package dk.itu.parser;

import dk.itu.Interfaces_Abstract.FileParser;
import dk.itu.models.HeightCurve.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

                            if (id < 0) {
                                if (lat < minLat) minLat = lat;
                                if (lat > maxLat) maxLat = lat;
                                if (lon < minLon) minLon = lon;
                                if (lon > maxLon) maxLon = lon;
                            } else {
                                coords.add(new Coordinate(lat, lon));
                            }
                        }
                        // ignore all other tags like <nd ref="..."/>
                    }

                    // Only store normal curves
                    if (id >= 0) {
                        curves.add(new HeightCurve(id, height, coords));
                    }
                }
            }
            // Iterate over curves
            for(HeightCurve curve : curves){
                //representative point
                if(curve.getCoords().isEmpty()) continue;
                Coordinate point = curve.getCoords().getFirst();

                // Bestparent
                HeightCurve best = null;

                //iterate over curves again. O(n^2), primitive solution
                for(HeightCurve hc : curves){
                    //Skip same curve
                    if(hc==curve) continue;

                    if(pointInPolygon(point, hc.getCoords())){
                        //Choose smallest parent
                        if(best == null||hc.getHeight()<best.getHeight()){
                            best = hc;
                        }
                    }

                }
                // If curve doesn't have any possible parent, then sea is its parent
                Objects.requireNonNullElse(best, sea).getChildren().add(curve);
            }

            // TODO: TEST CHILDREN, and if children gets added properly
            // TODO: ADD Node references to point to OsmNode objects

            hcd = new HeightCurveData(minLat,minLon, maxLat, maxLon,sea,curves);

        } catch (IOException e) {
            System.out.println("Error reading file " + fileName);
        }
        return hcd;
    }

    private boolean pointInPolygon(Coordinate coordinate, List<Coordinate> poly){
        if (poly == null || poly.size() < 3) return false;
        // The coordinates of the point
        double qx = coordinate.getLat();
        double qy = coordinate.getLon();

        boolean inside = false;

        int n = poly.size();

        // For loop. j is 1 ahead of i.
        for(int i = 0, j = n-1; i<n;j=i++){
            double ax = poly.get(i).getLat();
            double ay = poly.get(i).getLon();

            double bx = poly.get(j).getLat();
            double by = poly.get(j).getLon();

            // YIntersect
            if(qy<ay != qy<by){
                double xIntersect = ax + (qy - ay) * (bx - ax) / (by - ay);

                if(qx<xIntersect){
                    // Inside flicker
                    inside = !inside;
                }
            }

        }
        return inside;
    }
}
