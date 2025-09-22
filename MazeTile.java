package org.example;

public class MazeTile {
    public enum TileType { GRASS, WATER, OBSTACLE }

    private TileType type;
    private int elevation;
    private int distanceToObstacle;
    private boolean isSafe;
    private boolean isStart;
    private boolean isEnd;

    public MazeTile(TileType type, int elevation, int distanceToObstacle) {
        setType(type);
        setElevation(elevation);
        setDistanceToObstacle(distanceToObstacle);
    }

    public void setType(TileType type) {
        this.type = type;
        if ((isStart || isEnd) && type == TileType.OBSTACLE) {
            this.type = TileType.GRASS; 
        }
    }

    public void setElevation(int elevation) {
        if (elevation < 0 || elevation > 10) {
            throw new IllegalArgumentException("Elevation must be between 0-10");
        }
        this.elevation = elevation;
    }

    public void setDistanceToObstacle(int distance) {
        if (distance < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        this.distanceToObstacle = distance;
    }

    public void markAsStart() {
        this.isStart = true;
        this.isEnd = false;
        forceSafe();
    }

    public void markAsEnd() {
        this.isEnd = true;
        this.isStart = false;
        forceSafe();
    }

    public void unmarkSpecial() {
        this.isStart = false;
        this.isEnd = false;
    }

    private void forceSafe() {
        if (type == TileType.OBSTACLE) {
            type = TileType.GRASS;
        }
        elevation = 5; 
        distanceToObstacle = 10; 
        isSafe = true;
    }

    public void updateSafety(Perceptron safetyPerceptron) {
        if (isStart || isEnd) {
            isSafe = true;
            return;
        }

        if (type == TileType.OBSTACLE) {
            isSafe = false;
        } else {
            double[] features = {
                    type == TileType.WATER ? 1 : 0,
                    elevation / 10.0,
                    distanceToObstacle / 10.0
            };
            isSafe = safetyPerceptron.predict(features) == 1;
        }
    }

    public TileType getType() { return type; }
    public int getElevation() { return elevation; }
    public int getDistanceToObstacle() { return distanceToObstacle; }
    public boolean isSafe() { return isSafe; }
    public boolean isStart() { return isStart; }
    public boolean isEnd() { return isEnd; }
    public boolean isWalkable() { return type != TileType.OBSTACLE; }

    @Override
    public String toString() {
        String special = isStart ? "S" : isEnd ? "E" : "";
        return String.format("%s%s[↑%d →%d %s]",
                special, type, elevation, distanceToObstacle,
                isSafe ? "✓" : "✗");
    }
}