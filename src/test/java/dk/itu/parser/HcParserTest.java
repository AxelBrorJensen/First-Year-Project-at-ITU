package dk.itu.parser;

import dk.itu.models.HeightCurve.*;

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
        HcParser hcParser = new HcParser("example.hc");
        heightCurveData = hcParser.parse();
    }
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
}
