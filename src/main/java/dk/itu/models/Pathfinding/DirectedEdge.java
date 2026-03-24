package dk.itu.models.Pathfinding;

import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmWay;

public class DirectedEdge{
    private final int tail;
    private final int head;
    private double weight;

    public DirectedEdge(int tail, int head, double weight){
        this.tail = tail;
        this.head = head;
        this.weight = weight;
    }

    public double weight(){
        return weight;
    }
    public int from(){
        return tail;
    }
    public int to(){
        return head;
    }
    public String toString(){
        return String.format("%d->%d %.2f", tail, head, weight);
    }
}
