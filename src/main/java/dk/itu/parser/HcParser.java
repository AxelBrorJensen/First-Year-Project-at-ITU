package dk.itu.parser;

import dk.itu.Interfaces_Abstract.FileParser;
import dk.itu.models.Coordinate;
import dk.itu.models.HeightCurve;
import dk.itu.models.HeightCurveData;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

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

            // TODO: TEST IF LAT, LON & ID PARSING WORKS
            // TODO: ADD CHILDREN TO EVERY CURVE

            hcd = new HeightCurveData(minLat,minLon, maxLat, maxLon,sea,curves);

        } catch (IOException e) {
            System.out.println("Error reading file " + fileName);
        }
        return hcd;
    }
}
