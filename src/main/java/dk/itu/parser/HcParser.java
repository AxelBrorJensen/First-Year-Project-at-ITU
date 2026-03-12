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
            double minLat=0; double maxLat=0; double minLon=0; double maxLon=0;

            List<HeightCurve> curves = new ArrayList<>();

            // Empty sea heightcurve
            HeightCurve sea = new HeightCurve(0,-1,new ArrayList<Coordinate>());

            // adds all heightcurves to curves list
            while((line = br.readLine()) != null){

                if(line.startsWith("<id")){
                    long id = getAttributeLong(line, "id");

                    // add bounds if id < 0
                    // else parse id, height and coordinates
                    if(id<0){
                        minLat = getAttributeDouble(line, "minLat");
                        maxLat = getAttributeDouble(line, "maxLat");
                        minLon = getAttributeDouble(line, "minLon");
                        maxLon = getAttributeDouble(line, "maxLon");
                    } else {
                        double height = getAttributeDouble(line, "height");

                        List<Coordinate> coordinates = new ArrayList<>();

                        //add coordinates
                        while ((line = br.readLine()) != null && line.startsWith("<coords")) {
                            double lat = getAttributeDouble(line, "lat");
                            double lon = getAttributeDouble(line, "lon");
                            coordinates.add(new Coordinate(lat,lon));
                        }

                        HeightCurve hc = new HeightCurve(id,height,coordinates);

                        curves.add(hc);
                    }
                }
            }
            // Iterate over curves
            for(HeightCurve curve : curves){
                //representative point
                if(curve.getChildren().isEmpty()) continue;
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
                // If curve doesnt have any possible parent, then sea is its parent
                Objects.requireNonNullElse(best, sea).getChildren().add(curve);
            }

            // TODO: TEST IF LAT, LON & ID PARSING WORKS
            // TODO: TEST CHILDREN, and if children gets added properly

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
