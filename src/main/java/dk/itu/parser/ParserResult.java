package dk.itu.parser;

import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmRelation;
import dk.itu.models.OsmModels.OsmWay;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ParserResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<OsmNode> nodes = new ArrayList<>();
    private List<OsmWay> ways = new ArrayList<>();
    private List<OsmRelation> relations = new ArrayList<>();
    private HashMap<Long, OsmNode> osmNodeMap = new HashMap<>();
    private HashMap<Long, OsmWay> osmWayMap = new HashMap<>();


    public List<OsmNode> getNodes() {return nodes;}
    public List<OsmWay> getWays() {return ways;}
    public List<OsmRelation> getRelations() {return relations;}
    public HashMap<Long, OsmNode> getOsmNodeMap() {return osmNodeMap;}
    public HashMap<Long, OsmWay> getOsmWayMap() {return osmWayMap;}

    public void addNode(OsmNode n)        {
        nodes.add(n);
        osmNodeMap.put(n.getId(), n);
    }
    public void addWay(OsmWay w)          {
        ways.add(w);
        osmWayMap.put(w.getId(), w);
    }
    public void addRelation(OsmRelation r){ relations.add(r); }

    public List<OsmWay> getRoads(){
        List<OsmWay> roads = new ArrayList<>();
        for(OsmWay way : ways){
            Map<String, String> tags = way.getTags();
            if (tags != null && tags.containsKey("highway")) {
                String highway = tags.get("highway");

                if ("construction".equals(highway) ||
                        "proposed".equals(highway) ||
                        "track".equals(highway) ||
                        "path".equals(highway) ||
                        "footway".equals(highway)) {
                    continue;
                }

                roads.add(way);
            }
        }
        return roads;
    }
    public List<OsmNode> getRoadNodes(){
        List<OsmNode> roadNodes = new ArrayList<>();
        for(OsmWay way : getRoads()){
            roadNodes.addAll(way.getNodes());
        }
        return roadNodes;
    }
}
