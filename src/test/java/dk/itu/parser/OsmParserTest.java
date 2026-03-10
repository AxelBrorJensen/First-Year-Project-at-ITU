package dk.itu.parser;
import org.junit.jupiter.api.Test;

public class OsmParserTest{
    @Test
    void testParse(){
        OsmParser parser = new OsmParser("tuna/tuna.osm");
        parser.parse();
    }
}
