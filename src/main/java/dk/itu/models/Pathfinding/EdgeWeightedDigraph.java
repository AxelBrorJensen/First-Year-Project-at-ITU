package dk.itu.models.Pathfinding;

import java.util.ArrayList;

public class EdgeWeightedDigraph {
    private final int V; //number of vertices
    private int E; //number of edges
    private ArrayList<DirectedEdge>[] adj;

    public EdgeWeightedDigraph(int V){
        this.V = V;
        this.E = 0;
        adj = (ArrayList<DirectedEdge>[]) new ArrayList[V];
        for (int v = 0; v < V; v++){
            adj[v] = new ArrayList<DirectedEdge>();
        }
    }

    public void addEdge(DirectedEdge e){
        adj[e.from()].add(e);
        E++;
    }
    public Iterable<DirectedEdge> adj(int v){
        return adj[v];
    }
    public Iterable<DirectedEdge> edges(){
        ArrayList<DirectedEdge> list = new ArrayList<>();
        for (int v = 0; v < V; v++){
            for (DirectedEdge e : adj[v]){
                list.add(e);
            }
        }
        return list; //returnere alle edges
    }
    public int getEdges(){
        return E;
    }
    public int V(){
        return V;
    }
}
