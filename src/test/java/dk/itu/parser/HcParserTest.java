package dk.itu.parser;

import dk.itu.models.HeightCurve.*;

import dk.itu.models.OsmModels.OsmNode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class HcParserTest {

    private static final double EPS = 1e-9;

    private HeightCurveData heightCurveData;

    @BeforeAll
    public void setUp() {
        HcParser hcParser = new HcParser("example.hc",null);
        heightCurveData = hcParser.parse();
    }

    // This first part tests if the parser, parses the data and adds it to the correct parameters.

    @Test
    public void notNullTest() {assertNotNull(heightCurveData);}

    @Test
    public void boundingBoxTest() {
        assertEquals(-90, heightCurveData.minLat, EPS);
        assertEquals(-180, heightCurveData.minLon, EPS);
        assertEquals(90, heightCurveData.maxLat, EPS);
        assertEquals(180, heightCurveData.maxLon, EPS);
    }

    @Test
    public void idMatchTest() {
        long idfirst = 100;
        long idlast = 310;

        List<HeightCurve> heightCurves = heightCurveData.curves;

        assertEquals(idfirst,heightCurves.getFirst().getId());
        assertEquals(idlast,heightCurves.getLast().getId());
    }

    @Test
    public void heightTest(){

        List<HeightCurve> heightCurves = heightCurveData.curves;

        assertEquals(0.0, heightCurves.get(0).getHeight(), EPS);
        assertEquals(0.0, heightCurves.get(1).getHeight(), EPS);
        assertEquals(2.5, heightCurves.get(2).getHeight(), EPS);
        assertEquals(5, heightCurves.get(4).getHeight(), EPS);
    }

    @Test
    public void latAndLonTest() {
        List<Coordinate> testcoords = new ArrayList<>();
        testcoords.add(new Coordinate(4.2, 0));
        testcoords.add(new Coordinate(2.2, 4.2));
        testcoords.add(new Coordinate(-2.2, 4.0));
        testcoords.add(new Coordinate(-4.2, 1.2));
        testcoords.add(new Coordinate(-4.0, -3.2));
        testcoords.add(new Coordinate(-1.2, -4.6));
        testcoords.add(new Coordinate(3.8, -3.6));
        testcoords.add(new Coordinate(4.2, 0));

        List<Coordinate> coords = heightCurveData.curves.getFirst().getCoords();

        for(int i = 0; i < testcoords.size(); i++) {
            assertEquals(testcoords.get(i).getLat(), coords.get(i).getLat(), EPS);
            assertEquals(testcoords.get(i).getLon(), coords.get(i).getLon(), EPS);
        }
    }

    // This next part will test wether each heightcurve has the correct children assigned

    @Test
    public void seaChildrenTest() {
        List<HeightCurve> seaChildren = heightCurveData.getSea().getChildren();
        HeightCurve coast = heightCurveData.curves.getFirst();
        assertEquals(2, seaChildren.size());
        assertEquals(coast.getId(), seaChildren.getFirst().getId());
    }

    @Test
    public void ChildrenTest() {
        List<HeightCurve> curves = heightCurveData.curves;
        // Debugging hints
        for(HeightCurve curve : curves) {
            System.out.println(curve +" - " + curve.getHeight());
            for(HeightCurve child : curve.getChildren()) {
                System.out.println(child.getHeight());
            }
        }
        HeightCurve h1 = heightCurveData.curves.get(2);
        List<HeightCurve> h1_children = h1.getChildren();
        HeightCurve c1 = h1_children.get(0);
        HeightCurve c2 = h1_children.get(1);
        assertEquals(curves.get(4).getId(), c1.getId());
        assertEquals(curves.get(5).getId(), c2.getId());
        assertEquals(2, h1_children.size());
    }
    @Test
    public void HeightChildrenTest() {
        HcParser hcParser = new HcParser("BadCaseTestHeightCurve.hc",null);
        HeightCurveData hcd = hcParser.parse();
        List<HeightCurve> curves = hcd.curves;
        // Debugging hints
        for(HeightCurve curve : curves) {
            System.out.println(curve +" - " + curve.getHeight());
            for(HeightCurve child : curve.getChildren()) {
                System.out.println(child.getHeight());
            }
        }
    }

    @Test
    public void CurvesAreClosedTest() {
        HcParser hcParser = new HcParser("bornholm/bornholm.hc",null);
        HeightCurveData hcd = hcParser.parse();
        List<HeightCurve> curves = hcd.curves;
        boolean isClosed = true;
        for(HeightCurve curve : curves) {
            if(!curve.isClosed()) {
                isClosed = false;
            }
        }
        assertTrue(isClosed);
    }

    @Test
    public void NodeRefMatchTest() {
        OsmParser osmParser = new OsmParser("tuna/tuna.osm");
        osmParser.parse();
        ParserResult parserResult = osmParser.getResult();
        HcParser hcParser_tuna = new HcParser("tuna/tuna.hc",parserResult.getOsmNodeMap());
        HeightCurveData heightCurveData_tuna = hcParser_tuna.parse();

        int lists = 0;
        int refs = 0;

        if(heightCurveData_tuna.boundingBoxCurve.getNodeReferences()!=null) {lists++;}

        for(OsmNode node : heightCurveData_tuna.boundingBoxCurve.getNodeReferences()) {
            if(node == null) break;
            refs++;
        }

        boolean hasMatchingId=true;

        for(HeightCurve heightCurve : heightCurveData_tuna.curves) {
            List<OsmNode> nodes = heightCurve.getNodeReferences();


            if(!nodes.isEmpty()){
                for(OsmNode node : nodes) {
                    if(node == null) break;
                    refs++;
                    long id = node.getId();
                    if(!parserResult.getOsmNodeMap().containsKey(id)) {
                        hasMatchingId = false;
                    }
                }
                lists++;
            }
        }
        assertTrue(hasMatchingId);
        assertEquals(1733,refs);
        assertEquals(28,lists);
    }

    @Test
    public void depressionTest() {
        HcParser hcParser = new HcParser("depressionExample.hc", null);
        HeightCurveData hcd = hcParser.parse();
        List<HeightCurve> curves = hcd.curves;

        HeightCurve hill = curves.get(2); //should have 300 and 310 as children. Not 320
        System.out.println("Hill ID: " + hill.getId());
        for (HeightCurve child : hill.getChildren()){
            System.out.println("Child ID: " + child.getId());
        }
        HeightCurve firstDepression = curves.get(5); //this should have a child. 320
        System.out.println();
        System.out.println("First depression with with ID: " + firstDepression.getId() + " and children:");
        for (HeightCurve depressionChild : firstDepression.getChildren()){
            System.out.println(depressionChild.getId());
        }
    }

}
