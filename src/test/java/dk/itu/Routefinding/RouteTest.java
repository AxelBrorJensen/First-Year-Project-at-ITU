package dk.itu.Routefinding;

import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.Pathfinding.*;
import dk.itu.parser.OsmParser;
import dk.itu.parser.ParserResult;
import org.junit.Before;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.Assert.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.List;

public class RouteTest {
    @Test
    public void fiveHundredMeterTest() {
        OsmParser parser = new OsmParser("fiveHundredMeterTestFile.osm");
        parser.parse();
        ParserResult result = parser.getResult();
        double totalLength = 0.0;

        System.out.println("Nodes: " + result.getOsmNodeMap().size());
        System.out.println("Ways: " + result.getOsmWayMap().size());
        //build graph
        OsmGraphBuilder builder = new OsmGraphBuilder(result);
        EdgeWeightedDigraph graph = builder.buildGraph();

        RoadNetwork rn = new RoadNetwork();
        rn.graph = graph;
        rn.osmIdToIndex = builder.getOsmIdToIndex();
        rn.indexToNode = builder.getIndexToNode();

        Routefinder rf = new Routefinder(rn);

        int start = 1;
        int end = 2;

        List<OsmNode> route = rf.findRoute(start, end);

        if (route == null || route.isEmpty()){
            System.out.println("No route found");
        } else{
            System.out.println("Route found with " + route.size() + " nodes:");
            for (OsmNode n : route){
                System.out.println("Node ID: " + n.getId() + ". Coordinates: (" + n.getLat() + ", " + n.getLon() + ")");
            }

            System.out.println();
            totalLength = builder.getTotalLength();
            System.out.println("Route length: " + totalLength);
            System.out.println();
        }
        assertEquals(500, totalLength, 1);
    }


    @Test
    public void twoAlternatePathsTest() {
        OsmParser parser = new OsmParser("DijkstraTwoPaths.osm");
        parser.parse();
        ParserResult result = parser.getResult();
        double totalLength = 0.0;

        System.out.println("Nodes: " + result.getOsmNodeMap().size());
        System.out.println("Ways: " + result.getOsmWayMap().size());
        //build graph
        OsmGraphBuilder builder = new OsmGraphBuilder(result);
        EdgeWeightedDigraph graph = builder.buildGraph();

        RoadNetwork rn = new RoadNetwork();
        rn.graph = graph;
        rn.osmIdToIndex = builder.getOsmIdToIndex();
        rn.indexToNode = builder.getIndexToNode();

        Routefinder rf = new Routefinder(rn);

        int start = 1;
        int end = 4;

        List<OsmNode> route = rf.findRoute(start, end);

        if (route == null || route.isEmpty()){
            System.out.println("No route found");
        } else{
            System.out.println("Route found with " + route.size() + " nodes:");
            for (OsmNode n : route){
                System.out.println("Node ID: " + n.getId() + ". Coordinates: (" + n.getLat() + ", " + n.getLon() + ")");
            }

            System.out.println();

            for (int i = 0; i < route.size()-1; i++){
                OsmNode a = route.get(i);
                OsmNode b = route.get(i+1);

                totalLength += haversine(a.getLat(), a.getLon(), b.getLat(), b.getLon());
            }

            System.out.println("Route length: " + totalLength);
        }
        assertEquals(220, totalLength, 10);
    }

    @Test
    public void speedBeatsDistanceTest() {
        // Route from node 1 -> 4. Path A (1->2->4) is shorter in distance but slower (residential).
        // Path B (1->3->4) is longer but faster (primary, maxspeed=80).
        // Router should pick Path B via node 3.
        OsmParser parser = new OsmParser("routeWeightsTest.osm");
        parser.parse();
        ParserResult result = parser.getResult();

        OsmGraphBuilder builder = new OsmGraphBuilder(result);
        EdgeWeightedDigraph graph = builder.buildGraph();

        RoadNetwork rn = new RoadNetwork();
        rn.graph = graph;
        rn.osmIdToIndex = builder.getOsmIdToIndex();
        rn.indexToNode = builder.getIndexToNode();

        Routefinder rf = new Routefinder(rn);

        List<OsmNode> route = rf.findRoute(1, 4);

        assertNotNull(route);
        assertEquals(3, route.get(1).getId());
    }

    @Test
    public void oneWayChecking() {
        OsmParser parser = new OsmParser("routeWeightsTest.osm");
        parser.parse();
        ParserResult result = parser.getResult();

        OsmGraphBuilder builder = new OsmGraphBuilder(result);
        EdgeWeightedDigraph graph = builder.buildGraph();

        RoadNetwork rn = new RoadNetwork();
        rn.graph = graph;
        rn.osmIdToIndex = builder.getOsmIdToIndex();
        rn.indexToNode = builder.getIndexToNode();

        Routefinder rf = new Routefinder(rn);

        // oneway=yes: 5->6 allowed, 6->5 blocked
        assertNotNull(rf.findRoute(5, 6));
        assertNull(rf.findRoute(6, 5));

        // oneway=-1: 8->7 allowed, 7->8 blocked
        assertNotNull(rf.findRoute(8, 7));
        assertNull(rf.findRoute(7, 8));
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
}