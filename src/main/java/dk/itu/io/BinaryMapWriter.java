package dk.itu.io;

import dk.itu.models.HeightCurve.Coordinate;
import dk.itu.models.HeightCurve.HeightCurve;
import dk.itu.models.HeightCurve.HeightCurveData;
import dk.itu.models.OsmModels.*;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BinaryMapWriter {
    private final int HexNum = 0x4D4150; // "MAP"
    private final int version = 1;

    public void write(String filepath, LoadedMapData data) throws IOException {
        try (DataOutputStream out = new DataOutputStream(
                //BufferedInputStream bruger nu en størrer buffer (1024*1024 bytes = 1MB)  frem for standarden (8KB)
                new BufferedOutputStream(new FileOutputStream(filepath), 1024 * 1024))) {

            writeHeader(out);
            writeBoundingBox(out, data.getBoundingBox());
            writeNodes(out, new ArrayList<>(data.getOsmNodeMap().values()));
            writeWays(out, new ArrayList<>(data.getOsmWayMap().values()));
            writeRelations(out, new ArrayList<>(data.getOsmRelationMap().values()));
            writeHeightCurveData(out, data.getHeightCurveData());
        }
    }
    //Header gør så den "kender filen", altså MAP, version 1
    private void writeHeader(DataOutputStream out) throws IOException {
        out.writeInt(HexNum);
        out.writeInt(version);
    }
    //Skriver først boundingbox, som hentes fra listen boundingbox
    private void writeBoundingBox(DataOutputStream out, List<Double> boundingBox) throws IOException {
        out.writeInt(boundingBox.size());
        for (Double value : boundingBox) {
            out.writeDouble(value);
        }
    }
    //Skriver derefter nodes og gemmer Id som long og lat/lon som doubles, alt sammen hentes fra listen af nodes
    private void writeNodes(DataOutputStream out, List<OsmNode> osmNodes) throws IOException {
        out.writeInt(osmNodes.size());
        for (OsmNode osmNode : osmNodes) {
            out.writeLong(osmNode.getId());
            out.writeDouble(osmNode.getLat());
            out.writeDouble(osmNode.getLon());
        }
    }
    //Den skriver ways og "kender" ogå tags på dem gennem writeTags()
    private void writeWays(DataOutputStream out, List<OsmWay> ways) throws IOException {
        out.writeInt(ways.size());
        for (OsmWay way : ways) {
            out.writeLong(way.getId());

            List<OsmNode> nodes = way.getNodes();
            out.writeInt(nodes.size());
            for (OsmNode osmNode : nodes) {
                out.writeLong(osmNode.getId());
            }
            writeTags(out, way.getTags());
        }
    }
    //Her bliver antallet af tags først gemt og derefter gemmer den tags med key/value og læser dem i den "struktur"
    private void writeTags(DataOutputStream out, Map<String, String> tags) throws IOException {
        out.writeInt(tags.size());
        for (Map.Entry<String, String> entry : tags.entrySet()) {
            out.writeUTF(entry.getKey());
            out.writeUTF(entry.getValue());
        }
    }
    //Skriver relationer og gemmer id, members som type/reference/role og tags
    private void writeRelations(DataOutputStream out, List<OsmRelation> relations) throws IOException {
        out.writeInt(relations.size());
        for (OsmRelation relation : relations) {
            out.writeLong(relation.getId());

            List<Member> members = relation.getMembers();
            out.writeInt(members.size());
            for (Member member : members) {
                OsmElement element = member.getElement();

                switch (element) {
                    case OsmNode osmNode -> out.writeByte(1);
                    case OsmWay osmWay -> out.writeByte(2);
                    case OsmRelation osmRelation -> out.writeByte(3);
                    case null, default -> throw new IOException("Unknown member type in relation " + relation.getId());
                }
                out.writeLong(element.getId());
                out.writeUTF(member.getRole() == null ? "" : member.getRole());
            }
            writeTags(out, relation.getTags());
        }
    }
    //Skriver heightcurveData og gemmer min/max koordinater samt sea, boundingBoxCurve og curves
    private void writeHeightCurveData(DataOutputStream out, HeightCurveData heightCurveData) throws IOException {
        out.writeDouble(heightCurveData.getMinLat()); // step 1
        out.writeDouble(heightCurveData.getMinLon()); // step 2
        out.writeDouble(heightCurveData.getMaxLat()); // step 3
        out.writeDouble(heightCurveData.getMaxLon()); // step 4

        boolean hasBbox = heightCurveData.boundingBoxCurve != null;
        out.writeBoolean(hasBbox);
        if (hasBbox){
            writeHeightCurve(out, heightCurveData.boundingBoxCurve); //step 5
        }

        writeHeightCurve(out, heightCurveData.getSea()); // step 6

        List<HeightCurve> curves = heightCurveData.getCurves();

        out.writeInt(curves.size()); // step 7

        for (HeightCurve curve : curves) {
            writeHeightCurve(out, curve); // step 8n
        }
    }
    //Skriver en heightcurve og gemmer id, height, coordinates og node references
    private void writeHeightCurve(DataOutputStream out, HeightCurve heightCurve) throws IOException {
        out.writeLong(heightCurve.getId());
        out.writeDouble(heightCurve.getHeight());

        List<Coordinate> coordinates = heightCurve.getCoords();

        out.writeInt(coordinates.size());
        for (Coordinate coordinate : coordinates) {
            out.writeDouble(coordinate.getLat());
            out.writeDouble(coordinate.getLon());
        }

        List<OsmNode> nodeReferences = heightCurve.getNodeReferences();
        out.writeInt(nodeReferences.size());
        for (OsmNode nodeReference : nodeReferences) {
            out.writeLong(nodeReference.getId());
        }
    }
}
