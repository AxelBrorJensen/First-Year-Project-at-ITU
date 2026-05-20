package dk.itu.DataStructures;

import java.util.List;

public class BalancedKDTree<T>{
    private KDNode<T> root;
    private List<KDNode<T>> nodes;

    public KDNode<T> buildBalanced(List<KDNode<T>> points, int depth){
        if(points.isEmpty()) return null;
        // Either x or y based on modulo
        boolean compareX = (depth % 2 == 0);

        // Sort points by axes
        points.sort((a, b) -> {
            if (compareX) {
                return Double.compare(a.getX(), b.getX());
            } else {
                return Double.compare(a.getY(), b.getY());
            }
        });
        // mid value
        int mid = points.size() / 2;

        KDNode<T> node = points.get(mid);

        node.vertical = compareX;

        // Recursive building
        node.left = buildBalanced(points.subList(0, mid), depth + 1);
        node.right = buildBalanced(points.subList(mid + 1, points.size()), depth + 1);
        return node;
    }

    public T nearestSearch(double x,double y){
        return nearestRec(root,x,y,0,root).value;
    }

    private KDNode<T> nearestRec(KDNode<T> node,double x,double y,int depth,KDNode<T> best){
        if(node == null)return best;

        double nodeDistance = distTo(node,x,y);

        double bestDistance = distTo(best,x,y);

        if(nodeDistance<bestDistance)best = node;

        boolean compareX = (depth % 2 == 0);

        KDNode<T> good,bad;
        if((compareX && x<node.x) || (!compareX && y<node.y)){
            good = node.left;
            bad = node.right;
        } else {
            good = node.right;
            bad = node.left;
        }

        best = nearestRec(good,x,y,depth+1,best);

        double axisDist;
        if (compareX)
            axisDist = (node.x - x) * (node.x - x);
        else
            axisDist = (node.y - y) * (node.y - y);

        if (axisDist < distTo(best, x, y)) {
            best = nearestRec(bad, x, y, depth + 1, best);
        }
        return best;
    }
    // Euclidean distance
    private double distTo(KDNode<T> node,double x,double y){
        return (node.x - x)*(node.x - x) + (node.y - y)*(node.y - y);
    }
    public KDNode<T> getRoot() {
        return root;
    }

    public int getDepth(){
        return getDepthRecursive(root);
    }

    private int getDepthRecursive(KDNode<T> node){
        if(node == null) return 0;
        return 1 +  Math.max(getDepthRecursive(node.left),getDepthRecursive(node.right));
    }

    public void setRoot(KDNode<T> node) {
        this.root = node;
    }
}
