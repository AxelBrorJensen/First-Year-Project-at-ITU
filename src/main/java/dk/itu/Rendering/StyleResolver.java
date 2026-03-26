package dk.itu.Rendering;

import java.awt.*;
import java.util.Map;

public class StyleResolver {
    public static Style getStyle(Map<String, String> tags) {

        if (tags == null) {
            return new Style(new Color(200, 200, 200), 1, true);
        }

        if ("ferry".equals(tags.get("route"))) return new Style(Color.BLACK, 1, false);

        if ("pipeline".equals(tags.get("man_made"))) return new Style(Color.BLACK, 1, false);

        if ("line".equals(tags.get("power"))) return new Style(Color.BLACK, 1, false);


        // HIGHWAY
        String highway = tags.get("highway");
        if (highway != null) {
            switch (highway) {
                case "motorway":
                case "trunk":
                    return new Style(Color.BLACK, 4, true);

                case "primary":
                    return new Style(new Color(60, 60, 60), 3, true);

                case "secondary":
                    return new Style(new Color(90, 90, 90), 2, true);

                case "tertiary":
                    return new Style(new Color(110, 110, 110), 2, true);

                case "residential":
                case "unclassified":
                case "living_street":
                    return new Style(new Color(140, 140, 140), 1, true);

                case "service":
                case "track":
                    return new Style(Color.BLACK, 1, false);

                default:
                    return new Style(new Color(150, 150, 150), 1, true);
            }
        }

        // NATURAL
        String natural = tags.get("natural");
        if (natural != null) {
            switch (natural) {
                case "water":
                    return new Style(new Color(150, 180, 255), null, true);

                case "coastline":
                    return new Style(new Color(210, 235, 200), null, true);

                case "wood":
                    return new Style(new Color(170, 210, 170), null, true);

                case "beach":
                    return new Style(new Color(230, 230, 175), null, true);

                default:
                    return new Style(new Color(170, 210, 170), null, true);
            }
        }

        // LANDUSE
        String landuse = tags.get("landuse");
        if (landuse != null) {
            switch (landuse) {
                case "forest":
                    return new Style(new Color(0, 152, 0), null, true);

                default:
                    return new Style(new Color(180, 220, 180), null, true);
            }
        }
        return new Style(new Color(220, 220, 220), null, true);
    }
}