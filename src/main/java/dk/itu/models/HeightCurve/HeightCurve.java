package dk.itu.models.HeightCurve;

import dk.itu.models.OsmModels.OsmNode;

import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

public class HeightCurve implements HasBBox {
    // heightcurve class, Logic of when things are submerged
    long id;
    double height;
    List<Coordinate> coords;
    List<HeightCurve> children;
    boolean submerged;
    private final BBox bbox;
    public FastPolygon fastPoly;

    public Path2D.Double path;
    public Path2D.Double filledPath;

    private List<OsmNode> nodeReferences;

    public HeightCurve() {
        this(0L, 0.0, new ArrayList<>(), new ArrayList<>());
    }

    public HeightCurve(long id, double height, List<Coordinate> coords) {
        this(id, height, coords, new ArrayList<>());
    }

    public HeightCurve(long id, double height, List<Coordinate> coords, List<HeightCurve> children) {
        this.id = id;
        this.height = height;
        this.coords = coords != null ? coords : new ArrayList<>();
        this.children = children != null ? children : new ArrayList<>();
        this.submerged = false;
        this.bbox = BBox.compute(this.coords);
        this.fastPoly = new FastPolygon(this.coords);
        this.nodeReferences = new ArrayList<>();
    }

    public void addNodes(List<OsmNode> nodes) {
        nodeReferences=nodes;
    }

    public void addChild(HeightCurve child) {
        this.children.add(child);
    }

    public long getId() {
        return id;
    }

    public double getHeight() {
        return height;
    }

    public List<Coordinate> getCoords() {
        return coords;
    }

    public List<HeightCurve> getChildren() {
        return children;
    }

    public boolean isSubmerged() {
        return submerged;
    }

    public boolean isClosed(){
        Coordinate a = coords.getFirst();
        Coordinate b = coords.getLast();
        return (a.getLat() == b.getLat()) && (a.getLon() == b.getLon());
    }

    public void resetSubmerged() {
        this.submerged = false;
        for (HeightCurve child : this.children) {
            child.resetSubmerged();
        }
        for(OsmNode node : this.nodeReferences){
            node.submerged = false;
        }
    }

    public void submerge(double seaLevel) {
        if(this.height < seaLevel) {
            this.submerged = true;
        }

        if(this.submerged) {
            for(HeightCurve child : this.children) {
                child.submerge(seaLevel);
            }
            for(OsmNode node : this.nodeReferences) {
                node.submerged = true;
            }
        }
    }

    public List<OsmNode> getNodeReferences() {return this.nodeReferences; }

    public void setPath(Path2D.Double path) {
        this.path = path;
    }

    public Path2D.Double getPath(){
        return this.path;
    }

    public void setFilledPath(Path2D.Double filledPath) {
        this.filledPath = filledPath;
    }

    public Path2D.Double getFilledPath(){
        return this.filledPath;
    }

    public void setNodeReferences(List<OsmNode> nodeReferences) {
        this.nodeReferences = nodeReferences;
    }

    @Override
    public BBox getBBox(){
        return bbox;
    }
}
