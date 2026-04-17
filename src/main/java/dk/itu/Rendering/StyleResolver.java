package dk.itu.Rendering;

import java.awt.Color;
import java.util.Map;

public class StyleResolver {
    public static Style getStyle(Map<String, String> tags) {
        if (tags == null) {
            return new Style(new Color(200, 200, 200), 1, true, 0);
        }

        if ("ferry".equals(tags.get("route"))) return new Style(Color.BLACK, 1, false, 0);
        if ("pipeline".equals(tags.get("man_made"))) return new Style(Color.BLACK, 1, false, 0);
        if ("line".equals(tags.get("power"))) return new Style(Color.BLACK, 1, false, 0);

        String highway = tags.get("highway");
        if (highway != null) {
            switch (highway) {
                case "motorway":
                case "trunk":
                    return new Style(Color.BLACK, 4, true, 0);
                case "primary":
                    return new Style(new Color(60, 60, 60), 3, true, 0);
                case "secondary":
                    return new Style(new Color(90, 90, 90), 2, true, 1.5);
                case "tertiary":
                    return new Style(new Color(110, 110, 110), 2, true, 3.0);
                case "residential":
                case "unclassified":
                case "living_street":
                    return new Style(new Color(140, 140, 140), 1, true, 6.0);
                case "service":
                case "track":
                    return new Style(Color.BLACK, 1, false, 0);
                default:
                    return new Style(new Color(150, 150, 150), 1, true, 4.0);
            }
        }

        String natural = tags.get("natural");
        if (natural != null) {
            switch (natural) {
                case "water":
                    return new Style(new Color(150, 180, 255), null, true, 0);
                case "coastline":
                    return new Style(new Color(210, 235, 200), null, true, 0);
                case "wood":
                    return new Style(new Color(170, 210, 170), null, true, 0);
                case "beach":
                    return new Style(new Color(230, 230, 175), null, true, 0);
                default:
                    return new Style(new Color(170, 210, 170), null, true, 2.0);
            }
        }

        String landuse = tags.get("landuse");
        if (landuse != null) {
            switch (landuse) {
                case "forest":
                    return new Style(new Color(0, 152, 0), null, true, 0);
                default:
                    return new Style(new Color(180, 220, 180), null, true, 2.0);
            }
        }

        return new Style(new Color(220, 220, 220), null, true, 8.0);
    }
}
