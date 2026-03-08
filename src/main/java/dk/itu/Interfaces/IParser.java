package dk.itu.Interfaces;

import java.util.HashMap;
import java.util.List;

import dk.itu.models.OsmNode;
import dk.itu.models.OsmRelation;
import dk.itu.models.OsmWay;

public interface IParser {

    void parse();

    HashMap<Long, OsmNode> getOsmNodeMap();

    HashMap<Long, OsmWay> getOsmWayMap();

    HashMap<Long, OsmRelation> getOsmRelationMap();

    List<Double> getBoundingBox();
}
