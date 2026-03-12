package dk.itu.Rendering;

import dk.itu.models.OsmNode;
import dk.itu.models.OsmWay;

import java.awt.*;
import java.awt.geom.Path2D;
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

        g.setColor(new Color(200,220,255));
        g.fillRect(-1000,-1000,5000,5000);

        drawLand(g);
        drawRoads(g);
    }

    private void drawRoads(Graphics2D g){

        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(0.02f));

        for(OsmWay road : roads){
            road.draw(g);
        }
    }

    private void drawLand(Graphics2D g){

        g.setColor(Color.RED);
        g.setStroke(new BasicStroke(0.02f));

        for(OsmWay coast : coastline){

            List<OsmNode> nodes = coast.getNodes();
            if(nodes == null || nodes.size() < 2) continue;

            Path2D path = new Path2D.Double();

            OsmNode first = nodes.get(0);
            path.moveTo(first.getLon(), -first.getLat());

            for(int i = 1; i < nodes.size(); i++){
                OsmNode n = nodes.get(i);
                path.lineTo(n.getLon(), -n.getLat());
            }

            g.draw(path);
        }
    }
}