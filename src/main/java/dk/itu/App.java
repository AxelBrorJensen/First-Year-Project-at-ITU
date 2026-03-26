package dk.itu;

import dk.itu.Rendering.HcRendering;
import dk.itu.Rendering.MapRenderer;
import dk.itu.models.HeightCurve.FastPolygon;
import dk.itu.models.HeightCurve.HeightCurve;
import dk.itu.models.HeightCurve.HeightCurveData;
import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.Pathfinding.*;
import dk.itu.parser.HcParser;
import dk.itu.parser.OsmParser;
import dk.itu.parser.ParserResult;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;

import java.util.List;

public class App extends DrawingApp {
    private double screenX = 0;
    private double screenY = 0;
    public static final double LON_SCALE = 0.56;
    private final SuperAffine superAffine = new SuperAffine();
    private MapRenderer mapRenderer;
    private HcRendering hcRendering;
    List<OsmNode> route;
    private HeightCurveData hcd;

    private CheckBox showHeightCurvesCheckBox;
    private Slider waterLevelSlider;
    private Label hoverLabel;
    private CheckBox showhoverLabel;
    private CheckBox showLatLon;


    @Override
    public void start(Stage stage) {
        stage.setTitle("Bornholm Map");
        stage.setResizable(false);

        BorderPane root = new BorderPane();

        // Mouse event
        BorderPane mouseEventComponent = new BorderPane();
        mouseEventComponent.setOnMousePressed(this::handleMousePressed);
        mouseEventComponent.setOnMouseDragged(this::handleMouseDragged);
        mouseEventComponent.setOnScroll(this::handleScroll);


        mouseEventComponent.setOnMouseMoved(event -> {
            if(showhoverLabel.isSelected()) {
                hoverLabel.setVisible(true);
                handleMouseMove(event, hoverLabel);
            }
        });

        //Checkbox
        showHeightCurvesCheckBox = new CheckBox("Show Height Curves");
        showHeightCurvesCheckBox.setSelected(false);
        showHeightCurvesCheckBox.setOnAction(e -> drawAndRender());


        //Slider
        waterLevelSlider = new Slider();
        waterLevelSlider.setMin(0);
        waterLevelSlider.setMax(150);
        waterLevelSlider.setValue(0);
        waterLevelSlider.setShowTickMarks(true);
        waterLevelSlider.setShowTickLabels(true);
        waterLevelSlider.setMajorTickUnit(50);
        waterLevelSlider.setBlockIncrement(5);
        waterLevelSlider.valueProperty().addListener(
                (observable, oldValue, newValue) -> drawAndRender());

        //HcData checkbox
        showLatLon = new CheckBox("Show Lat Lon");
        showLatLon.setSelected(false);

        //HoverLevel Checkbox
        showhoverLabel = new CheckBox("Show Hover Label");
        showhoverLabel.setSelected(false);
        showhoverLabel.setOnAction(e -> {
            if (!showhoverLabel.isSelected()) {
                hoverLabel.setVisible(false);
            }
        });

        //Hoverlabel
        hoverLabel = new Label();
        hoverLabel.setStyle("""
        -fx-background-color: rgba(0,0,0,0.75);-fx-text-fill: white;
        -fx-padding: 4 6;-fx-background-radius: 4;""");
        hoverLabel.setVisible(false);


        //Topbar
        HBox topbar = new HBox(showhoverLabel,showLatLon,showHeightCurvesCheckBox,new Label("Water Level"),waterLevelSlider);
        topbar.setSpacing(15);
        topbar.setStyle("-fx-padding: 10;");

        root.setTop(topbar);


        // Map image + mouse
        StackPane mapPane = new StackPane(this.imageView,mouseEventComponent);

        Pane overlay = new Pane(hoverLabel);
        overlay.setPickOnBounds(false);

        root.setCenter(new StackPane(mapPane, overlay));

        stage.setScene(new Scene(root,getWIDTH(),getHEIGHT()));

        stage.show();

        loadBornholmMap();
        drawAndRender();
    }

    private void loadBornholmMap() {

        String file = "bornholm";

        OsmParser parser = new OsmParser(file + "/" + file + ".osm");
        parser.parse();
        HcParser hcParser = new HcParser(file + "/" + file + ".hc");

        hcd = hcParser.parse();
        ParserResult result = parser.getResult();

        /*
// ✅ Build the graph
        OsmGraphBuilder builder = new OsmGraphBuilder(result);
        EdgeWeightedDigraph graph = builder.buildGraph();

// ✅ Wrap it in a RoadNetwork
        RoadNetwork rn = new RoadNetwork();
        rn.graph = graph;
        rn.osmIdToIndex = builder.getOsmIdToIndex();
        rn.indexToNode = builder.getIndexToNode();

        Routefinder routefinder = new Routefinder(rn);
        route = routefinder.findRoute(1079094912L, 12570341893L);
        */

        hcRendering = new HcRendering(hcd);

        mapRenderer = new MapRenderer(parser.getOsmWayMap(), parser.getOsmRelationMap());


        List<Double> bbox = parser.getBoundingBox();
        if (bbox.size() >= 4) {
            fitToBounds(bbox.get(0), bbox.get(1), bbox.get(2), bbox.get(3));
        }

        System.out.println("Nodes: " + parser.getOsmNodeMap().size());
        System.out.println("Ways: " + parser.getOsmWayMap().size());

        System.out.println("HC minLat = " + hcd.getMinLat());
        System.out.println("HC maxLat = " + hcd.getMaxLat());
        System.out.println("HC minLon = " + hcd.getMinLon());
        System.out.println("HC maxLon = " + hcd.getMaxLon());
        System.out.println("OSM bbox = " + parser.getBoundingBox());


    }

