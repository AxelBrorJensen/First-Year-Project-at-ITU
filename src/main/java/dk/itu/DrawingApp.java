package dk.itu;

import javafx.application.Application;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelBuffer;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.nio.IntBuffer;

public abstract class DrawingApp extends Application {
    private static final int INITIAL_WIDTH = 1280;
    private static final int INITIAL_HEIGHT = 720;

    private int width = INITIAL_WIDTH;
    private int height = INITIAL_HEIGHT;

    private PixelBuffer<IntBuffer> pixelBuffer;
    private BufferedImage bufferedImage;
    protected final ImageView imageView = new ImageView();

    public DrawingApp() {
        recreateBuffers(width, height);
    }

    private void recreateBuffers(int w, int h) {
        this.width = w;
        this.height = h;
        this.pixelBuffer = new PixelBuffer<>(
                w, h,
                IntBuffer.allocate(w * h),
                PixelFormat.getIntArgbPreInstance()
        );
        this.bufferedImage = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    }

    /**
     * Resizes the drawing canvas (PixelBuffer + BufferedImage) to the new
     * dimensions. Call this whenever the window is resized, then re-draw
     * and re-render.
     */
    public final void resizeCanvas(int newWidth, int newHeight) {
        if (newWidth <= 0 || newHeight <= 0) return;
        if (newWidth == this.width && newHeight == this.height) return;
        recreateBuffers(newWidth, newHeight);
    }

    /**
     * Returns a Graphics2D instance used to drawCurves unto the screen.
     */
    public final Graphics2D getNewGraphicsContext() {
        Graphics2D g2d = bufferedImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
        g2d.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_SPEED);
        g2d.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_SPEED);
        return g2d;
    }

    public int getWIDTH() {
        return width;
    }

    public int getHEIGHT() {
        return height;
    }

    /**
     * Updates the screen with whatever was drawn using the Graphics Context.
     */
    public final void render() {
        // This takes the BufferedImage, and gets the pixels representation
        int[] pixels = ((DataBufferInt) this.bufferedImage.getRaster().getDataBuffer()).getData();
        // This copies our pixels into the PixelBuffer
        System.arraycopy(pixels, 0, this.pixelBuffer.getBuffer().array(), 0, pixels.length);
        // This updates our graphical component with the buffer
        this.imageView.setImage(new WritableImage(this.pixelBuffer));
    }
}
