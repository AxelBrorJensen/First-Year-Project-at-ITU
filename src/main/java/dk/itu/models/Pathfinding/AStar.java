package dk.itu.models.Pathfinding;
import dk.itu.models.OsmModels.OsmNode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.PriorityQueue;

import static java.util.Collections.reverse;

public class AStar {
    private EdgeWeightedDigraph g;
    private int source;
    private final double[] distTo;
    private DirectedEdge[] edgeTo;
    PriorityQueue<State> pq;
    private ArrayList<OsmNode> nodes;
    private double targetLat;
    private double targetLon;
    private double cosLat;
    private double maxSpeedKmh;
    public int expanded = 0;

    public static class State implements Comparable<State>{
        int v;
        double dist;
        double h;
        State(int v, double dist, double h) {
            this.v = v;
            this.dist = dist;
            this.h = h;
        }

        public int compareTo(State that){
            return Double.compare(this.dist + this.h, that.dist + that.h);
        }
    }

    public AStar(EdgeWeightedDigraph g, ArrayList<OsmNode> nodes, int source, int target, double maxSpeedKmh){
        int V = g.V();
        this.g = g;
        this.source = source;
        distTo = new double[V];
        edgeTo = new DirectedEdge[V];
        this.nodes = nodes;
        this.maxSpeedKmh = maxSpeedKmh;

        Arrays.fill(distTo, Double.POSITIVE_INFINITY);
        distTo[source] = 0;

        OsmNode targetNode = nodes.get(target);
        this.targetLat = targetNode.getLat();
        this.targetLon = targetNode.getLon();
        this.cosLat = Math.cos(Math.toRadians(targetLat));

        pq = new PriorityQueue<>();
        pq.add(new State(source, 0, heuristic(source, target)));

        while (!pq.isEmpty()){
            State s = pq.poll();
            int v = s.v;

            if (v == target) break; //early break if optimal path is found

            if (s.dist > distTo[v]) continue;
            expanded++;

            for (DirectedEdge e : g.adj(v)){
                relax(e, target);
            }
        }
    }

    private void relax(DirectedEdge e, int target){
        int v = e.from();
        int w = e.to();

        if (distTo[w] > distTo[v] + e.weight()){
            distTo[w] = distTo[v] + e.weight();
            edgeTo[w] = e;
            double h = heuristic(w, target); //straight line distance
            pq.add(new State(w, distTo[w], h));
        }
    }
    public boolean hasPathTo(int v){
        return distTo[v] < Double.POSITIVE_INFINITY;
    }
    public Iterable<DirectedEdge> pathTo(int v) {
        if (!hasPathTo(v)) return null;

        var path = new ArrayList<DirectedEdge>();
        for (DirectedEdge e = edgeTo[v]; e != null; e = edgeTo[e.from()]){
            path.add(e);
        }
        reverse(path);
        return path;
    }
    public double distTo(int v){
        return distTo[v];
    }

    private double heuristic(int v, int target){
        double degreelat = 111320.0;
        OsmNode a = nodes.get(v);
        double dlat = (a.getLat() - targetLat) * degreelat;
        double dlon = (a.getLon() - targetLon) * degreelat * cosLat;
        return Math.sqrt(dlat * dlat + dlon * dlon) / maxSpeedKmh;
    }

}
