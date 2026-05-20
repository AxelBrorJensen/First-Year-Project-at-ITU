package dk.itu.KDTree;

import dk.itu.DataStructures.BalancedKDTree;
import dk.itu.DataStructures.KDNode;
import dk.itu.DataStructures.KDTree;
import dk.itu.models.HeightCurve.Coordinate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.Assert.*;

import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)

public class KDTreeTest {

    @Test
    public void searchTest(){
        KDTree<Integer> kdTree = new KDTree<>();
        List<Coordinate> coords = new ArrayList<>();
        coords.add(new Coordinate(1, 2));
        coords.add(new Coordinate(3, 4));
        coords.add(new Coordinate(5, 6));

        // TestCoordinates are added to the KDTree
        for(int i = 0; i < coords.size(); i++){
            kdTree.insert(coords.get(i).getLon(),coords.get(i).getLat(),i);
        }
        double qx = 2.9;
        double qy = 3.9;
        int kdResult = kdTree.nearestSearch(qx, qy);
        int bruteResult = bruteSearch(coords, qx, qy);

        //Checks if the result from KDTree matches the brute force one
        assertEquals(kdResult, bruteResult);
    }
    public int bruteSearch(List<Coordinate> list,double qx, double qy){
        // Finds the distance
        double bestDist = Double.POSITIVE_INFINITY;
        int bestIndex = -1;
        for(int i = 0; i < list.size(); i++){

            Coordinate c = list.get(i);

            double dx = c.getLon() - qx;
            double dy = c.getLat() - qy;

            // squared distance
            double dist = dx * dx + dy * dy;

            if(dist < bestDist){
                bestDist = dist;
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    @Test
    public void badInsertionTest(){
        KDTree<Integer> kdTree = new KDTree<>();
        for(int i = 0; i < 100; i++){
            kdTree.insert(i,i,i);
        }
        int depth = kdTree.getDepth();
        // Checks if the depth is less than 50. If it is, that means that the KDTree is unbalanced.
        assertTrue(depth > 50);
    }
    @Test
    public void badInsertionTestBalanced(){
        BalancedKDTree<Integer> kdTree = new BalancedKDTree<>();
        List<KDNode<Integer>> list = new ArrayList<>();
        for(int i = 0; i < 100; i++){
            list.add(new KDNode<Integer>(i,i,i,true));
        }
        kdTree.buildBalanced(list,0);
        int depth = kdTree.getDepth();
        // Checks if the depth is less than 50. If it is, that means that the KDTree is unbalanced.
        assertTrue(depth < 50);
    }
}
