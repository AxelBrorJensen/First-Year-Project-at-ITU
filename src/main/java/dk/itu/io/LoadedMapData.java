package dk.itu.io;

import dk.itu.models.HeightCurve.HeightCurveData;
import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmRelation;
import dk.itu.models.OsmModels.OsmWay;
import dk.itu.parser.ParserResult;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

public class LoadedMapData implements Serializable {
    private static final long serialVersionUID = 1L;

    private final ParserResult parserResult;
    private final HashMap<Long, OsmNode> osmNodeMap;
    private final HashMap<Long, OsmWay> osmWayMap;
    private final HashMap<Long, OsmRelation> osmRelationMap;
    private final List<Double> boundingBox;
    private final HeightCurveData heightCurveData;

    public LoadedMapData(
            ParserResult parserResult,
            HashMap<Long, OsmNode> osmNodeMap,
            HashMap<Long, OsmWay> osmWayMap,
            HashMap<Long, OsmRelation> osmRelationMap,
            List<Double> boundingBox,
            HeightCurveData heightCurveData
    ) {
        this.parserResult = parserResult;
        this.osmNodeMap = osmNodeMap;
        this.osmWayMap = osmWayMap;
        this.osmRelationMap = osmRelationMap;
        this.boundingBox = boundingBox;
        this.heightCurveData = heightCurveData;
    }

    public ParserResult getParserResult() {
        return parserResult;
    }

    public HashMap<Long, OsmNode> getOsmNodeMap() {
        return osmNodeMap;
    }

    public HashMap<Long, OsmWay> getOsmWayMap() {
        return osmWayMap;
    }

    public HashMap<Long, OsmRelation> getOsmRelationMap() {
        return osmRelationMap;
    }

    public List<Double> getBoundingBox() {
        return boundingBox;
    }

    public HeightCurveData getHeightCurveData() {
        return heightCurveData;
    }
}
