package dk.itu.Test;

import dk.itu.Rendering.HcRendering;
import dk.itu.SuperAffine;
import dk.itu.models.HeightCurve.*;
import dk.itu.parser.HcParser;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferStrategy;

public class HcTestMap extends Canvas implements Runnable {

    private HeightCurveData data;
    private HcRendering renderer;
    private SuperAffine transform = new SuperAffine();

    // Zoom + Pan state
    private double scale;
    private double offsetX = 0;
    private double offsetY = 0;

    private int lastMouseX;
    private int lastMouseY;

    public HcTestMap() {
        HcParser parser = new HcParser("bornholm/bornholm.hc");
        this.data = parser.parse();
        this.renderer = new HcRendering(this.data);

        setupMouseControls();
    }

    private void setupMouseControls() {
        // Pan (drag)
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - lastMouseX;
                int dy = e.getY() - lastMouseY;

                offsetX += dx / scale;
                offsetY -= dy / scale;

                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
        });

        // Zoom (scroll + zoom omkring mus)
        addMouseWheelListener(e -> {
            double zoomFactor = 1.005;

            double mouseX = e.getX();
            double mouseY = e.getY();

            Point2D before = transform.inverseTransform(mouseX, mouseY);

            if (e.getWheelRotation() < 0) {
                scale *= zoomFactor;
            } else {
                scale /= zoomFactor;
            }

            Point2D after = transform.inverseTransform(mouseX, mouseY);

            offsetX += before.getX() - after.getX();
            offsetY += before.getY() - after.getY();
        });
    }

    public void run() {
        while (true) {
            render();
        }
    }

    public void render() {
        BufferStrategy bs = getBufferStrategy();
        if (bs == null) {
            createBufferStrategy(2);
            return;
        }

        Graphics2D g = (Graphics2D) bs.getDrawGraphics();

        // Baggrund
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());

        int width = getWidth();
        int height = getHeight();

        double minLat = data.getMinLat();
        double maxLat = data.getMaxLat();
        double minLon = data.getMinLon();
        double maxLon = data.getMaxLon();

        double centerLon = (minLon + maxLon) / 2.0;
        double centerLat = (minLat + maxLat) / 2.0;

        // Init scale én gang
        if (scale == 0) {
            double scaleX = (double) width / (maxLon - minLon);
            double scaleY = (double) height / (maxLat - minLat);
            scale = Math.min(scaleX, scaleY) * 0.9;
        }

        // Transform
        transform.setToIdentity();

        // 1. skærm center
        transform.translate(width / 2.0, height / 2.0);

        // 2. zoom + flip Y
        transform.scale(scale, -scale);

        // 3. pan
        transform.translate(offsetX, offsetY);

        // 4. center kort
        transform.translate(-centerLon, -centerLat);

        renderer.drawCurves(g, transform);

        g.dispose();
        bs.show();
    }

    public static void main(String[] args) {
        Frame frame = new Frame("HC Test Map");
        HcTestMap canvas = new HcTestMap();

        frame.add(canvas);
        frame.setSize(800, 800);
        frame.setVisible(true);

        canvas.createBufferStrategy(2);

        new Thread(canvas).start();
    }
}
