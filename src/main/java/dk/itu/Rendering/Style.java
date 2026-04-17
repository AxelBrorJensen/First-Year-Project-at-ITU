package dk.itu.Rendering;

import java.awt.*;

public class Style {
        public final Color color;
        public final Integer width;
        public final boolean visible;
        public final double minZoom;



    public Style(Color color, Integer width, boolean visible, double minZoom) {
        this.color = color;
        this.width = width;
        this.visible = visible;
        this.minZoom = minZoom;
    }
}
