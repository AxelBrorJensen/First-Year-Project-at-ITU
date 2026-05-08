package dk.itu.io;

import java.util.HashMap;

import dk.itu.models.HeightCurve.HeightCurveData;
import dk.itu.models.OsmModels.OsmRelation;
import dk.itu.parser.*;


public class ResourceMapLoader implements MapDataLoader {
    private final String mapname;

    public ResourceMapLoader(String mapname) {
        this.mapname = mapname;
    }

    @Override
    public LoadedMapData load(){
        String base = mapname + "/" + mapname;

        String osmpath = fileExists(base + ".osm")
                ? base + ".osm"
                : base + ".osm.zip";

        String hcpath = fileExists(base + ".osm")
                ? base + ".hc"
                : base + ".hc.zip";

        OsmParser osmParser = new OsmParser(osmpath);
        osmParser.parse();

        HcParser hcParser = new HcParser(hcpath, osmParser.getOsmNodeMap());
        HeightCurveData heightCurveData = hcParser.parse();

        ParserResult parserResult = osmParser.getResult();

        return new LoadedMapData(parserResult,
                osmParser.getOsmNodeMap(),
                osmParser.getOsmWayMap(),
                osmParser.getOsmRelationMap(),
                osmParser.getBoundingBox(),
                heightCurveData);

    }
    private boolean fileExists(String path) {
        return getClass().getResource("/data/" + path) != null;
    }
}
