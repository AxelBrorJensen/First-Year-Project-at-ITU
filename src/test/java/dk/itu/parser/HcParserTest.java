package dk.itu.parser;

import dk.itu.models.HeightCurve.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.ArrayList;
import java.util.Currency;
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
    public void latAndLonTest() {
        long idfirst = 100;
    }
}
