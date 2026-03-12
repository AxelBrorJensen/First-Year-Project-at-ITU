package dk.itu.Rendering;

import dk.itu.models.OsmWay;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MapRenderer {

    private final List<OsmWay> roads = new ArrayList<>();
    private final List<OsmWay> water = new ArrayList<>();
    private final List<OsmWay> coastline = new ArrayList<>();

    public MapRenderer(Map<Long, OsmWay> ways) {
        for (OsmWay way : ways.values()) {
            Map<String,String> tags = way.getTags();

            if(tags.containsKey("highway")){
                roads.add(way);
            }
            else if("coastline".equals(tags.get("natural"))){
                coastline.add(way);
            }
            else if("water".equals(tags.get("natural"))){
                water.add(way);
            }
        }

        System.out.println("Roads: " + roads.size());
        System.out.println("coastline: " + coastline.size());
        System.out.println("Water: " + water.size());
    }

    public void draw(Graphics2D g) {
        drawWater(g);
        drawLand(g);
        drawRoads(g);
    }

    private void drawRoads(Graphics2D g) {
        g.setColor(Color.BLACK);
        for(OsmWay road : roads){
            road.draw(g, Color.BLACK, 1);
        }
    }
    private void drawWater(Graphics2D g){
        g.setColor(new Color(150,180,255));
        for(OsmWay w : water){
            w.draw(g, new Color(150,180,255), null);
        }
    }
    private void drawLand(Graphics2D g){
        g.setColor(new Color(230,230,210));
        for(OsmWay coast :  coastline){
            coast.draw(g, new Color(230,230,210), null);
        }
    }
}