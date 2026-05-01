package dk.itu.DataStructures;

import dk.itu.models.HeightCurve.BBox;
import dk.itu.models.HeightCurve.HasBBox;
import dk.itu.models.OsmModels.OsmWay;

public class RenderItem implements HasBBox {
    public final OsmWay way;
    public final Style style;
    public final double minZoom;
    private final BBox bbox;

    public RenderItem(OsmWay way, BBox bbox, Style style, double minZoom) {
        this.way = way;
        this.bbox = bbox;
        this.style = style;
        this.minZoom = minZoom;
    }

    @Override
    public BBox getBBox() {
        return bbox;
    }
}
