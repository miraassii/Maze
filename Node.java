package org.example;

public class Node implements Comparable<Node> {
    public Position position;
    public Node parent;
    public double gCost, hCost;

    public Node(Position position, Node parent, double gCost, double hCost) {
        this.position = position;
        this.parent = parent;
        this.gCost = gCost;
        this.hCost = hCost;
    }

    public double getFCost() {
        return gCost + hCost;
    }

    @Override
    public int compareTo(Node other) {
        return Double.compare(this.getFCost(), other.getFCost());
    }
}
