package dk.itu.Rendering;

import dk.itu.DataStructures.Style;

import java.awt.Color;
import java.util.Map;

public class StyleResolver {
    //Water
    static final Color WATER = new Color(170, 211, 223);
    static final Color WATER_LINE = new Color(120, 180, 200);
    static final Color SEA = new Color(200, 220, 255);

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

    //Buildings
    static final Color BUILDING = new Color(196, 182, 171);
    static final Color BUILDING_INDUSTRIAL = new Color(199, 192, 184);
    static final Color BUILDING_COMMERCIAL = new Color(206, 184, 175);

    public static Style getStyle(Map<String, String> tags) {

        if (tags == null) {
            return new Style(new Color(200, 200, 200), 1, true, false, 22000.0);
        }

        if ("ferry".equals(tags.get("route"))) return new Style(new Color(100,160,230), 2, true, true, 8000.0);

        if ("pipeline".equals(tags.get("man_made"))) return new Style(Color.BLACK, 1, false, false, 0);

        if ("line".equals(tags.get("power"))) return new Style(Color.BLACK, 1, false, false, 0);

        if (tags.containsKey("boundary")) return new Style(Color.BLACK, 1, false, false, 0);

        // Hide submarine cables (power and communication)
        if ("cable".equals(tags.get("power"))) return new Style(Color.BLACK, 1, false, false, 0);
        if ("yes".equals(tags.get("submarine"))) return new Style(Color.BLACK, 1, false, false, 0);
        String seamarkType = tags.get("seamark:type");
        if (seamarkType != null &&
                (seamarkType.startsWith("cable")
                        || seamarkType.contains("zone")
                        || seamarkType.equals("navigation_line"))) {
            return new Style(Color.BLACK, 1, false, false, 0);
        }
        // Also hide man_made=beacon + similar navigation markers (when they form lines out at sea)
        if (tags.containsKey("seamark:navigation_line:category")) return new Style(Color.BLACK, 1, false, false, 0);

        // Hide disused / proposed / deleted routes (no longer in service)
        if ("yes".equals(tags.get("disused"))) return new Style(Color.BLACK, 1, false, false, 0);
        if (tags.containsKey("disused:route")) return new Style(Color.BLACK, 1, false, false, 0);
        if (tags.containsKey("deleted:route")) return new Style(Color.BLACK, 1, false, false, 0);
        if ("proposed".equals(tags.get("highway"))) return new Style(Color.BLACK, 1, false, false, 0);
        if ("construction".equals(tags.get("highway"))) return new Style(Color.BLACK, 1, false, false, 0);
        if (tags.containsKey("proposed")) return new Style(Color.BLACK, 1, false, false, 0);


        // HIGHWAY
        String highway = tags.get("highway");
        if (highway != null) {
            switch (highway) {
                case "motorway":
                    return new Style(MOTORWAY, 6, true, false, 30000.0);
                case "trunk":
                    return new Style(MOTORWAY, 5, true, false, 30000.0);
                case "primary":
                case "primary_link":
                    return new Style(PRIMARY, 5, true, false, 0);
                case "secondary":
                case "secondary_link":
                    return new Style(SECONDARY, 4, true, false, 30000.0);
                case "tertiary":
                case "tertiary_link":
                    return new Style(TERTIARY, 3, true, false, 10.5);
                case "residential":
                case "unclassified":
                case "living_street":
                    return new Style(RESIDENTIAL, 2, true, false, 15000.0);
                case "service":
                    return new Style(SERVICE, 1, true, false, 26000.0);
                case "track":
                    return new Style(SERVICE, 1, true, false, 30000.0);
                default:
                    return new Style(new Color(245, 245, 245), 1, true, false, 24000.0);

            }
        }

        // WATERWAY
        String waterway = tags.get("waterway");
        if (waterway != null) {
            switch (waterway) {
                case "river":
                    return new Style(WATER_LINE, 3, true, false, 700.0);
                case "stream":
                    return new Style(WATER_LINE, 2, true, false, 16000.0);
                default:
                    return new Style(WATER, 1, true, false, 22000.0);

            }
        }

        // NATURAL
        String natural = tags.get("natural");
        if (natural != null) {
            switch (natural) {
                case "water":
                case "spring":
                    return new Style(WATER, null, true, false, 700.0);
                case "bay":
                case "strait":
                case "shoal":
                case "reef":
                    return new Style(SEA, null, true, false, 700.0);
                case "coastline":
                    return new Style(new Color(210, 235, 200), null, true, false, 700.0);
                case "wood":
                    return new Style(FOREST, null, true, false, 700.0);
                case "beach":
                case "sand":
                    return new Style(new Color(240, 230, 175), null, true, false, 700.0);
                case "grassland":
                case "grass":
                case "meadow":
                    return new Style(GRASS, null, true, false, 30000.0);
                case "scrub":
                case "shrubbery":
                    return new Style(new Color(200, 215, 158), null, true, false, 14000.0);
                case "wetland":
                    String wetland = tags.get("wetland");
                    if ("bog".equals(wetland))
                        return new Style(new Color(163, 195, 140), null, true, false, 30000.0); // mørk brun-grøn
                    if ("reedbed".equals(wetland))
                        return new Style(new Color(155, 200, 185), null, true, false, 30000.0); // blå-grøn
                    if ("wet_meadow".equals(wetland))
                        return new Style(new Color(190, 220, 170), null, true, false, 30000.0); // lys grøn
                    return new Style(new Color(172, 208, 165), null, true, false, 30000.0);     // standard wetland
                case "bare_rock":
                case "rock":
                case "stone":
                case "scree":
                    return new Style(new Color(195, 190, 183), null, true, false, 12000.0);
                case "heath":
                    return new Style(new Color(214, 196, 176), null, true, false, 12000.0);
                case "cliff":
                    return new Style(new Color(160, 150, 140), 1, true, false, 6000.0);
                case "tree":
                case "tree_row":
                    return new Style(new Color(157, 202, 138), null, true, false, 30000.0);
                default:
                    return new Style(new Color(205, 225, 190), null, true, false, 16000.0);
            }
        }

        // LANDUSE
        String landuse = tags.get("landuse");
        if (landuse != null) {
            switch (landuse) {
                case "forest":
                    return new Style(new Color(0, 152, 0), null, true, false, 9000.0);
                case "farmland":
                    return new Style(FARMLAND, null, true, false, 700.0);
                case "farmyard":
                    return new Style(new Color(234, 218, 184), null, true, false, 30000.0);
                case "meadow":
                case "grass":
                case "village_green":
                case "recreation_ground":
                    return new Style(new Color(205, 235, 176), null, true, false, 30000.0);
                case "residential":
                    return new Style(RESIDENTIAL_LAND, null, true, false, 30000.0);
                case "industrial":
                    return new Style(new Color(195, 195, 195), null, true, false, 30000.0);
                case "cemetery":
                case "grave_yard":
                    return new Style(new Color(170, 203, 175), null, true, false, 14000.0);
                case "quarry":
                    return new Style(new Color(195, 187, 187), null, true, false, 12000.0);
                case "allotments":
                case "orchard":
                case "vineyard":
                    return new Style(new Color(190, 225, 170), null, true, false, 16000.0);
                case "basin":
                    return new Style(new Color(100, 160, 230), null, true, false, 6000.0);
                case "military":
                    return new Style(new Color(220, 190, 190), null, true, false, 12000.0);
                default:
                    return new Style(new Color(220, 215, 195), null, true, false, 16000.0);
            }
        }

        // LEISURE
        String leisure = tags.get("leisure");
        if (leisure != null) {
            switch (leisure) {
                case "park":
                case "nature_reserve":
                case "dog_park":
                    return new Style(new Color(200, 235, 185), null, true, false, 30000.0);
                case "pitch":
                case "sports_centre":
                case "golf_course":
                    return new Style(new Color(180, 220, 170), null, true, false, 16000.0);
                case "swimming_pool":
                case "water_park":
                    return new Style(new Color(100, 160, 230), null, true, false, 14000.0);
                case "marina":
                    return new Style(new Color(130, 180, 230), null, true, false, 30000.0);
                default:
                    return new Style(new Color(200, 230, 185), null, true, false, 16000.0);

            }
        }

        // BUILDING
        String building = tags.get("building");
        if (building != null) {
            switch (building) {
                case "industrial":
                case "warehouse":
                case "factory":
                case "manufacture":
                    return new Style(BUILDING_INDUSTRIAL, null, true, false, 12000.0);
                case "commercial":
                case "retail":
                case "supermarket":
                case "office":
                    return new Style(BUILDING_COMMERCIAL, null, true, false, 12000.0);
                default:
                    return new Style(BUILDING, null, true, false, 12000.0);
            }
        }

        return new Style(new Color(220, 215, 195), null, true, false, 24000.0);
    }
}
