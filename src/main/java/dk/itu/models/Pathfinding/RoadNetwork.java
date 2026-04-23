package dk.itu.models.Pathfinding;

import dk.itu.models.OsmModels.OsmNode;

import java.util.ArrayList;
import java.util.HashMap;

public class RoadNetwork {
    public EdgeWeightedDigraph graph;
    public HashMap<Long, Integer> osmIdToIndex;
    public ArrayList<OsmNode> indexToNode;
    public double maxSpeedKmh = 130.0;
}
