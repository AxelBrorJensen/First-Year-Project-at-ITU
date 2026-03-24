package dk.itu.Rendering;

import dk.itu.SuperAffine;
import dk.itu.models.HeightCurve.*;
import java.util.Comparator;

import java.awt.*;


public class HcRendering {
    private final HeightCurveData data;
    private int waterLevel = 0;

    public HcRendering(HeightCurveData data) {
        this.data = data;
    }

    public void setWaterLevel(int level) {
        this.waterLevel = level;
    }

    public void draw(Graphics2D g, SuperAffine transform) {
        g.setTransform(transform);

        //Hav
        g.setColor(new Color(150, 200, 255));
        g.fillRect(-1000, -1000, 10000, 10000);

        double scale = transform.getScaleX();

        data.getCurves().stream()
                .sorted(Comparator.comparingDouble(HeightCurve::getHeight))
                .forEach(curve -> drawCurve(g, curve, scale));
    }

    private void drawCurve(Graphics2D g, HeightCurve curve, double scale) {

        //  SKIP hvis under vand
        if (curve.getHeight() < waterLevel) {
            return;
        }

        var coords = curve.getCoords();
        if (coords.size() < 3) return;

        java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double();

        Coordinate first = coords.get(0);
        path.moveTo(first.getLon(), first.getLat());

        for (int i = 1; i < coords.size(); i++) {
            Coordinate c = coords.get(i);
            path.lineTo(c.getLon(), c.getLat());
        }

        path.closePath();

        g.setColor(getColor(curve.getHeight()));
        g.fill(path);

        g.setColor(new Color(150, 200, 255, 0));
        g.setStroke(new BasicStroke((float)(0.0000000001 / scale)));
        g.draw(path);
    }

    private Color getColor(double height) {
        double maxHeight = 162.5;

        if (height < 0) {
            return new Color(64, 149, 223); // hav
        }

        // LOG = bedre kontrast i lave højder
        double t = Math.log(1 + height) / Math.log(1 + maxHeight);

        float hue = (float)(0.33 - t * 0.13);   // grøn → brun
        float saturation = (float)(0.9 - t * 0.6);
        float brightness = (float)(0.55 + t * 0.45);

        return Color.getHSBColor(hue, saturation, brightness);
    }
}