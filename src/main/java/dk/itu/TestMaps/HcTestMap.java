package dk.itu.TestMaps;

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

    private double scale;
    private double offsetX = 0;
    private double offsetY = 0;

    private int lastMouseX;
    private int lastMouseY;

    // SLIDER (størrelse)
    private int sliderX = 30;
    private int sliderY = 40;
    private int sliderWidth = 300;

    private int Button = sliderX;
    private boolean dragging = false;

    private int waterLevel = 0;

    public HcTestMap() {
        HcParser parser = new HcParser("bornholm/bornholm.hc",null);
        this.data = parser.parse();
        this.renderer = new HcRendering(this.data);

        setupMouseControls();
    }

    private void setupMouseControls() {
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                int mx = e.getX();
                int my = e.getY();

                // Slider hitbox (størrelsen på at ramme den)
                if (mx >= sliderX && mx <= sliderX + sliderWidth && my >= sliderY - 20 && my <= sliderY + 20) {
                    dragging = true;
                    updateSlider(mx);
                    return;
                }
                lastMouseX = mx;
                lastMouseY = my;
            }

            public void mouseReleased(MouseEvent e) {
                dragging = false;
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (dragging) {
                    updateSlider(e.getX());
                    return;
                }
                int dx = e.getX() - lastMouseX;
                int dy = e.getY() - lastMouseY;

                offsetX += dx / scale;
                offsetY -= dy / scale;

                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
        });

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

    private void updateSlider(int mouseX) {
        Button = Math.max(sliderX, Math.min(mouseX, sliderX + sliderWidth));

        int range = Button - sliderX;
        waterLevel = (int)((range / (double)sliderWidth) * 165);

        renderer.setSeaLevel(waterLevel);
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

        if (scale == 0) {
            double scaleX = (double) width / (maxLon - minLon);
            double scaleY = (double) height / (maxLat - minLat);
            scale = Math.min(scaleX, scaleY) * 0.9;
        }

        transform.setToIdentity();
        transform.translate(width / 2.0, height / 2.0);
        transform.scale(scale, -scale);
        transform.translate(offsetX, offsetY);
        transform.translate(-centerLon, -centerLat);

        renderer.drawCurves(g, transform);

        // RESET transform til kanppen
        g.setTransform(new java.awt.geom.AffineTransform());

        // Slider linje (tyk)
        g.setColor(Color.DARK_GRAY);
        g.fillRoundRect(sliderX, sliderY, sliderWidth, 10, 10, 10);

        // Knap (størrelse)
        g.setColor(Color.GRAY);
        g.fillOval(Button - 12, sliderY - 8, 24, 24);

        // Tekst
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Water Level: " + waterLevel, sliderX, sliderY - 15);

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