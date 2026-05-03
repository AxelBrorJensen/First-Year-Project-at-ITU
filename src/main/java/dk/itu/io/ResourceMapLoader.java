package dk.itu.io;

import java.util.HashMap;
import java.util.List;

import dk.itu.models.HeightCurve.HeightCurveData;
import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmRelation;
import dk.itu.parser.*;


public class ResourceMapLoader implements MapDataLoader {
    private final String mapname;

    public ResourceMapLoader(String mapname) {
        this.mapname = mapname;
    }

    @Override
    public LoadedMapData load(){
        String osmpath = mapname + "/" + mapname + ".osm";
        String hcpath = mapname + "/" + mapname + ".hc";

        OsmParser osmParser = new OsmParser(osmpath);
        osmParser.parse();

        ParserResult results = osmParser.getResult();

        List<OsmNode> roadNodes = results.getRoadNodes();
        System.out.println("Found " + roadNodes.size() + " road nodes");

        HcParser hcParser = new HcParser(hcpath, osmParser.getOsmNodeMap());

        hcParser.setRoadNodes(roadNodes);
        HeightCurveData heightCurveData = hcParser.parse();

        ParserResult parserResult = osmParser.getResult();

        return new LoadedMapData(parserResult,
                osmParser.getOsmNodeMap(),
                osmParser.getOsmWayMap(),
                osmParser.getOsmRelationMap(),
                osmParser.getBoundingBox(),
                heightCurveData);

    }
}
