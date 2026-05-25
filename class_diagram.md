# Class Diagram — BFST2026 Group 02

```mermaid
classDiagram
    direction TB

    %% ─────────────────────────────────────────
    %% INTERFACES
    %% ─────────────────────────────────────────
    class HasBBox {
        <<interface>>
        +getBBox() BBox
    }
    class Drawable {
        <<interface>>
        +draw(Graphics2D)
    }
    class MapDataLoader {
        <<interface>>
        +load() LoadedMapData
    }

    %% ─────────────────────────────────────────
    %% ABSTRACT CLASSES
    %% ─────────────────────────────────────────
    class OsmElement {
        <<abstract>>
        -long id
        +getId() long
    }
    class FileParser {
        <<abstract>>
        +parse()
    }
    class DrawingApp {
        <<abstract>>
        -int width
        -int height
        #ImageView imageView
    }

    %% ─────────────────────────────────────────
    %% ROOT PACKAGE — dk.itu
    %% ─────────────────────────────────────────
    class Main {
        +main(args)
    }
    class App {
        -SuperAffine superAffine
        -MapRenderer mapRenderer
        -HcRendering hcRendering
        -ParserResult result
        -HeightCurveData hcd
        -OsmNode startNode
        -OsmNode endNode
        -BalancedKDTree~OsmNode~ nodeTree
        -boolean routeMode
    }
    class SuperAffine {
        +prependTranslation(x,y) SuperAffine
        +prependScale(x,y) SuperAffine
        +getStrokeBaseWidth() float
        +inverseTransform(x,y) Point2D
    }
    class Timer {
        -long start
        -long spent
        +start()
        +pause()
        +resume()
    }

    %% ─────────────────────────────────────────
    %% DATA STRUCTURES — dk.itu.DataStructures
    %% ─────────────────────────────────────────
    class BalancedKDTree~T~ {
        -KDNode~T~ root
        -List~KDNode~T~~ nodes
        +build(points)
        +nearestNeighbour(x,y) T
    }
    class KDTree~T~ {
        -KDNode~T~ root
        +insert(x,y,value)
        +nearestNeighbour(x,y) T
    }
    class KDNode~T~ {
        -double x
        -double y
        -boolean vertical
        -KDNode~T~ left
        -KDNode~T~ right
        -T value
    }
    class QuadTree {
        -BBox bounds
        -List~RenderItem~ items
        -QuadTree northWest
        -QuadTree northEast
        -QuadTree southWest
        -QuadTree southEast
        +insert(item) bool
        +query(bbox) List~RenderItem~
    }
    class RenderItem {
        +OsmWay way
        +Style style
        +double minZoom
        -BBox bbox
        +getBBox() BBox
    }
    class GridIndex~T~ {
        -int gridSize
        -double minLat
        -double maxLat
        -double minLon
        -double maxLon
        +insert(item)
        +query(bbox) List~T~
    }
    class Style {
        +Color color
        +Integer width
        +boolean visible
        +boolean dashed
        +double minZoom
    }

    %% ─────────────────────────────────────────
    %% IO — dk.itu.io
    %% ─────────────────────────────────────────
    class BinaryMapLoader {
        -String filepath
        +load() LoadedMapData
    }
    class BinaryMapWriter {
        +write(data, path)
    }
    class ResourceMapLoader {
        -String mapname
        +load() LoadedMapData
    }
    class LoadedMapData {
        -ParserResult parserResult
        -HashMap~Long,OsmNode~ osmNodeMap
        -HashMap~Long,OsmWay~ osmWayMap
        -HashMap~Long,OsmRelation~ osmRelationMap
        -List~Double~ boundingBox
        -HeightCurveData heightCurveData
    }

    %% ─────────────────────────────────────────
    %% PARSERS — dk.itu.parser
    %% ─────────────────────────────────────────
    class OsmParser {
        -String fileName
        -HashMap~Long,OsmNode~ osmNodeMap
        -HashMap~Long,OsmWay~ osmWayMap
        -HashMap~Long,OsmRelation~ osmRelationMap
        -ParserResult result
        +parse()
    }
    class HcParser {
        -String fileName
        -HashMap~Long,OsmNode~ osmNodeMap
        +parse() HeightCurveData
    }
    class ParserResult {
        -List~OsmNode~ nodes
        -List~OsmWay~ ways
        -List~OsmRelation~ relations
        -HashMap~Long,OsmNode~ osmNodeMap
        -HashMap~Long,OsmWay~ osmWayMap
    }

    %% ─────────────────────────────────────────
    %% RENDERING — dk.itu.Rendering
    %% ─────────────────────────────────────────
    class MapRenderer {
        -QuadTree roads
        -QuadTree water
        -QuadTree waterways
        -QuadTree coastline
        -QuadTree forest
        -QuadTree beach
        -QuadTree buildings
        -BBox worldBounds
        +render(g, transform, zoom)
    }
    class HcRendering {
        -HeightCurveData data
        -HeightCurve sea
        -double sealevel
        -BBox viewBbox
        +render(g, transform)
        +setSealevel(level)
    }
    class StyleResolver {
        +resolve(way) Style
    }

    %% ─────────────────────────────────────────
    %% TEST MAPS — dk.itu.TestMaps
    %% ─────────────────────────────────────────
    class HcTestMap {
        -HeightCurveData data
        -HcRendering renderer
        -SuperAffine transform
        +run()
    }
    class TestMap {
        -MapRenderer renderer
        -SuperAffine transform
    }

    %% ─────────────────────────────────────────
    %% PATHFINDING — dk.itu.models.Pathfinding
    %% ─────────────────────────────────────────
    class Routefinder {
        -RoadNetwork rn
        +findRoute(startId, endId) List~OsmNode~
    }
    class RoadNetwork {
        +EdgeWeightedDigraph graph
        +HashMap~Long,Integer~ osmIdToIndex
        +ArrayList~OsmNode~ indexToNode
        +double maxSpeedKmh
    }
    class OsmGraphBuilder {
        -EdgeWeightedDigraph graph
        +buildGraph() EdgeWeightedDigraph
        +getIndexToNode() ArrayList~OsmNode~
        +getOsmIdToIndex() HashMap~Long,Integer~
    }
    class DijkstraSP {
        -EdgeWeightedDigraph g
        -int source
        -double[] distTo
        -DirectedEdge[] edgeTo
        +pathTo(v) List~DirectedEdge~
        +hasPathTo(v) bool
    }
    class AStar {
        -EdgeWeightedDigraph g
        -int source
        -double[] distTo
        -DirectedEdge[] edgeTo
        -ArrayList~OsmNode~ nodes
        -double targetLat
        -double targetLon
        +pathTo(v) List~DirectedEdge~
        +hasPathTo(v) bool
    }
    class EdgeWeightedDigraph {
        -ArrayList~DirectedEdge~[] adj
        +addEdge(e)
        +adj(v) Iterable~DirectedEdge~
    }
    class DirectedEdge {
        -int tail
        -int head
        -double weight
        +from() int
        +to() int
        +weight() double
    }

    %% ─────────────────────────────────────────
    %% OSM MODELS — dk.itu.models.OsmModels
    %% ─────────────────────────────────────────
    class OsmNode {
        -double lat
        -double lon
        +boolean submerged
        +getLat() double
        +getLon() double
    }
    class OsmWay {
        -List~OsmNode~ nodes
        -HashMap~String,String~ tags
        -boolean isPolygon
        +getNodes() List~OsmNode~
        +getTag(key) String
    }
    class OsmRelation {
        -List~Member~ members
        -HashMap~String,String~ tags
        +getMembers() List~Member~
    }
    class Member {
        -OsmElement element
        -String role
        +getElement() OsmElement
        +getRole() String
    }

    %% ─────────────────────────────────────────
    %% HEIGHT CURVE MODELS — dk.itu.models.HeightCurve
    %% ─────────────────────────────────────────
    class BBox {
        +double minLat
        +double maxLat
        +double minLon
        +double maxLon
        +intersects(other) bool
        +contains(lat,lon) bool
    }
    class Coordinate {
        -double lat
        -double lon
    }
    class HeightCurve {
        -BBox bbox
        +FastPolygon fastPoly
        -List~OsmNode~ nodeReferences
        +getBBox() BBox
    }
    class HeightCurveData {
        +double minLat
        +double maxLat
        +double minLon
        +double maxLon
        +HeightCurve sea
        +List~HeightCurve~ curves
        +HeightCurve boundingBoxCurve
    }
    class FastPolygon {
        +double[] minY
        +double[] maxY
        +int n
        +contains(lat,lon) bool
    }

    %% ═════════════════════════════════════════
    %% RELATIONSHIPS
    %% ═════════════════════════════════════════

    %% ── Inheritance ──
    DrawingApp <|-- App
    FileParser  <|-- OsmParser
    FileParser  <|-- HcParser
    OsmElement  <|-- OsmNode
    OsmElement  <|-- OsmWay
    OsmElement  <|-- OsmRelation

    %% ── Interface realizations ──
    MapDataLoader  <|.. BinaryMapLoader
    MapDataLoader  <|.. ResourceMapLoader
    HasBBox        <|.. RenderItem
    HasBBox        <|.. HeightCurve

    %% ── App (root) ──
    App *-- SuperAffine
    App *-- MapRenderer
    App *-- HcRendering
    App o-- ParserResult
    App o-- HeightCurveData
    App o-- BalancedKDTree~OsmNode~
    App o-- OsmNode : startNode / endNode

    %% ── Data Structures ──
    BalancedKDTree~T~ *-- KDNode~T~
    KDTree~T~         *-- KDNode~T~
    KDNode~T~          o-- KDNode~T~ : left / right
    QuadTree *-- BBox
    QuadTree *-- RenderItem
    QuadTree  o-- QuadTree : children
    RenderItem *-- OsmWay
    RenderItem *-- Style
    RenderItem *-- BBox
    GridIndex~T~  --> HasBBox : T extends

    %% ── IO ──
    LoadedMapData *-- ParserResult
    LoadedMapData o-- HeightCurveData
    ResourceMapLoader --> OsmParser : creates
    ResourceMapLoader --> HcParser  : creates

    %% ── Parsers ──
    OsmParser *-- ParserResult
    OsmParser  o-- OsmNode
    OsmParser  o-- OsmWay
    OsmParser  o-- OsmRelation
    HcParser   o-- OsmNode
    ParserResult o-- OsmNode
    ParserResult o-- OsmWay
    ParserResult o-- OsmRelation

    %% ── Rendering ──
    MapRenderer *-- QuadTree
    MapRenderer *-- BBox
    HcRendering *-- HeightCurveData
    HcRendering  o-- HeightCurve
    HcRendering *-- BBox
    StyleResolver --> Style : produces

    %% ── TestMaps ──
    HcTestMap *-- HeightCurveData
    HcTestMap *-- HcRendering
    HcTestMap *-- SuperAffine
    TestMap   *-- MapRenderer
    TestMap   *-- SuperAffine

    %% ── Pathfinding ──
    Routefinder    *-- RoadNetwork
    Routefinder    --> AStar : uses
    RoadNetwork    *-- EdgeWeightedDigraph
    RoadNetwork     o-- OsmNode
    OsmGraphBuilder *-- EdgeWeightedDigraph
    OsmGraphBuilder --> ParserResult : reads
    DijkstraSP     *-- EdgeWeightedDigraph
    DijkstraSP      o-- DirectedEdge
    AStar          *-- EdgeWeightedDigraph
    AStar           o-- DirectedEdge
    AStar           o-- OsmNode
    EdgeWeightedDigraph *-- DirectedEdge

    %% ── OSM Models ──
    OsmWay     *-- OsmNode : nodes
    OsmRelation *-- Member
    Member      o-- OsmElement

    %% ── HeightCurve Models ──
    HeightCurve     *-- BBox
    HeightCurve     *-- FastPolygon
    HeightCurve      o-- OsmNode : nodeReferences
    HeightCurveData *-- HeightCurve
```
