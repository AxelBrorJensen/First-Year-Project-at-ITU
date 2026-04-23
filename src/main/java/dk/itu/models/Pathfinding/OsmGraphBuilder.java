package dk.itu.models.Pathfinding;

import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmWay;
import dk.itu.parser.OsmParser;
import dk.itu.parser.ParserResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class OsmGraphBuilder {
    ParserResult result;
    HashMap<Long, Integer> osmIdToIndex = new HashMap<>();
    ArrayList<OsmNode> indexToNode = new ArrayList<>();
    private EdgeWeightedDigraph graph;
    double totalLength = 0;
    double maxSpeedKmh = 1.0;

    public OsmGraphBuilder(ParserResult result){
        this.result = result;
    }

    public EdgeWeightedDigraph buildGraph(){
        //Extract nodes from parser result
        HashMap <Long, OsmNode> nodeMap = result.getOsmNodeMap();
        List<OsmWay> roads = result.getRoads();

        for(OsmWay way : roads){
            for (OsmNode node : way.getNodes()){
                if(!osmIdToIndex.containsKey(node.getId())){
                    if(node.submerged){
                        continue;
                    }
                    osmIdToIndex.put(node.getId(), indexToNode.size());
                    indexToNode.add(node);
                }
            }
        }

        int V = indexToNode.size();
        graph = new EdgeWeightedDigraph(V);

        //build edges from ways
        for (OsmWay way : roads){
            List<OsmNode> nodes = way.getNodes();

            for(int i = 0; i < nodes.size()-1; i++){
                OsmNode a = nodes.get(i);
                OsmNode b = nodes.get(i+1);
                if(a.submerged || b.submerged){ continue;}

                int v = osmIdToIndex.get(a.getId());
                int w = osmIdToIndex.get(b.getId());



                double dist = haversine(a.getLat(), a.getLon(), b.getLat(), b.getLon());
                totalLength += dist;

                String maxSpeed = way.getTags().get("maxspeed");
                String highway = way.getTags().get("highway");

                double speedKmh;
                if (maxSpeed != null) {
                    switch (maxSpeed) {
                        case "DK:urban": speedKmh = 50; break;
                        default: speedKmh = Double.parseDouble(maxSpeed); break;
                    }
                } else {
                    speedKmh = defaultSpeed(highway);
                }

                if (speedKmh > maxSpeedKmh) maxSpeedKmh = speedKmh;
                double weight = dist / speedKmh;

                String oneway = way.getTags().get("oneway");
                if ("-1".equals(oneway)) {
                    graph.addEdge(new DirectedEdge(w, v, weight));
                } else if ("yes".equals(oneway)) {
                    graph.addEdge(new DirectedEdge(v, w, weight));
                } else {
                    graph.addEdge(new DirectedEdge(v, w, weight));
                    graph.addEdge(new DirectedEdge(w, v, weight));
                }
            }
        }
        return graph;
    }
    public ArrayList<OsmNode> getIndexToNode(){
        return indexToNode;
    }
    public HashMap<Long, Integer> getOsmIdToIndex(){
        return osmIdToIndex;
    }

    //classic haversine formula
    private double haversine(double lat1, double lon1, double lat2, double lon2){
        double R = 6371000; //meters
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);

        double a = Math.sin(dLat/2)*Math.sin(dLat/2) + Math.sin(dLon/2)*Math.sin(dLon/2)*Math.cos(lat1)*Math.cos(lat2);

        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }
    public double getTotalLength(){
        return totalLength;
    }
    public double getMaxSpeedKmh(){
        return maxSpeedKmh;
    }

    private double defaultSpeed(String highway) {
        if (highway == null) return 50;
        switch (highway) {
            case "motorway":
            case "trunk":      return 130;
            case "primary":
            case "secondary":
            case "tertiary":
            case "unclassified": return 80;
            case "residential": return 50;
            case "living_street": return 15;
            case "service":
            case "track":      return 20;
            default:           return 50;
        }
    }

}
