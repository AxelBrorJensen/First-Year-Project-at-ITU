package dk.itu.Rendering;

import java.awt.*;

public class Style {
        public final Color color;
        public final Integer width;
        public final boolean visible;
        public final boolean dashed;

    public Style(Color color, Integer width, boolean visible) {
        this(color, width, visible, false);
    }

    public Style(Color color, Integer width, boolean visible, boolean dashed) {
            this.color = color;
            this.width = width;
            this.visible = visible;
            this.dashed = dashed;
    }
}
