package dk.itu.Rendering;

import java.awt.Color;
import java.util.Map;

public class StyleResolver {
    public static Style getStyle(Map<String, String> tags) {

        if (tags == null) {
            return new Style(new Color(200, 200, 200), 1, true);
        }

        if ("ferry".equals(tags.get("route"))) return new Style(new Color(100,160,230), 2, true,true);

        if ("pipeline".equals(tags.get("man_made"))) return new Style(Color.BLACK, 1, false);

        if ("line".equals(tags.get("power"))) return new Style(Color.BLACK, 1, false);

        if (tags.containsKey("boundary")) return new Style(Color.BLACK, 1, false);


        // HIGHWAY
        String highway = tags.get("highway");
        if (highway != null) {
            switch (highway) {
                case "motorway":
                case "trunk":
                    return new Style(new Color(232, 146, 162), 5, true); // pink/red
                case "primary":
                case "primary_link":
                    return new Style(new Color(252, 176, 100), 4, true); // orange
                case "secondary":
                case "secondary_link":
                    return new Style(new Color(244, 244, 150), 3, true,false,1.5); // light yellow
                case "tertiary":
                case "tertiary_link":
                    return new Style(new Color(210, 210, 210), 2, true,false,3.0); // light gray
                case "residential":
                case "unclassified":
                case "living_street":
                    return new Style(new Color(235, 235, 235), 1, true,false, 6.0);
                case "service":
                case "track":
                    return new Style(Color.BLACK, 1, false);
                default:
                    return new Style(new Color(220, 220, 220), 1, true, false,4.0);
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
                    String wetland = tags.get("wetland");
                    if ("bog".equals(wetland))
                        return new Style(new Color(163, 195, 140), null, true); // mørk brun-grøn
                    if ("reedbed".equals(wetland))
                        return new Style(new Color(155, 200, 185), null, true); // blå-grøn
                    if ("wet_meadow".equals(wetland))
                        return new Style(new Color(190, 220, 170), null, true); // lys grøn
                    return new Style(new Color(172, 208, 165), null, true);     // standard wetland
                case "bare_rock":
                case "rock":
                case "stone":
                case "scree":
                    return new Style(new Color(195, 190, 183), null, true,false,2.0);
                case "heath":
                    return new Style(new Color(214, 196, 176), null, true,false,2.0);
                case "cliff":
                    return new Style(new Color(160, 150, 140), 1, true,false,2.0);
                case "tree":
                case "tree_row":
                    return new Style(new Color(157, 202, 138), null, false,false,2.0);
                default:
                    return new Style(new Color(205, 225, 190), null, true, false,2.0);
            }
        }

        // LANDUSE
        String landuse = tags.get("landuse");
        if (landuse != null) {
            switch (landuse) {
                case "forest":
                    return new Style(new Color(0, 152, 0), null, true,false,2.0);
                case "farmland":
                    return new Style(new Color(238, 232, 185), null, true,false,2.0);
                case "farmyard":
                    return new Style(new Color(234, 218, 184), null, true,false,2.0);
                case "meadow":
                case "grass":
                case "village_green":
                case "recreation_ground":
                    return new Style(new Color(205, 235, 176), null, true,false,3.0);
                case "residential":
                    return new Style(new Color(220, 213, 205), null, true,false,3.0);
                case "industrial":
                    return new Style(new Color(195, 195, 195), null, true,false,3.0);
                case "cemetery":
                case "grave_yard":
                    return new Style(new Color(170, 203, 175), null, true,false,2.0);
                case "quarry":
                    return new Style(new Color(195, 187, 187), null, true,false,2.0);
                case "allotments":
                case "orchard":
                case "vineyard":
                    return new Style(new Color(190, 225, 170), null, true,false,2.0);
                case "basin":
                    return new Style(new Color(100, 160, 230), null, true,false,2.0);
                case "military":
                    return new Style(new Color(220, 190, 190), null, true,false,5.0);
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
                    return new Style(new Color(200, 235, 185), null, true,false,3.0);
                case "pitch":
                case "sports_centre":
                case "golf_course":
                    return new Style(new Color(180, 220, 170), null, true);
                case "swimming_pool":
                case "water_park":
                    return new Style(new Color(100, 160, 230), null, true,false,3.0);
                case "marina":
                    return new Style(new Color(130, 180, 230), null, true);
                default:
                    return new Style(new Color(200, 230, 185), null, true);
            }
        }

        return new Style(new Color(220, 215, 195), null, false,false,8.0);
    }
}
