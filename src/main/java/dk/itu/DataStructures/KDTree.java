package dk.itu.DataStructures;

public class KDTree<T>{
    private KDNode<T> root;

    //Insert Point
    public void insert(double x,double y,T value){
        root = insertRecursive(root,x,y,value,0);
    }

    private KDNode<T> insertRecursive(KDNode<T> node, double x, double y, T value, int depth){
        if(node == null){
            boolean vertical = (depth % 2 == 0);
            return new KDNode<>(x,y,value,vertical);
        }
        // Switch between x and y layers
        boolean compareX = node.isVertical();
        if(compareX){
            if(x<node.x){
                node.left = insertRecursive(node.left,x,y,value,depth+1);
            } else {
                node.right = insertRecursive(node.right, x, y, value, depth + 1);
            }
        } else {
            if(y<node.y){
                node.left = insertRecursive(node.left,x,y,value,depth+1);
            } else {
                node.right = insertRecursive(node.right, x, y, value, depth + 1);
            }
        }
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
}
