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
            while((line = br.readLine()) != null){
                double minLat=0; double maxLat=0; double minLon=0; double maxLon=0;
                if(line.startsWith("<bounds")){
                    minLat = getAttributeDouble(line, "minLat");
                    maxLat = getAttributeDouble(line, "maxLat");
                    minLon = getAttributeDouble(line, "minLon");
                    maxLon = getAttributeDouble(line, "maxLon");
                }

                HeightCurve sea = new HeightCurve(0,-1,new ArrayList<Coordinate>());

                List<HeightCurve> curves = new ArrayList<>();

                hcd = new HeightCurveData(minLat,minLon, maxLat, maxLon,sea,curves);
            }
        } catch (IOException e) {
            System.out.println("Error reading file " + fileName);
        }
        return hcd;
    }
}
