package dk.itu;

import dk.itu.Rendering.HcRendering;
import dk.itu.models.HeightCurve.HeightCurve;
import dk.itu.models.HeightCurve.HeightCurveData;
import dk.itu.parser.HcParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.assertEquals;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)

public class GetCurveOnCoordTest {

    // Average case is when heightcurves height increases with how deep we travel
    @Test
    public void averageCaseTest(){
        HcParser hcParser = new HcParser("example.hc",null);
        HeightCurveData hcd = hcParser.parse();
        HcRendering hcRenderer = new HcRendering(hcd);

        HeightCurve c = hcRenderer.getCurveOnCoordinate(hcd.sea,1,1);
        assertEquals(300,c.getId());
        assertEquals(5.0,c.getHeight());
    }

    // Bad case test is when the heightcurve is a ditch.
    @Test
    public void badCaseTest(){
        HcParser hcParser = new HcParser("BadCaseTestHeightCurve.hc",null);
        HeightCurveData hcd = hcParser.parse();
        HcRendering hcRenderer = new HcRendering(hcd);

        HeightCurve c = hcRenderer.getCurveOnCoordinate(hcd.sea,1,1);
        assertEquals(200,c.getId());
        assertEquals(1,c.getHeight());
    }
}
