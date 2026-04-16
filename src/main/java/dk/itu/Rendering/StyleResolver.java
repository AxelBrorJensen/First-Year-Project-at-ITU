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

        // WATERWAY
        String waterway = tags.get("waterway");
        if (waterway != null) {
            switch (waterway) {
                case "river":
                    return new Style(new Color(100, 160, 230), 3, true);
                case "stream":
                    return new Style(new Color(100, 160, 230), 1, true);
                case "drain":
                case "ditch":
                    return new Style(new Color(130, 180, 230), 1, true);
                default:
                    return new Style(new Color(100, 160, 230), 1, false);
            }
        }

        // NATURAL
        String natural = tags.get("natural");
        if (natural != null) {
            switch (natural) {
                case "water":
                    return new Style(new Color(100, 160, 230), null, true);
                case "coastline":
                    return new Style(new Color(210, 235, 200), null, true);
                case "wood":
                    return new Style(new Color(157, 202, 138), null, true);
                case "beach":
                case "sand":
                    return new Style(new Color(240, 230, 175), null, true);
                case "grassland":
                case "grass":
                case "meadow":
                    return new Style(new Color(205, 235, 176), null, true);
                case "scrub":
                case "shrubbery":
                    return new Style(new Color(200, 215, 158), null, true);
                case "wetland":
                    return new Style(new Color(170, 210, 195), null, true);
                case "bare_rock":
                case "rock":
                case "stone":
                case "scree":
                    return new Style(new Color(195, 190, 183), null, true);
                case "heath":
                    return new Style(new Color(214, 196, 176), null, true);
                case "cliff":
                    return new Style(new Color(160, 150, 140), 1, true);
                case "tree":
                case "tree_row":
                    return new Style(new Color(157, 202, 138), null, false);
                default:
                    return new Style(new Color(205, 225, 190), null, true);
            }
        }

        // LANDUSE
        String landuse = tags.get("landuse");
        if (landuse != null) {
            switch (landuse) {
                case "forest":
                    return new Style(new Color(0, 152, 0), null, true);
                case "farmland":
                    return new Style(new Color(238, 232, 185), null, true);
                case "farmyard":
                    return new Style(new Color(234, 218, 184), null, true);
                case "meadow":
                case "grass":
                case "village_green":
                case "recreation_ground":
                    return new Style(new Color(205, 235, 176), null, true);
                case "residential":
                    return new Style(new Color(220, 213, 205), null, true);
                case "industrial":
                    return new Style(new Color(195, 195, 195), null, true);
                case "cemetery":
                case "grave_yard":
                    return new Style(new Color(170, 203, 175), null, true);
                case "quarry":
                    return new Style(new Color(195, 187, 187), null, true);
                case "allotments":
                case "orchard":
                case "vineyard":
                    return new Style(new Color(190, 225, 170), null, true);
                case "basin":
                    return new Style(new Color(100, 160, 230), null, true);
                case "military":
                    return new Style(new Color(220, 190, 190), null, true);
                default:
                    return new Style(new Color(220, 215, 195), null, true);
            }
        }

        // LEISURE
        String leisure = tags.get("leisure");
        if (leisure != null) {
            switch (leisure) {
                case "park":
                case "nature_reserve":
                case "dog_park":
                    return new Style(new Color(200, 235, 185), null, true);
                case "pitch":
                case "sports_centre":
                case "golf_course":
                    return new Style(new Color(180, 220, 170), null, true);
                case "swimming_pool":
                case "water_park":
                    return new Style(new Color(100, 160, 230), null, true);
                case "marina":
                    return new Style(new Color(130, 180, 230), null, true);
                default:
                    return new Style(new Color(200, 230, 185), null, true);
            }
        }

        return new Style(new Color(220, 215, 195), null, true);
    }
}