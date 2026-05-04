package dk.itu.DataStructures;

import dk.itu.App;
import dk.itu.models.HeightCurve.BBox;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class QuadTree {
    private static final int CAPACITY = 16;

    private final BBox bounds;
    private final List<RenderItem> items = new ArrayList<>();

    private QuadTree northWest;
    private QuadTree northEast;
    private QuadTree southWest;
    private QuadTree southEast;

    private boolean divided = false;

    /*Opretter et nyt quadtree-node med et geografisk område.
    Det område bestemmer, hvilke RenderItems noden må indeholde.*/
    public QuadTree(BBox bounds) {
        this.bounds = bounds;
    }

    /*Prøver at indsætte items i quadtree,
    Hvis item passer helt inde i et child-område, og det er opdelt, bliver den indsat i et child område.
    Hvis noden ikke er fuldt bliver den lagt deri.
    Hvis noden er fuld, vil det blive oopdelt i 4 mindre omrpåder.*/
    public boolean insert(RenderItem item) {
        if (item == null || item.getBBox() == null || !bounds.intersects(item.getBBox())) {
            return false;
        }

        if (divided && insertIntoChild(item)) { return true; }

        if (items.size() < CAPACITY) {
            items.add(item);
            return true;
        }

        if (!divided) { subdivide(); }

        if (insertIntoChild(item)) { return true; }

        items.add(item);
        return true;
    }

    /* Metode til at hente alle RenderItems, som overlapper et søgeområde.
    Opretter en tom liste og kalder den rekursive query(...).*/
    public List<RenderItem> query(BBox range) {
        List<RenderItem> found = new ArrayList<>();
        query(range, found);
        return found;
    }
    /*Rekursiv hjælpe-metode.
    Stopper med det samme, hvis søgeområdet ikke overlapper nodens bounds.
    Gennemgår nodens egne items og tilføjer dem, hvis deres bbox overlapper range.
    Hvis noden har children, fortsætter den ned i dem.*/
    private void query(BBox range, List<RenderItem> found) {
        if (range == null || !bounds.intersects(range)) {
            return;
        }

        for (RenderItem item : items) {
            if (item.getBBox().intersects(range)) {
                found.add(item);
            }
        }

        if (!divided) {
            return;
        }

        northWest.query(range, found);
        northEast.query(range, found);
        southWest.query(range, found);
        southEast.query(range, found);
    }

    /*Prøver at indsætte et item i en child-node.
    Det sker kun, hvis item’s bbox ligger fuldstændigt inde i child-nodens område.
    Returnerer true, hvis indsættelsen lykkes.*/
    private boolean insertIntoChild(RenderItem item) {
        BBox box = item.getBBox();

        if (contains(northWest.bounds, box)) return northWest.insert(item);
        if (contains(northEast.bounds, box)) return northEast.insert(item);
        if (contains(southWest.bounds, box)) return southWest.insert(item);
        if (contains(southEast.bounds, box)) return southEast.insert(item);

        return false;
    }

    /*Tjekker om én bbox ligger helt inde i en anden.
    Bruges til at afgøre, om et item kan flyttes ned i et child-node.*/
    private boolean contains(BBox outer, BBox inner) {
        return inner.minLat >= outer.minLat
                && inner.maxLat <= outer.maxLat
                && inner.minLon >= outer.minLon
                && inner.maxLon <= outer.maxLon;
    }

    /*Deler den nuværende node i 4 mindre områder.
    Efter opdelingen prøver den at flytte eksisterende items ned i children, hvis de passer helt derned.
    Items som spænder over flere child-områder, bliver i parent-noden.*/
    private void subdivide() {
        double midLat = (bounds.minLat + bounds.maxLat) / 2.0;
        double midLon = (bounds.minLon + bounds.maxLon) / 2.0;

        northWest = new QuadTree(new BBox(midLat, bounds.maxLat, bounds.minLon, midLon));
        northEast = new QuadTree(new BBox(midLat, bounds.maxLat, midLon, bounds.maxLon));
        southWest = new QuadTree(new BBox(bounds.minLat, midLat, bounds.minLon, midLon));
        southEast = new QuadTree(new BBox(bounds.minLat, midLat, midLon, bounds.maxLon));

        divided = true;

        List<RenderItem> existing = new ArrayList<>(items);
        items.clear();
        for (RenderItem item : existing) {
            if (!insertIntoChild(item)) {
                items.add(item);
            }
        }
    }

    public void drawBounds(Graphics2D g) {
        drawBounds(g, 0);
    }

    public void drawBounds(Graphics2D g, int depth) {
        float stroke = (float) (0.00001 * (depth + 1));
        g.setStroke(new BasicStroke(stroke));
        g.setColor(Color.BLACK);

        double x = bounds.minLon * App.LON_SCALE;
        double y = bounds.minLat;
        double w = (bounds.maxLon - bounds.minLon) * App.LON_SCALE;
        double h = bounds.maxLat - bounds.minLat;

        g.draw(new java.awt.geom.Rectangle2D.Double(x, y, w, h));

        if (!divided) return;

        northWest.drawBounds(g, depth + 1);
        northEast.drawBounds(g, depth + 1);
        southWest.drawBounds(g, depth + 1);
        southEast.drawBounds(g, depth + 1);
    }
}
