package dk.itu.models.Pathfinding;

import dk.itu.models.OsmModels.OsmNode;

import java.util.ArrayList;
import java.util.HashMap;

public class RoadNetwork {
    public EdgeWeightedDigraph graph;
    HashMap<Long, Integer> osmIdToIndex;
    ArrayList<OsmNode> indexToNode;

    public RoadNetwork(int nodeCount){
        graph = new EdgeWeightedDigraph(nodeCount);
        osmIdToIndex = new HashMap<>();
        indexToNode = new ArrayList<>(nodeCount);
    }


}
