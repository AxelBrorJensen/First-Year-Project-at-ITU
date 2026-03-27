package dk.itu.DataStructures;

import dk.itu.models.HeightCurve.BBox;
import dk.itu.models.HeightCurve.Coordinate;
import dk.itu.models.HeightCurve.HasBBox;

import java.util.ArrayList;
import java.util.List;

public class GridIndex<T extends HasBBox> {
    private final int gridSize;
    private final double minLat, maxLat, minLon, maxLon;
    private final List<T>[][] grid;

    public GridIndex(int gridSize, double minLat, double maxLat, double minLon, double maxLon) {
        this.gridSize = gridSize;
        this.minLat = minLat;
        this.maxLat = maxLat;
        this.minLon = minLon;
        this.maxLon = maxLon;

        grid = new ArrayList[gridSize][gridSize];
        for (int i = 0; i < gridSize; i++)
            for (int j = 0; j < gridSize; j++)
                grid[i][j] = new ArrayList<>();
    }

    private int toX(double lon) {
        return Math.min(gridSize - 1,
                Math.max(0, (int) ((lon - minLon) / (maxLon - minLon) * gridSize)));
    }

    private int toY(double lat) {
        return Math.min(gridSize - 1,
                Math.max(0, (int) ((lat - minLat) / (maxLat - minLat) * gridSize)));
    }

    public void insert(T obj) {
        BBox b = obj.getBBox();

        int x1 = toX(b.minLon);
        int x2 = toX(b.maxLon);
        int y1 = toY(b.minLat);
        int y2 = toY(b.maxLat);

        for (int x = x1; x <= x2; x++)
            for (int y = y1; y <= y2; y++)
                grid[x][y].add(obj);
    }

    public List<T> query(Coordinate p) {
        int x = toX(p.getLon());
        int y = toY(p.getLat());
        return grid[x][y];
    }
}
