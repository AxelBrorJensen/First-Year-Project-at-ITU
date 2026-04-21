package dk.itu.Rendering;

import java.awt.Color;
import java.util.Map;

public class StyleResolver {
    //Water
    static final Color WATER = new Color(170, 211, 223);
    static final Color WATER_LINE = new Color(120, 180, 200);

    //Roads
    static final Color MOTORWAY = new Color(233, 145, 161);
    static final Color PRIMARY = new Color(252, 214, 164);
    static final Color SECONDARY = new Color(251, 248, 196);
    static final Color TERTIARY = new Color(255, 255, 255);
    static final Color RESIDENTIAL = new Color(255, 255, 255);
    static final Color SERVICE = new Color(220, 220, 220);

    //Landuse / leisure
    static final Color FOREST = new Color(173, 209, 158);
    static final Color GRASS = new Color(205, 235, 176);
    static final Color FARMLAND = new Color(238, 232, 185);
    static final Color RESIDENTIAL_LAND = new Color(225, 225, 225);

    public static Style getStyle(Map<String, String> tags) {

        if (tags == null) {
            return new Style(new Color(200, 200, 200), 1, true);
        }

        if ("ferry".equals(tags.get("route"))) return new Style(new Color(100,160,230), 2, true,true);

        if ("pipeline".equals(tags.get("man_made"))) return new Style(Color.BLACK, 1, false);

        if ("line".equals(tags.get("power"))) return new Style(Color.BLACK, 1, false);

        if (tags.containsKey("boundary")) return new Style(Color.BLACK, 1, false);

        // Hide submarine cables (power and communication)
        if ("cable".equals(tags.get("power"))) return new Style(Color.BLACK, 1, false);
        if ("yes".equals(tags.get("submarine"))) return new Style(Color.BLACK, 1, false);
        String seamarkType = tags.get("seamark:type");
        if (seamarkType != null &&
                (seamarkType.startsWith("cable")
                        || seamarkType.contains("zone")
                        || seamarkType.equals("navigation_line"))) {
            return new Style(Color.BLACK, 1, false);
        }
        // Also hide man_made=beacon + similar navigation markers (when they form lines out at sea)
        if (tags.containsKey("seamark:navigation_line:category")) return new Style(Color.BLACK, 1, false);

        // Hide disused / proposed / deleted routes (no longer in service)
        if ("yes".equals(tags.get("disused"))) return new Style(Color.BLACK, 1, false);
        if (tags.containsKey("disused:route")) return new Style(Color.BLACK, 1, false);
        if (tags.containsKey("deleted:route")) return new Style(Color.BLACK, 1, false);
        if ("proposed".equals(tags.get("highway"))) return new Style(Color.BLACK, 1, false);
        if ("construction".equals(tags.get("highway"))) return new Style(Color.BLACK, 1, false);
        if (tags.containsKey("proposed")) return new Style(Color.BLACK, 1, false);


        // HIGHWAY
        String highway = tags.get("highway");
        if (highway != null) {
            switch (highway) {
                case "motorway":
                    return new Style(MOTORWAY, 6, true);
                case "trunk":
                    return new Style(MOTORWAY, 5, true);
                case "primary":
                case "primary_link":
                    return new Style(PRIMARY, 5, true);
                case "secondary":
                case "secondary_link":
                    return new Style(SECONDARY, 4, true);
                case "tertiary":
                case "tertiary_link":
                    return new Style(TERTIARY, 3, true);
                case "residential":
                case "unclassified":
                case "living_street":
                    return new Style(RESIDENTIAL, 2, true);
                case "service":
                case "track":
                    return new Style(SERVICE, 1, true);
                default:
                    return new Style(new Color(245, 245, 245), 1, true);
            }
        }

        // WATERWAY
        String waterway = tags.get("waterway");
        if (waterway != null) {
            switch (waterway) {
                case "river":
                    return new Style(WATER_LINE,3, true);
                case "stream":
                    return new Style(WATER_LINE, 2, true);
                default:
                    return new Style(WATER, 1, true);
            }
        }

        // NATURAL
        String natural = tags.get("natural");
        if (natural != null) {
            switch (natural) {
                case "water":
                    return new Style(WATER, null, true);
                case "coastline":
                    return new Style(new Color(210, 235, 200), null, true);
                case "wood":
                    return new Style(FOREST, null, true);
                case "beach":
                case "sand":
                    return new Style(new Color(240, 230, 175), null, true);
                case "grassland":
                case "grass":
                case "meadow":
                    return new Style(GRASS, null, true);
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
                    return new Style(new Color(195, 190, 183), null, true);
                case "heath":
                    return new Style(new Color(214, 196, 176), null, true);
                case "cliff":
                    return new Style(new Color(160, 150, 140), 1, true);
                case "tree":
                case "tree_row":
                    return new Style(new Color(157, 202, 138), null, true);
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
                    return new Style(FARMLAND,null,true);
                case "farmyard":
                    return new Style(new Color(234, 218, 184), null, true);
                case "meadow":
                case "grass":
                case "village_green":
                case "recreation_ground":
                    return new Style(new Color(205, 235, 176), null, true);
                case "residential":
                    return new Style(RESIDENTIAL_LAND,null,true);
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
