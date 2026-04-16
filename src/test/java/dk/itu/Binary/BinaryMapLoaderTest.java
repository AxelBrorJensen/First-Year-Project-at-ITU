package dk.itu.Binary;

import dk.itu.models.HeightCurve.HeightCurve;
import dk.itu.models.HeightCurve.HeightCurveData;
import dk.itu.models.OsmModels.Member;
import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmRelation;
import dk.itu.models.OsmModels.OsmWay;
import dk.itu.parser.ParserResult;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import dk.itu.io.BinaryMapLoader;
import dk.itu.io.BinaryMapWriter;
import dk.itu.io.LoadedMapData;
import dk.itu.io.ResourceMapLoader;
import org.junit.jupiter.api.Test;


import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class BinaryMapLoaderTest {
    //Tester hvorvidt bbox, nodes, ways, realtions og hcdata bliver tegnet rigtigt ud fra bin og osm/hc data (fra tunø)
    @Test
    void BinTest() throws IOException {
        LoadedMapData resourceData = new ResourceMapLoader("Tuna").load();
        File tempfile = File.createTempFile("Tuna-map-", ".bin");
        tempfile.deleteOnExit();

        BinaryMapWriter binMapWriter = new BinaryMapWriter();
        binMapWriter.write(tempfile.getAbsolutePath(), resourceData);

        LoadedMapData bindata = new BinaryMapLoader(tempfile.getAbsolutePath()).load();

        assertEquals(resourceData.getBoundingBox().size(), bindata.getBoundingBox().size());
        assertEquals(resourceData.getOsmNodeMap().size(), bindata.getOsmNodeMap().size());
        assertEquals(resourceData.getOsmRelationMap().size(), bindata.getOsmRelationMap().size());
        assertEquals(resourceData.getOsmWayMap().size(), bindata.getOsmWayMap().size());

        assertNotNull(bindata.getHeightCurveData());
        assertEquals(
                resourceData.getHeightCurveData().getCurves().size(),
                bindata.getHeightCurveData().getCurves().size());
    }

    @Test
    void ParentChildRelationInBinaryFile() throws IOException {
        // Laver en node, så testdataene ligner et rigtigt kortdatasæt
        OsmNode node = new OsmNode(1L, 55.0, 12.0);

        // Laver child-relationen
        OsmRelation childRelation = new OsmRelation(
                100L,
                new ArrayList<>(),
                new HashMap<>()
        );

        // Laver et member, hvor parent peger på child
        Member childMember = new Member(childRelation, "subarea");

        // Laver parent-relationen med child som medlem
        OsmRelation parentRelation = new OsmRelation(
                200L,
                new ArrayList<>(List.of(childMember)),
                new HashMap<>()
        );

        // Opretter node-map
        LinkedHashMap<Long, OsmNode> nodeMap = new LinkedHashMap<>();
        nodeMap.put(node.getId(), node);

        // Opretter tomt way-map
        LinkedHashMap<Long, OsmWay> wayMap = new LinkedHashMap<>();

        // Opretter relation-map med child først og derefter parent
        LinkedHashMap<Long, OsmRelation> relationMap = new LinkedHashMap<>();
        relationMap.put(childRelation.getId(), childRelation);
        relationMap.put(parentRelation.getId(), parentRelation);

        // Laver minimal height curve data, så LoadedMapData kan oprettes
        HeightCurve sea = new HeightCurve(1L, 0.0, new ArrayList<>());
        HeightCurveData heightCurveData = new HeightCurveData(
                54.0, 12.0, 56.0, 13.0,
                sea,
                new ArrayList<>(),
                null
        );

        // Samler alle testdata i ét LoadedMapData-objekt
        LoadedMapData originalData = new LoadedMapData(
                new ParserResult(),
                nodeMap,
                wayMap,
                relationMap,
                List.of(54.0, 12.0, 56.0, 13.0),
                heightCurveData
        );

        // Laver en midlertidig binærfil til testen
        File tempFile = File.createTempFile("relation-test-", ".bin");
        tempFile.deleteOnExit();

        // Skriver data til binærfilen
        new BinaryMapWriter().write(tempFile.getAbsolutePath(), originalData);

        // Læser data tilbage fra binærfilen
        LoadedMapData loadedData = new BinaryMapLoader(tempFile.getAbsolutePath()).load();

        // Henter parent-relationen efter load
        OsmRelation loadedParent = loadedData.getOsmRelationMap().get(200L);
        assertNotNull(loadedParent);

        // Tjekker at parent stadig har præcis ét member
        assertEquals(1, loadedParent.getMembers().size());

        // Henter member fra parent
        Member loadedMember = loadedParent.getMembers().get(0);

        // Tjekker at rollen stadig er bevaret
        assertEquals("subarea", loadedMember.getRole());

        // Tjekker at memberet stadig er en relation
        assertInstanceOf(OsmRelation.class, loadedMember.getElement());

        // Henter child-relationen fra memberet
        OsmRelation loadedChild = (OsmRelation) loadedMember.getElement();

        // Tjekker at child stadig har det rigtige id
        assertEquals(100L, loadedChild.getId());

        // Tjekker at parentens child er samme objekt som i relationMap
        assertSame(loadedData.getOsmRelationMap().get(100L), loadedChild);
    }


}
