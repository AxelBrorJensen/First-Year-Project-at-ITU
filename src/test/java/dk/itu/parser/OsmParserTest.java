package dk.itu.parser;
import org.junit.jupiter.api.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class OsmParserTest{

    @Test
    void testParseSmallOsmFile(){
        //String path = getClass().getResource("data/test-small.osm").getPath();
        OsmParser parser = new OsmParser("/test-small.osm");

        //parses without throwing exceptions
        assertDoesNotThrow(parser::parse);

        //now validating our results
        ParserResult result = parser.getResult();

        assertNotNull(result);
        assertEquals(2, result.getNodes().size());
        assertEquals(1, result.getWays().size());

        var way = result.getWays().get(0);
        assertEquals(10, way.getId());
        assertEquals("residential", way.getTags().get("highway"));

        //hej
    }
}
