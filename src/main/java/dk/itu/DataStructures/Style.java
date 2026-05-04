package dk.itu.DataStructures;

import java.awt.*;

public class Style {
        public final Color color;
        public final Integer width;
        public final boolean visible;
        public final boolean dashed;
        public final double minZoom;

    public Style(Color color, Integer width, boolean visible){
        this(color,width,visible,false,0);
    }

    public Style(Color color, Integer width, boolean visible,boolean dashed) {
        this(color,width,visible,dashed,0);
    }

    public Style(Color color, Integer width, boolean visible, boolean dashed,double minZoom) {
        this.color = color;
        this.width = width;
        this.visible = visible;
        this.dashed=dashed;
        this.minZoom = minZoom;
    }
}
