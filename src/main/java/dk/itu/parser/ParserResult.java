package dk.itu.parser;

import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmRelation;
import dk.itu.models.OsmModels.OsmWay;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ParserResult {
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


}
