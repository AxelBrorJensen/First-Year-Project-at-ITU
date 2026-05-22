package dk.itu.DataStructures;

public class KDNode<T>{
    double x,y;
    boolean vertical;
    T value;
    KDNode<T> left,right;
    public KDNode(double x, double y, T value, boolean vertical){
        this.x = x;
        this.y = y;
        this.value = value;
        this.vertical = vertical;
    }
    public double getX() {return x;}
    public double getY() {return y;}
    public boolean isVertical() {return vertical;}
    public KDNode<T> getLeft() {return left;}
    public KDNode<T> getRight() {return right;}
    public T getValue() {return value;}
}
