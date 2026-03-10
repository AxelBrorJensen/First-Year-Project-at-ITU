package dk.itu.parser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import dk.itu.Interfaces.IParser;
import dk.itu.models.Member;
import dk.itu.models.OsmNode;
import dk.itu.models.OsmRelation;
import dk.itu.models.OsmWay;

import javax.swing.text.html.parser.Parser;

public class OsmParser implements IParser {

    private final String fileName;
    private final List<Double> boundingBox = new ArrayList<>();
    private final HashMap<Long, OsmNode> osmNodeMap = new HashMap<>();
    private final HashMap<Long, OsmWay> osmWayMap = new HashMap<>();
    private final HashMap<Long, OsmRelation> osmRelationMap = new HashMap<>();

    public OsmParser(String filename) {
        this.fileName = filename;
    }
    ParserResult result = new ParserResult();
    @Override
    public void parse(){
        try {
            InputStream is = OsmParser.class.getResourceAsStream("/data/"/* ex.tuna/ */ + fileName);
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));

            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();

                // Tilføjer bounds noder til en liste
                if(line.startsWith("<bounds")) {
                    double minlat = getAttributeDouble(line, "minlat");
                    double minlon = getAttributeDouble(line, "minlon");
                    double maxlat = getAttributeDouble(line, "maxlat");
                    double maxlon = getAttributeDouble(line, "maxlon");

                    boundingBox.add(minlat);
                    boundingBox.add(minlon);
                    boundingBox.add(maxlat);
                    boundingBox.add(maxlon);
                }

                // Putter alle noderne i et hashmap med ID som nøgle og selve noden som værdi.
                else if(line.startsWith("<node")) {
                    OsmNode osmnode = new OsmNode(getAttributeLong(line,"id"),
                            getAttributeDouble(line,"lat"),getAttributeDouble(line,"lon"));
                    osmNodeMap.put(osmnode.getId(), osmnode);
                    result.addNode(osmnode);
                }

                // Putter i OsmWay hashmap
                else if(line.startsWith("<way")) {
                    parseWay(br,line);
                }

                // Putter relations i relationmap
                else if(line.startsWith("<relation")) {
                    parseRelation(br,line);
                }
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void parseWay(BufferedReader br,String line){
        try {
            long wayId = getAttributeLong(line,"id");
            List<OsmNode> nodes = new ArrayList<>();
            HashMap<String,String> tags = new HashMap<>();

            while ((line = br.readLine()) != null) {
                line = line.trim();

                if(line.startsWith("</way>")){ break;}

                if(line.startsWith("<nd")) {
                    nodes.add(osmNodeMap.get(getAttributeLong(line,"ref")));
                }

                if(line.startsWith("<tag")) {
                    tags.put(getAttribute(line,"k"),getAttribute(line,"v"));
                }
            }

            OsmWay osmway = new OsmWay(wayId, nodes, tags);
            osmWayMap.put(osmway.getId(), osmway);
            result.addWay(osmway);

        } catch (IOException e){
            System.out.println(e.getMessage());
        }
    }

    private void parseRelation(BufferedReader br,String line){
        try {
            long id  = getAttributeLong(line,"id");
            List<Member> members = new ArrayList<>();
            HashMap<String,String> tags = new HashMap<>();



            while ((line = br.readLine()) != null) {

                line = line.trim();

                if(line.contains("</relation>")){ break;}


                if(line.startsWith("<member")) {
                    String type = getAttribute(line,"type");
                    String role = getAttribute(line,"role");
                    long ref = getAttributeLong(line,"ref");

                    switch(type) {
                        case "node": {
                            OsmNode n = osmNodeMap.get(ref);
                            if(n != null){
                                members.add(new Member(n,role));
                            }
                            break;
                        }
                        case "way":{
                            OsmWay w = osmWayMap.get(ref);
                            if(w != null){
                                members.add(new Member(w,role));
                            }
                            break;
                        }
                        case "relation": {
                            OsmRelation target = osmRelationMap.get(ref);

                            if(target == null) {
                                target = new OsmRelation(ref, new ArrayList<>(), new HashMap<>());
                                osmRelationMap.put(ref, target);
                            }

                            members.add(new Member(target,role));

                            break;
                        }
                        default: break;

                    }

                }


                else if(line.startsWith("<tag")) {
                    tags.put(getAttribute(line,"k"),getAttribute(line,"v"));
                }

            }

            OsmRelation existing = osmRelationMap.getOrDefault(id,null);

            if (existing != null) {
                existing.setMembers(members);
                existing.setTags(tags);
            } else {
                OsmRelation rel = new OsmRelation(id, members, tags);
                osmRelationMap.put(id, rel);
                result.addRelation(rel);
            }
        } catch (IOException e){
            System.out.println(e.getMessage());
        }
    }

    public String getAttribute(String s, String key) {
        String pattern = key + "=\"";
        int start = s.indexOf(pattern);
        if (start == -1) {
            return null;
        }
        int valueStart = start + pattern.length();
        int valueEnd = s.indexOf('"', valueStart);
        return s.substring(valueStart, valueEnd);
    }

    public double getAttributeDouble(String s, String key) {
        String val = getAttribute(s, key);
        if (val == null) {
            return Double.NaN;
        }
        return Double.parseDouble(val);
    }

    public long getAttributeLong(String s, String key) {
        String val = getAttribute(s, key);
        if (val == null) {
            return 0L;
        }
        return Long.parseLong(val);
    }

    public ParserResult getResult(){
        return result;
    }

    //DO NOT MODIFY BELOW GETTER METHODS
    @Override
    public List<Double> getBoundingBox() {
        return boundingBox;
    }

    @Override
    public HashMap<Long, OsmNode> getOsmNodeMap() {
        return osmNodeMap;
    }

    @Override
    public HashMap<Long, OsmWay> getOsmWayMap() {
        return osmWayMap;
    }

    @Override
    public HashMap<Long, OsmRelation> getOsmRelationMap() {
        return osmRelationMap;
    }
}
