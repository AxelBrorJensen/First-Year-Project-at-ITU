package dk.itu.parser;

import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmRelation;
import dk.itu.models.OsmModels.OsmWay;

import java.util.ArrayList;
import java.util.List;

public class ParserResult {
    private List<OsmNode> nodes = new ArrayList<>();
    private List<OsmWay> ways = new ArrayList<>();
    private List<OsmRelation> relations = new ArrayList<>();

    public List<OsmNode> getNodes() {return nodes;}
    public List<OsmWay> getWays() {return ways;}
    public List<OsmRelation> getRelations() {return relations;}


    public void addNode(OsmNode n)        { nodes.add(n); }
    public void addWay(OsmWay w)          { ways.add(w); }
    public void addRelation(OsmRelation r){ relations.add(r); }


}
