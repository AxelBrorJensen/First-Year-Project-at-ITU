package dk.itu.models.Pathfinding;

import dk.itu.models.OsmModels.OsmNode;

import java.util.ArrayList;
import java.util.List;

public class Routefinder {
    private RoadNetwork rn;

    public Routefinder(RoadNetwork rn){
        this.rn = rn;
    }

    public List<OsmNode> findRoute (long startOsmId, long endOsmId){
        int s = rn.osmIdToIndex.get(startOsmId);
        int t = rn.osmIdToIndex.get(endOsmId);

        // Dijkstra or Astar

        //DijkstraSP sp = new DijkstraSP(rn.graph, s);
        AStar aStarPath = new AStar(rn.graph, rn.indexToNode, s, t, rn.maxSpeedKmh);

        //if (!sp.hasPathTo(t)) return null;

        if (!aStarPath.hasPathTo(t)) return null;
        List<OsmNode> route = new ArrayList<>();

        route.add(rn.indexToNode.get(s));
        for (DirectedEdge e : aStarPath.pathTo(t)){
            route.add(rn.indexToNode.get(e.to()));
        }

        return route;
    }
}
