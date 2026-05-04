package dk.itu.Rendering;

import dk.itu.SuperAffine;
import dk.itu.models.HeightCurve.*;

import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Comparator;
import static dk.itu.App.LON_SCALE;

import java.awt.*;
import java.util.Objects;


public class HcRendering {
    private final HeightCurveData data;
    private final HeightCurve sea;
    private double sealevel;

    private BBox viewBbox;
    private ArrayList<HeightCurve> viewCurves = new ArrayList<>();

    private final ArrayList<HeightCurve> sortedViewCurves = new ArrayList<>();

    private boolean shouldSort = true;


    public HcRendering(HeightCurveData data) {
        this.data = data;
        this.sea = data.sea;
    }

    public void drawContours(Graphics2D g,SuperAffine transform) {
        g.setTransform(transform);

        double scale = transform.getScaleX();

        for(HeightCurve curve : getSortedCurves()){
            drawCurveContour(g, curve, scale);
        }
    }

    public void drawCurves(Graphics2D g, SuperAffine transform) {
        g.setTransform(transform);

        double scale = transform.getScaleX();

        for(HeightCurve curve : getSortedCurves()) {
            drawCurve(g, curve, scale);
        }
    }

    private void drawCurve(Graphics2D g, HeightCurve curve, double scale) {
        //  SKIP hvis under vand
        if (curve.isSubmerged()) {return;}

        Path2D.Double path;
        // Laver en ny path hvis den ikke har en
        if(curve.path == null) {
            path = new Path2D.Double();
            getRegionPath(curve, path);
            curve.setPath(path);
        } else {
            path = curve.getPath();
        }

        g.setColor(getColor(curve.getHeight()));
        g.fill(path);

        g.setColor(new Color(150, 200, 255, 0));
        g.setStroke(new BasicStroke((float)(0.0000000001 / scale)));
        g.draw(path);
    }

    private void drawCurveContour(Graphics2D g, HeightCurve curve, double scale) {
        // skip vand
        if(curve.isSubmerged()) {return;}

        Path2D.Double path;
        // Laver en ny path hvis den ikke har en
        if(curve.path == null) {
            path = new Path2D.Double();
            getRegionPath(curve, path);
            curve.setPath(path);
        } else {
            path = curve.getPath();
        }

        g.setColor(getContourColor(curve.getHeight()));

        // Dashed line
        float width = (float)(0.25 / scale);
        float dash = (float)(10.0 / scale);
        float[] dash1 = {dash};
        BasicStroke dashed_stroke = new BasicStroke(
                width,
                BasicStroke.CAP_SQUARE,
                BasicStroke.JOIN_BEVEL,
                10.0f,
                dash1,
                0.0f
                );

        //Normal line
        BasicStroke normal_stroke = new BasicStroke(width);

        g.setStroke(normal_stroke);
        g.draw(path);
    }

    public void drawFloodedAreas(Graphics2D g, SuperAffine transform) {
        g.setTransform(transform);

        if(sea.isSubmerged()) fillAsWater(g, sea);

        for (HeightCurve curve : viewCurves) {
            if (curve.isSubmerged()) {
                fillAsWater(g, curve);
            }
        }
    }

    public void applySeaLevel(){
        data.getSea().resetSubmerged();
        data.getSea().submerge(sealevel);
    }

    public void setSeaLevel(double level) {
        this.sealevel = level;
        applySeaLevel();
    }

    private void fillAsWater(Graphics2D g, HeightCurve curve) {
        Path2D.Double path;
        if(curve.filledPath == null) {
            path = new Path2D.Double(Path2D.WIND_EVEN_ODD);
            buildFillRegion(curve, path);
            curve.setFilledPath(path);
        } else {
            path = curve.getFilledPath();
        }

        g.setColor(new Color(70,130,200,180));
        g.fill(path);
    }

    private void buildFillRegion(HeightCurve curve, Path2D.Double path) {
        if(curve.getCoords().size()<3){return;}

        //Parent
        getRegionPath(curve,path);

        for(HeightCurve child : curve.getChildren()){
            getRegionPath(child,path);
        }
    }

    private void getRegionPath(HeightCurve curve, Path2D.Double path) {
        var coords = curve.getCoords();

        if (coords.size() < 3) return;

        Coordinate first = coords.getFirst();

        path.moveTo(first.getLon() * LON_SCALE, first.getLat());

        for (int i = 1; i < coords.size(); i++) {
            Coordinate c = coords.get(i);
            path.lineTo(c.getLon() * LON_SCALE, c.getLat());
        }
        path.closePath();
    }

    private Color getColor(double height) {
        double maxHeight = 162.5;

        // Dynamic color based on the current sealevel.
        height = height - sealevel;

        if (height < 0) {
            return new Color(64, 149, 223); // hav
        }

        // LOG = bedre kontrast i lave højder
        double t = Math.log(1 + height) / Math.log(1 + maxHeight);

        float hue = (float)(0.25 - t * 0.13);   // grøn → brun
        float saturation = (float)(0.65 - t * 0.3);
        float brightness = (float)(0.4 + t * 0.5);

        return Color.getHSBColor(hue, saturation, brightness);
    }

    private Color getContourColor(double height) {
        double maxHeight = 162.5;
        if (height < 0) {
            return new Color(150, 200, 255);
        }

        double t = Math.log(1 + height) / Math.log(1 + maxHeight);

        float hue = (float)(0.33 - t * 0.25);
        float saturation = (float)(0.7 - t * 0.2);
        float brightness = (float)(0.45 + t * 0.25);

        return Color.getHSBColor(hue,saturation,brightness);
    }

    // For finding heightcurve at mouse location
    public HeightCurve getCurveOnCoordinate(HeightCurve curve,double lon,double lat) {

        //Return if not in root
        FastPolygon fp = new FastPolygon(curve.getCoords());
        if(!fp.pointInPolygon(lon,lat,fp)){
            return null;
        }

        // Checks if lon and lat is in any child polygon.
        for(HeightCurve child: curve.getChildren()){

            FastPolygon childpoly = new FastPolygon(child.getCoords());

            // Skips if not in polygon
            if(childpoly.pointInPolygon(lon,lat,childpoly)){

                // recursive find of the deepest child at coordinate
                HeightCurve deepest = getCurveOnCoordinate(child,lon,lat);

                return Objects.requireNonNullElse(deepest, child);
            }
        }
        return curve;
    }
    public void setViewBbox(BBox bbox) {
        this.viewBbox = bbox;
        updateViewCurves();
    }
    public void updateViewCurves() {
        viewCurves.clear();
        if(viewBbox == null)  return;
        for(HeightCurve curve : data.sea.getChildren()){
            addVisible(curve);
        }
        shouldSort = true;
    }
    public void addVisible(HeightCurve curve) {
        if(!curve.getBBox().intersects(viewBbox)) return;
        viewCurves.add(curve);
        for(HeightCurve child : curve.getChildren()){
            addVisible(child);
        }
    }
    private ArrayList<HeightCurve> getSortedCurves(){
        if(shouldSort){
            sortedViewCurves.clear();
            sortedViewCurves.addAll(viewCurves);
            sortedViewCurves.sort(Comparator.comparingDouble(HeightCurve::getHeight));
            shouldSort = false;
        }
        return sortedViewCurves;
    }
}