    private void fitToBounds(double minLat, double minLon, double maxLat, double maxLon) {
        double mapWidth = (maxLon - minLon) * LON_SCALE;
        double mapHeight = maxLat - minLat;

        if (mapWidth <= 0 || mapHeight <= 0) {
            superAffine.reset();
            return;
        }

        double scaleX = getWIDTH() / mapWidth;
        double scaleY = getHEIGHT() / mapHeight;
        double scale = Math.min(scaleX, scaleY);

        double offsetX = (getWIDTH() - mapWidth * scale) / 2.0;
        double offsetY = (getHEIGHT() - mapHeight * scale) / 2.0;

        superAffine.reset();
        superAffine.prependTranslation(-(minLon * LON_SCALE), -maxLat);
        superAffine.prependScale(scale, scale);
        superAffine.prependScale(1, -1);
        superAffine.prependTranslation(offsetX, offsetY);
    }

    private void draw() {
        Graphics2D gc = getNewGraphicsContext();
        try {
            gc.setBackground(Color.decode("#a9d3de"));
            gc.clearRect(0, 0, getWIDTH(), getHEIGHT());
            gc.setColor(new Color(200,220,255));
            gc.fillRect(-1000,-1000,5000,5000);

            gc.setTransform(superAffine);

            double zoomLevel = superAffine.getScaleX();

            double waterlevel = waterLevelSlider.getValue();


            if(showHeightCurvesCheckBox.isSelected()) {
                if (hcRendering != null) {
                    hcRendering.setSeaLevel(waterlevel);
                    hcRendering.drawFloodedAreas(gc,superAffine);
                    hcRendering.drawCurves(gc,superAffine);
                }
            } else {
                if (mapRenderer != null) {mapRenderer.draw(gc);}
                if (hcRendering != null) {
                    hcRendering.setSeaLevel(waterlevel);
                    hcRendering.drawFloodedAreas(gc,superAffine);
                    hcRendering.drawContours(gc,superAffine);
                }

            }

            //route drawing
            /*
            if (route != null && route.size() > 1) {
                Path2D path = new Path2D.Double();

                OsmNode first = route.get(0);
                path.moveTo(first.getLon() * LON_SCALE, first.getLat());
                for (OsmNode n : route) {
                    path.lineTo(n.getLon() * LON_SCALE, n.getLat());
                }


                float strokeWidth = (float) (3.0 / superAffine.getScaleX());
                gc.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                gc.setColor(new Color(225, 6, 0));
                gc.draw(path);
            }*/


        } finally {
            gc.dispose();
        }
    }

    private void drawAndRender() {
        draw();
        render();
    }

    private void handleMousePressed(MouseEvent event) {
        this.screenX = event.getX();
        this.screenY = event.getY();
    }

    private void handleMouseDragged(MouseEvent event) {
        double dx = event.getX() - this.screenX;
        double dy = event.getY() - this.screenY;
        superAffine.prependTranslation(dx, dy);
        handleMousePressed(event);

        drawAndRender();
    }

    private void handleScroll(ScrollEvent event) {
        double zoom = event.getDeltaY() > 0 ? 1.05 : 1 / 1.05;
        superAffine
            .prependTranslation(-event.getX(), -event.getY())
            .prependScale(zoom, zoom)
            .prependTranslation(event.getX(), event.getY());

        drawAndRender();
    }
    private void handleMouseMove(MouseEvent e, Label hoverLabel) {

        // Still using your AWT-based SuperAffine
        java.awt.geom.Point2D awtPoint = superAffine.inverseTransform(e.getX(), e.getY());

        // Convert to JavaFX Point2D for UI usage
        javafx.geometry.Point2D p = new javafx.geometry.Point2D(
                awtPoint.getX(),
                awtPoint.getY()
        );

        double mapX = p.getX();
        double mapY = p.getY();

        double lon = mapX / LON_SCALE;
        double lat = mapY;

        if(showLatLon.isSelected()) {
            hoverLabel.setText(String.format("Lat: %.5f\nLon: %.5f", lat, lon));
        }
        else {
            HeightCurve currentHovered = null;
            //Finds root heightcurves starting at sea.
            for(HeightCurve root : hcd.sea.getChildren()){
                // recursive find of deepest heightcurve at mouse x and y
                currentHovered = hcRendering.getCurveOnCoordinate(root,lon,lat);
                if(currentHovered != null) {break;}
            }
            if(currentHovered != null) {
                hoverLabel.setText(String.format("Id:%d\nHeight:%.5f",currentHovered.getId(),currentHovered.getHeight()));
            } else {
                hoverLabel.setText("No Hovered");
            }
        }

        hoverLabel.setLayoutX(e.getX() + 15);
        hoverLabel.setLayoutY(e.getY() + 15);

        hoverLabel.setVisible(true);
    }
}
