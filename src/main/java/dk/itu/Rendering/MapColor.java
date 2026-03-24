package dk.itu.Rendering;

import java.awt.Color;

public final class MapColor {
    private MapColor() {}

    public static final Color ROAD = Color.BLACK;
    public static final Color WATER = new Color(150, 180, 255);
    public static final Color COASTLINE = new Color(210, 235, 200);
    public static final Color FOREST = new Color(0, 152, 0);
    public static final Color BEACH = new Color(255, 255, 0);
    public static final Color UNTAGGED = Color.WHITE;
    public static final Color OTHER_TAGGED = new Color(200, 220, 190);
    public static final Color BACKGROUND = new Color(200, 220, 255);
}