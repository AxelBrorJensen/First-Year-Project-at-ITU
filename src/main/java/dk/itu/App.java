package dk.itu;

import dk.itu.DataStructures.BalancedKDTree;
import dk.itu.DataStructures.GridIndex;
import dk.itu.DataStructures.KDNode;
import dk.itu.Rendering.HcRendering;
import dk.itu.Rendering.MapRenderer;
import dk.itu.io.BinaryMapLoader;
import dk.itu.io.BinaryMapWriter;
import dk.itu.io.LoadedMapData;
import dk.itu.io.ResourceMapLoader;
import dk.itu.models.HeightCurve.BBox;
import dk.itu.models.HeightCurve.Coordinate;
import dk.itu.models.HeightCurve.HeightCurve;
import dk.itu.models.HeightCurve.HeightCurveData;
import dk.itu.models.OsmModels.OsmNode;
import dk.itu.models.OsmModels.OsmWay;
import dk.itu.models.Pathfinding.EdgeWeightedDigraph;
import dk.itu.models.Pathfinding.OsmGraphBuilder;
import dk.itu.models.Pathfinding.RoadNetwork;
import dk.itu.models.Pathfinding.Routefinder;
import dk.itu.parser.ParserResult;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.awt.*;

import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class App extends DrawingApp {
    private double screenX = 0;
    private double screenY = 0;
    private double mouseX = 0;
    private double mouseY = 0;
    public static final double LON_SCALE = 0.56;
    private static final double MIN_ZOOM = 700;
    private static final double MAX_ZOOM = 550000;
    private final SuperAffine superAffine = new SuperAffine();
    private MapRenderer mapRenderer;
    private HcRendering hcRendering;
    private ParserResult result;
    List<OsmNode> route;
    private HeightCurveData hcd;

    private BorderPane mouseEventComponent;

    private Slider waterLevelSlider;
    private Label hoverLabel;



    private CheckMenuItem showhover;
    private CheckMenuItem showLonLat;
    private CheckMenuItem showHc;
    private CheckMenuItem showKDTree;
    private CheckMenuItem showQuadTree;
    private CheckMenuItem removeContours;
    private CheckMenuItem showVisualBox;
    private Label visibleAreaSizeLabel;
    private HBox visibleAreaSizeButtons;

    private String currentMap = "bornholm";
    private double visibleAreaFactor = 0.50;


    private ToggleButton routeModeToggleButton;
    private boolean routeMode = false;
    private OsmNode startNode;
    private OsmNode endNode;

    private TextArea terminal;

    private BalancedKDTree<OsmNode> nodeTree;


    private volatile boolean dirty = false;


    @Override
    public void start(Stage stage) {
        stage.setTitle("Map");
        stage.setResizable(true);

        BorderPane root = new BorderPane();

        // Mouse event
        mouseEventComponent = new BorderPane();

        enableNormalMouseHandlers();

        mouseEventComponent.setOnScroll(this::handleScroll);

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (dirty) {
                    drawAndRender();
                    dirty = false;
                }
            }
        }.start();

        mouseEventComponent.setOnMouseMoved(event -> {
            handleMouseMove(event);
            if(showhover.isSelected()) {
                hoverLabel.setVisible(true);
                handleMouseHoverLabel(event, hoverLabel);
            }
        });

        MenuButton settingsMenu = new MenuButton("Settings");

        // Show hover label check
        showhover = new CheckMenuItem("Show hoverlabel");
        showhover.setOnAction(e -> {
            if (!showhover.isSelected()) {
                hoverLabel.setVisible(false);
            }
        });

        // show lon lat check
        showLonLat = new CheckMenuItem("Show Lon Lat");

        // HC check
        showHc = new CheckMenuItem("Show HeightCurve map");
        showHc.setOnAction(event -> drawAndRender());

        // Show the KDTree
        showKDTree = new CheckMenuItem("Show KDTree");
        showKDTree.setOnAction(event -> drawAndRender());

        // show QuadTree
        showQuadTree = new CheckMenuItem("Show QuadTree");
        showQuadTree.setSelected(false);
        showQuadTree.setOnAction(e -> drawAndRender());

        // remove Hc contours
        removeContours = new CheckMenuItem("Remove contours");
        removeContours.setOnAction(e -> drawAndRender());

        // Visual area
        showVisualBox = new CheckMenuItem("Show visual box");
        showVisualBox.setSelected(false);
        showVisualBox.setOnAction(e -> {
            boolean visible = showVisualBox.isSelected();
            visibleAreaSizeLabel.setVisible(visible);
            visibleAreaSizeLabel.setManaged(visible);
            visibleAreaSizeButtons.setVisible(visible);
            visibleAreaSizeButtons.setManaged(visible);
            drawAndRender();
        });

        // Add items to menu
        settingsMenu.getItems().addAll(showhover, showLonLat, showHc, showKDTree,  showQuadTree, removeContours,showVisualBox);



        //Slider
        waterLevelSlider = new Slider();
        waterLevelSlider.setMin(0);
        waterLevelSlider.setMax(150);
        waterLevelSlider.setValue(0);

        waterLevelSlider.setShowTickMarks(true);
        waterLevelSlider.setShowTickLabels(true);

        waterLevelSlider.setMajorTickUnit(25);
        waterLevelSlider.setMinorTickCount(9);
        waterLevelSlider.setBlockIncrement(2.5);
        waterLevelSlider.setSnapToTicks(true);

        waterLevelSlider.setPrefWidth(250);
        waterLevelSlider.setStyle("-fx-background-color: aqua;");

        waterLevelSlider.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    double level = Math.round(newValue.doubleValue() / 2.5) * 2.5;
                    terminal.setText("Water Level: " + String.format("%.2f", level));

                    drawAndRender();

                    buildNodeTree();

                    recomputeRoad();
                });
        Button query25Button = createVisibleAreaButton("25%", 0.25);
        Button query50Button = createVisibleAreaButton("50%", 0.50);
        Button query75Button = createVisibleAreaButton("75%", 0.75);
        Button query100Button = createVisibleAreaButton("100%", 1.00);

        visibleAreaSizeLabel = new Label("Query Window");

        visibleAreaSizeButtons = new HBox(query25Button, query50Button, query75Button, query100Button);
        visibleAreaSizeButtons.setSpacing(6);
        visibleAreaSizeLabel.setVisible(false);
        visibleAreaSizeLabel.setManaged(false);
        visibleAreaSizeButtons.setVisible(false);
        visibleAreaSizeButtons.setManaged(false);

        //Hoverlabel
        hoverLabel = new Label();
        hoverLabel.setStyle("""
        -fx-background-color: rgba(0,0,0,0.75);-fx-text-fill: white;
        -fx-padding: 4 6;-fx-background-radius: 4;""");
        hoverLabel.setVisible(false);

        //RouteModeToggle
        routeModeToggleButton = new ToggleButton("Route Mode");
        routeModeToggleButton.setSelected(false);
        routeModeToggleButton.setText("Route");
        routeModeToggleButton.setStyle("""
        -fx-Font: bold italic 15pt "Arial";
        -fx-effect: dropshadow(one-pass-box,black,8,0.0,2,0);
               \s""");
        routeModeToggleButton.setOnAction(e -> {
            routeMode = routeModeToggleButton.isSelected();
            if(routeMode){
                enableRouteModeMouseHandlers();
                terminal.setText("Route Mode: Click Start point");
                startNode = null;
                endNode = null;
            } else  {
                enableNormalMouseHandlers();
            }
        });

        // Zoom Button
        Button zoomInButton = new Button("+");
        Button zoomOutButton = new Button("−");

        String zoomBtnStyle = """
        -fx-font-size: 18px;
        -fx-font-weight: bold;
        -fx-background-color: white;
        -fx-border-color: #cccccc;
        -fx-border-width: 1;
        -fx-min-width: 36px;
        -fx-min-height: 36px;
        -fx-cursor: hand;
        """;

        zoomInButton.setStyle(zoomBtnStyle);
        zoomOutButton.setStyle(zoomBtnStyle);

        zoomInButton.setOnAction(e -> zoomAtCenter(1.3));
        zoomOutButton.setOnAction(e -> zoomAtCenter(1 / 1.3));

        //ClearRouteToggle
        Button clearRouteToggleButton = new Button("Clear Route");
        clearRouteToggleButton.setText("Clear");
        clearRouteToggleButton.setStyle("""
        -fx-background-color: lightblue;
        -fx-Font: bold italic 15pt "Arial";
        -fx-effect: dropshadow(one-pass-box,black,8,0.0,2,0);
               \s""");
        clearRouteToggleButton.setOnAction(e -> {
            startNode = null;
            endNode = null;
            route = null;
            routeModeToggleButton.setSelected(false);
            routeMode = false;
            terminal.setText("Cleared Route");
            drawAndRender();
        });

        //UI terminal
        terminal = new TextArea();
        terminal.setEditable(false);
        terminal.setWrapText(true);
        terminal.setPrefWidth(170);
        terminal.setPrefHeight(40);

        //Mapselector
        ComboBox<String> mapSelector = new ComboBox<>();
        mapSelector.getItems().addAll(
                "tuna",
                "bornholm",
                "samso",
                "anholt",
                "laeso",
                "endelave"
        );
        mapSelector.setValue(currentMap);
        mapSelector.setOnAction(e -> {
            String oldMap = currentMap;
            currentMap = mapSelector.getValue();
            reloadMap(oldMap);
        });

        //Topbar
        HBox topbar = new HBox(settingsMenu,
                new Label("Water Level"), waterLevelSlider,
                visibleAreaSizeLabel, visibleAreaSizeButtons,
                routeModeToggleButton,
                clearRouteToggleButton, terminal, mapSelector);

        topbar.setSpacing(15);
        topbar.setStyle("-fx-padding: 10;");

        root.setTop(topbar);


        // Map image + mouse
        StackPane mapPane = new StackPane(this.imageView,mouseEventComponent);
        // Tillad mapPane at shrinke så vinduet kan gøres mindre end 1280x720
        mapPane.setMinSize(0, 0);

        this.imageView.setPreserveRatio(true);

        Pane overlay = new Pane(hoverLabel);
        overlay.setPickOnBounds(false);
        // hoverLabel bruger absolut positionering via mouse events
        overlay.setPrefSize(0, 0);
        overlay.setMinSize(0, 0);

        VBox zoomControls = new VBox(zoomInButton, zoomOutButton);
        zoomControls.setSpacing(2);
        // Max-size = pref size (default for VBox) så StackPane ikke strækker
        // boksen ud over hele vinduet — ellers virker alignment ikke.
        zoomControls.setMaxSize(javafx.scene.layout.Region.USE_PREF_SIZE,
                                javafx.scene.layout.Region.USE_PREF_SIZE);

        // Læg zoomControls direkte ind i den ydre StackPane og brug
        // TOP_RIGHT alignment med en lille margin, så knapperne altid
        // sidder oppe i højre hjørne
        StackPane centerStack = new StackPane(mapPane, overlay, zoomControls);
        centerStack.setMinSize(0, 0);
        StackPane.setAlignment(zoomControls, Pos.TOP_RIGHT);
        StackPane.setMargin(zoomControls, new Insets(20, 20, 0, 0));
        root.setCenter(centerStack);

        stage.setScene(new Scene(root,getWIDTH(),getHEIGHT()));

        stage.show();

        syncCanvasToMapPane(mapPane);

        // Lyt til resize af mapPane og opdater buffer + re-rendre kortet.
        mapPane.widthProperty().addListener((obs, oldVal, newVal) -> {
            syncCanvasToMapPane(mapPane);
            drawAndRender();
        });
        mapPane.heightProperty().addListener((obs, oldVal, newVal) -> {
            syncCanvasToMapPane(mapPane);
            drawAndRender();
        });

        loadMap();
        drawAndRender();
    }

    /**
     * Genskab PixelBuffer/BufferedImage så de matcher mapPane's aktuelle
     * størrelse. Kaldes ved start og ved hver window resize.
     */
    private void syncCanvasToMapPane(StackPane mapPane) {
        int w = (int) Math.max(1, mapPane.getWidth());
        int h = (int) Math.max(1, mapPane.getHeight());
        resizeCanvas(w, h);
    }

    private void loadMap() {
        LoadedMapData data = resolveMapData();

        hcd = data.getHeightCurveData();
        result = data.getParserResult();

        hcRendering = new HcRendering(hcd);
        mapRenderer = new MapRenderer(data.getOsmWayMap(), data.getOsmRelationMap());

        List<Double> bbox = data.getBoundingBox();
        if (bbox.size() >= 4) {
            fitToBounds(bbox.get(0), bbox.get(1), bbox.get(2), bbox.get(3));
        }

        System.out.println("Nodes: " + data.getOsmNodeMap().size());
        System.out.println("Ways: " + data.getOsmWayMap().size());

        System.out.println("HC minLat = " + hcd.getMinLat());
        System.out.println("HC maxLat = " + hcd.getMaxLat());
        System.out.println("HC minLon = " + hcd.getMinLon());
        System.out.println("HC maxLon = " + hcd.getMaxLon());
        System.out.println("OSM bbox = " + data.getBoundingBox());

        buildNodeTree();
    }

    private LoadedMapData resolveMapData() {
        String mapName = currentMap;
        Path binaryCachePath = Path.of("Binary_Files", mapName + ".bin");

        if (Files.exists(binaryCachePath)) {
            try {
                return new BinaryMapLoader(binaryCachePath.toString()).load();
            } catch (RuntimeException e) {
                System.out.println("Could not load serialized cache " + binaryCachePath + ": " + e.getMessage());
            }
        }

        LoadedMapData data = new ResourceMapLoader(mapName).load();
        writeBinaryCache(binaryCachePath, data);
        return data;
    }

    private void writeBinaryCache(Path binaryCachePath, LoadedMapData data) {
        try {
            Files.createDirectories(binaryCachePath.getParent());
            new BinaryMapWriter().write(binaryCachePath.toString(), data);
        } catch (IOException e) {
            System.out.println("Could not write binary cache " + binaryCachePath + ": " + e.getMessage());
        }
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



            BBox visibleArea = getVisibleArea();
            if (hcRendering != null){
                hcRendering.setViewBbox(visibleArea);
                hcRendering.setSeaLevel(waterlevel);
            }

            if (showHc.isSelected()) {
                if (hcRendering != null){
                    hcRendering.drawFloodedAreas(gc, superAffine);
                    hcRendering.drawCurves(gc, superAffine);
                }
            } else{
                if (mapRenderer != null) {
                    mapRenderer.draw(gc, visibleArea, zoomLevel);

                    if (showQuadTree.isSelected()) {
                        mapRenderer.drawQuadTreeDebug(gc);
                    }

                }
                if (hcRendering != null) {
                    hcRendering.drawFloodedAreas(gc, superAffine);
                    if(!removeContours.isSelected()) {
                        hcRendering.drawContours(gc, superAffine);
                    }
                }
            }




            //route drawing
            if (route != null && route.size() > 1) {
                Path2D path = new Path2D.Double();

                OsmNode first = route.get(0);
                path.moveTo(first.getLon() * LON_SCALE, first.getLat());
                for (OsmNode n : route) {
                    path.lineTo(n.getLon() * LON_SCALE, n.getLat());
                }

                float strokeWidth = (float) (6.0 / superAffine.getScaleX());
                gc.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                gc.setColor(new Color(0, 100, 255));
                gc.draw(path);
            }


            if(startNode!=null){
                drawPin(gc, startNode, Color.CYAN);
            }
            if(endNode!=null){
                drawPin(gc, endNode, Color.green);
            }


            if(showKDTree.isSelected()) {
                drawKDTree(gc,nodeTree.getRoot(),
                        visibleArea.minLon, visibleArea.minLat,
                        visibleArea.maxLon, visibleArea.maxLat);
            }

            if(showVisualBox.isSelected()) {
                drawVisibleAreaBox(gc, visibleArea);
            }


            // Reset transform før vi tegner skalabjælken (den skal være i skærm-koordinater)
            gc.setTransform(new java.awt.geom.AffineTransform());
            drawScaleBar(gc);
        } finally {
            gc.dispose();
        }
    }

    private void drawVisibleAreaBox(Graphics2D g, BBox box) {
        double x = box.minLon * LON_SCALE;
        double y = box.minLat;
        double w = (box.maxLon - box.minLon) * LON_SCALE;
        double h = box.maxLat - box.minLat;

        float strokeWidth = (float) (2.0 / superAffine.getScaleX());
        g.setStroke(new BasicStroke(strokeWidth));
        g.setColor(new Color(255, 0, 0, 180));
        g.draw(new java.awt.geom.Rectangle2D.Double(x, y, w, h));
    }

    private Button createVisibleAreaButton(String label, double factor) {
        Button button = new Button(label);
        button.setOnAction(e -> {
            visibleAreaFactor = factor;
            drawAndRender();
        });
        return button;
    }


    private void drawScaleBar(Graphics2D gc) {
        double scaleX = superAffine.getScaleX();

        // Find latitude at the center of the visible viewport.
        Point2D centerWorld = superAffine.inverseTransform(getWIDTH() / 2.0, getHEIGHT() / 2.0);
        double lat = centerWorld.getY();
        // Defensive clamp in case the affine returns a weird value before init
        if (Double.isNaN(lat) || lat < -85 || lat > 85) lat = 55.1; // Bornholm fallback

        double metresPerPixel = (111320.0 * Math.cos(Math.toRadians(lat))) / (scaleX * LON_SCALE);

        // Finder et rundt tal til bjælken (maks ~100 pixels bred)
        double[] niceValues = {10, 15, 20, 25, 30, 40, 50, 75, 100, 150, 200, 250, 300, 400, 500, 750, 800, 900, 1000, 1500, 2000, 2500, 3000, 3500, 4000, 4500, 5000, 6000, 7000, 800, 900, 10000, 12000, 13000, 15000, 17000, 20000, 50000};
        double targetMetres = metresPerPixel * 100;
        double scaleMetres = niceValues[0];
        for (double v : niceValues) {
            scaleMetres = v;
            if (v > targetMetres) break;
        }

        int barPixels = (int) (scaleMetres / metresPerPixel);

        // Placering: nederste venstre hjørne
        int x = 15;
        int y = getHEIGHT() - 90;
        int barHeight = 4;

        // Baggrund
        gc.setColor(new Color(255, 255, 255, 180));
        gc.fillRoundRect(x - 4, y - 16, barPixels + 8, 24, 4, 4);

        // Bjælken
        gc.setColor(new Color(60, 60, 60));
        gc.setStroke(new BasicStroke(1));
        gc.fillRect(x, y, barPixels, barHeight);

        // Tekst
        String label = scaleMetres >= 1000
                ? (int)(scaleMetres / 1000) + " km"
                : (int) scaleMetres + " m";
        gc.setFont(new Font("Arial", Font.BOLD, 10));
        gc.setColor(new Color(40, 40, 40));
        gc.drawString(label, x, y - 4);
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
        dirty = true;
    }

    private void handleScroll(ScrollEvent event) {
        double zoom = event.getDeltaY() > 0 ? 1.05 : 1 / 1.05;
        double newScale = superAffine.getScaleX() * zoom;
        if (newScale < MIN_ZOOM || newScale > MAX_ZOOM) return;
        superAffine
            .prependTranslation(-event.getX(), -event.getY())
            .prependScale(zoom, zoom)
            .prependTranslation(event.getX(), event.getY());
        dirty = true;
    }

    private void zoomAtCenter(double factor) {
        double newScale = superAffine.getScaleX() * factor;
        if (newScale < MIN_ZOOM || newScale > MAX_ZOOM) return;
        double cx = getWIDTH() / 2.0;
        double cy = getHEIGHT() / 2.0;
        superAffine
                .prependTranslation(-cx, -cy)
                .prependScale(factor, factor)
                .prependTranslation(cx, cy);
        drawAndRender();
    }

    private void handleMouseMove(MouseEvent e) {

        java.awt.geom.Point2D awtPoint = superAffine.inverseTransform(e.getX(), e.getY());

        // Convert to Javafx Point2D for UI usage
        javafx.geometry.Point2D p = new javafx.geometry.Point2D(
                awtPoint.getX(),
                awtPoint.getY()
        );

        mouseX = p.getX() / LON_SCALE;
        mouseY = p.getY();
    }

    private void handleMouseHoverLabel(MouseEvent e, Label hoverLabel) {
        double lon = mouseX;
        double lat = mouseY;

        if(showLonLat.isSelected()) {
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

    private void handleRouteModeMousePressed(MouseEvent event) {
        if(!routeMode) return;

        OsmNode nearest = nodeTree.nearestSearch(mouseX,mouseY);

        if(nearest == null) {
            terminal.setText("No nearest node found");
            return;
        }
        if(nearest.submerged){
            terminal.setText("Node is submerged");
            return;
        }

        if(startNode == null) {
            startNode = nearest;
            drawAndRender();
            terminal.setText("Start node:" + startNode.getId());

        } else if(endNode == null) {
            endNode = nearest;
            terminal.setText("End node:" + endNode.getId());
            computeRoad();
        }
    }

    private void recomputeRoad() {
        if(startNode == null || endNode == null) return;
        if(startNode.submerged ||  endNode.submerged) {
            route = null;
            terminal.setText("Start or end is submerged");
            drawAndRender();
            return;
        }
        terminal.setText("recomputing road");
        computeRoad();
    }

    private void computeRoad(){
        if(startNode == null || endNode == null) return;
        terminal.setText("Computing Route");

        // Build the graph
        OsmGraphBuilder builder = new OsmGraphBuilder(result);
        EdgeWeightedDigraph graph = builder.buildGraph();

        // Wrap it in a RoadNetwork
        RoadNetwork rn = new RoadNetwork();
        rn.graph = graph;
        rn.osmIdToIndex = builder.getOsmIdToIndex();
        rn.indexToNode = builder.getIndexToNode();

        Routefinder routefinder = new Routefinder(rn);
        route = routefinder.findRoute(startNode.getId(), endNode.getId());
        System.out.println("Start id: " + startNode.getId());
        System.out.println("End id: " + endNode.getId());
        if(route == null || route.isEmpty()){
            terminal.setText("No route found");
        } else {
            terminal.setText("Route found, Grab a Beer");
        }
        enableNormalMouseHandlers();
        routeModeToggleButton.setSelected(false);
        drawAndRender();

    }

    private void enableNormalMouseHandlers(){
        mouseEventComponent.setOnMousePressed(this::handleMousePressed);
        mouseEventComponent.setOnMouseDragged(this::handleMouseDragged);
    }

    private void enableRouteModeMouseHandlers(){
        mouseEventComponent.setOnMousePressed(this::handleRouteModeMousePressed);
        mouseEventComponent.setOnMouseDragged(null);
    }

    private BBox getVisibleArea() {

        if (!showVisualBox.isSelected()) {
            java.awt.geom.Point2D p1 = superAffine.inverseTransform(0, 0);
            java.awt.geom.Point2D p2 = superAffine.inverseTransform(getWIDTH(), 0);
            java.awt.geom.Point2D p3 = superAffine.inverseTransform(getWIDTH(), getHEIGHT());
            java.awt.geom.Point2D p4 = superAffine.inverseTransform(0, getHEIGHT());

            double minLat = Math.min(Math.min(p1.getY(), p2.getY()), Math.min(p3.getY(), p4.getY()));
            double maxLat = Math.max(Math.max(p1.getY(), p2.getY()), Math.max(p3.getY(), p4.getY()));
            double minLon = Math.min(Math.min(p1.getX(), p2.getX()), Math.min(p3.getX(), p4.getX())) / LON_SCALE;
            double maxLon = Math.max(Math.max(p1.getX(), p2.getX()), Math.max(p3.getX(), p4.getX())) / LON_SCALE;

            return new BBox(minLat, maxLat, minLon, maxLon);
        }

        double queryWidth = getWIDTH() * visibleAreaFactor;
        double queryHeight = getHEIGHT() * visibleAreaFactor;

        double left = (getWIDTH() - queryWidth) / 2.0;
        double right = left + queryWidth;
        double top = (getHEIGHT() - queryHeight) / 2.0;
        double bottom = top + queryHeight;

        java.awt.geom.Point2D p1 = superAffine.inverseTransform(left, top);
        java.awt.geom.Point2D p2 = superAffine.inverseTransform(right, top);
        java.awt.geom.Point2D p3 = superAffine.inverseTransform(right, bottom);
        java.awt.geom.Point2D p4 = superAffine.inverseTransform(left, bottom);

        double minLat = Math.min(Math.min(p1.getY(), p2.getY()), Math.min(p3.getY(), p4.getY()));
        double maxLat = Math.max(Math.max(p1.getY(), p2.getY()), Math.max(p3.getY(), p4.getY()));
        double minLon = Math.min(Math.min(p1.getX(), p2.getX()), Math.min(p3.getX(), p4.getX())) / LON_SCALE;
        double maxLon = Math.max(Math.max(p1.getX(), p2.getX()), Math.max(p3.getX(), p4.getX())) / LON_SCALE;

        return new BBox(minLat, maxLat, minLon, maxLon);
    }


    private void buildNodeTree(){
        //add KDTree for points in route
        List<KDNode<OsmNode>> nodes = new ArrayList<>();

        for(OsmWay road : result.getRoads()){
            for(OsmNode node : road.getNodes()){
                if(!node.submerged){
                    nodes.add(new KDNode<>(node.getLon(), node.getLat(),node,true));
                }
            }
        }
        nodeTree = new BalancedKDTree<>();
        nodeTree.setRoot(nodeTree.buildBalanced(nodes,0));
    }
    private void reloadMap(String oldMap){
        startNode = null;
        endNode = null;
        route = null;
        waterLevelSlider.setValue(0);

        superAffine.reset();
        loadMap();
        drawAndRender();

        terminal.setText("Loaded: " + currentMap);

        try{
            superAffine.reset();
            loadMap();
            drawAndRender();
            terminal.setText("Loaded: " + currentMap);
        } catch(Exception e){
            currentMap = oldMap;
            loadMap();
            drawAndRender();
            terminal.setText("Error loading Map");
            System.out.println(e.getMessage());
        }
    }

    private void drawPin(Graphics2D gc, OsmNode node, Color color) {
        double x = node.getLon() * LON_SCALE;
        double y = node.getLat();

        double scale = superAffine.getScaleX();
        double size = 15.0 / scale;
        double stroke = 3.0 / scale;

        java.awt.geom.Ellipse2D.Double circle =
                new java.awt.geom.Ellipse2D.Double(
                        x - size / 2,
                        y - size / 2,
                        size,
                        size
                );

        gc.setColor(color);
        gc.fill(circle);

        gc.setColor(Color.BLACK);
        gc.setStroke(new BasicStroke((float) stroke));
        gc.draw(circle);
    }

    private void drawKDTree(Graphics2D gc, KDNode<OsmNode> node,double minX, double minY, double maxX, double maxY){
        if(node == null) return;
        double x = node.getX();
        double y = node.getY();

        gc.setStroke(new BasicStroke(0.01f / (float) superAffine.getScaleX()));
        // Draws either vertical or horizontal
        if(node.isVertical()){
            // Draw vertical line
            //gc.setColor(new Color(0,0,150,40));
            gc.setColor(Color.RED);
            gc.draw(new java.awt.geom.Line2D.Double(x*LON_SCALE, minY, x*LON_SCALE, maxY));

            // recursion on both sides.
            drawKDTree(gc,node.getLeft(),minX,minY,x,maxY);

            drawKDTree(gc,node.getRight(),x,minY,maxX,maxY);
        } else{
            // Drawn horizontal line
            //gc.setColor(new Color(150,0,0,40));
            gc.setColor(Color.BLUE);
            gc.draw(new java.awt.geom.Line2D.Double(minX*LON_SCALE, y, maxX*LON_SCALE, y));

            drawKDTree(gc,node.getLeft(),minX,minY,maxX,y);

            drawKDTree(gc,node.getRight(),minX,y,maxX,maxY);

        }
    }
}
