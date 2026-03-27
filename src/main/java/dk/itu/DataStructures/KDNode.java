package dk.itu.DataStructures;

public class KDNode<T>{
    double x,y;
    T value;
    KDNode<T> left,right;
    KDNode(double x, double y, T value){
        this.x = x;
        this.y = y;
        this.value = value;
    }
}
