package dk.itu.models.Pathfinding;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.PriorityQueue;

import static java.util.Collections.reverse;

public class DijkstraSP {
    private EdgeWeightedDigraph g;
    private int source;
    private final double[] distTo;
    private DirectedEdge[] edgeTo;
    PriorityQueue<State> pq;
    public int expanded = 0;

    public static class State implements Comparable<State>{
        int v;
        double dist;
        State(int v, double dist) { this.v = v; this.dist = dist; }
        public int compareTo(State that){
            return Double.compare(this.dist, that.dist);
        }
    }

    public DijkstraSP(EdgeWeightedDigraph g, int source, int target){
        int V = g.V();
        this.g = g;
        this.source = source;
        distTo = new double[V];
        edgeTo = new DirectedEdge[V];

        Arrays.fill(distTo, Double.POSITIVE_INFINITY);
        distTo[source] = 0;

        pq = new PriorityQueue<>();
        pq.add(new State(source, 0));

        while (!pq.isEmpty()){
            State s = pq.poll();
            int v = s.v;

            if (v == target) break;

            if (s.dist > distTo[v]) continue;

            expanded++;
            for (DirectedEdge e : g.adj(v)){
                relax(e);
            }
        }
    }

    private void relax(DirectedEdge e){
        int v = e.from();
        int w = e.to();

        if (distTo[w] > distTo[v] + e.weight()){
            distTo[w] = distTo[v] + e.weight();
            edgeTo[w] = e;
            pq.add(new State(w, distTo[w]));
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

}
