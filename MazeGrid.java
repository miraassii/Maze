package org.example;

import java.util.*;

public class MazeGrid {
    private final MazeTile[][] grid;
    private final int width;
    private final int height;
    private Position start;
    private Position end;
    private final Random random = new Random();

    public MazeGrid(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new MazeTile[height][width];
        generateMaze();
        calculateObstacleDistances();
        setRandomStartAndEnd();
    }

    private void generateMaze() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double rand = random.nextDouble();
                MazeTile.TileType type;
                if (rand < 0.1) {
                    type = MazeTile.TileType.OBSTACLE;
                } else if (rand < 0.3) {
                    type = MazeTile.TileType.WATER;
                } else {
                    type = MazeTile.TileType.GRASS;
                }
                grid[y][x] = new MazeTile(type, random.nextInt(11), 0);
            }
        }
    }

    public void calculateObstacleDistances() {
        // First pass: identify all obstacles
        List<Position> obstacles = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (grid[y][x].getType() == MazeTile.TileType.OBSTACLE) {
                    obstacles.add(new Position(x, y));
                    grid[y][x].setDistanceToObstacle(0); // Obstacles have distance 0
                }
            }
        }

        // Second pass: calculate distances for non-obstacle tiles
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (grid[y][x].getType() != MazeTile.TileType.OBSTACLE) {
                    int minDist = Integer.MAX_VALUE;
                    for (Position obs : obstacles) {
                        // Manhattan distance calculation
                        int dist = Math.abs(x - obs.x) + Math.abs(y - obs.y);
                        minDist = Math.min(minDist, dist);
                    }
                    grid[y][x].setDistanceToObstacle(minDist);
                }
            }
        }
    }

    private void setRandomStartAndEnd() {
        this.start = findRandomWalkablePosition();
        do {
            this.end = findRandomWalkablePosition();
        } while (this.end.equals(this.start));
    }

    public void setStart(Position start) {
        validatePosition(start, "Start");
        this.start = start;
    }

    public void setEnd(Position end) {
        validatePosition(end, "End");
        this.end = end;
    }

    private void validatePosition(Position pos, String positionName) {
        if (!isValidPosition(pos)) {
            throw new IllegalArgumentException(positionName + " position is out of bounds");
        }
        if (!grid[pos.y][pos.x].isWalkable()) {
            throw new IllegalArgumentException(positionName + " position must be walkable");
        }
    }

    public void setTileType(Position position, MazeTile.TileType type) {
        if (!isValidPosition(position)) {
            throw new IllegalArgumentException("Invalid position");
        }

        MazeTile tile = grid[position.y][position.x];
        MazeTile.TileType oldType = tile.getType();
        tile.setType(type);

        // Update distances if changing to/from obstacle
        if ((oldType == MazeTile.TileType.OBSTACLE) != (type == MazeTile.TileType.OBSTACLE)) {
            if (type == MazeTile.TileType.OBSTACLE) {
                tile.setDistanceToObstacle(0);
            }
            calculateObstacleDistances();
        }
    }

    public void updateTileElevation(Position position, int elevation) {
        if (isValidPosition(position)) {
            grid[position.y][position.x].setElevation(elevation);
        }
    }

    private boolean isValidPosition(Position pos) {
        return pos != null && pos.x >= 0 && pos.x < width && pos.y >= 0 && pos.y < height;
    }

    private Position findRandomWalkablePosition() {
        Position pos;
        int attempts = 0;
        int maxAttempts = width * height * 2; // Prevent infinite loops

        do {
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            pos = new Position(x, y);
            attempts++;

            if (attempts >= maxAttempts) {
                throw new IllegalStateException("Could not find walkable position");
            }
        } while (!grid[pos.y][pos.x].isWalkable());

        return pos;
    }

    public List<Position> getSafeNeighbors(Position current, Perceptron safetyPerceptron) {
        List<Position> neighbors = new ArrayList<>();
        if (!isValidPosition(current)) return neighbors;

        int[][] directions = {{0,1},{1,0},{0,-1},{-1,0}}; // 4-directional movement

        for (int[] dir : directions) {
            int nx = current.x + dir[0];
            int ny = current.y + dir[1];

            if (isValidPosition(new Position(nx, ny))) {
                MazeTile tile = grid[ny][nx];
                if (tile.isWalkable() && isTileSafe(tile, safetyPerceptron)) {
                    neighbors.add(new Position(nx, ny));
                }
            }
        }
        return neighbors;
    }

    private boolean isTileSafe(MazeTile tile, Perceptron safetyPerceptron) {
        double[] features = {
                tile.getType() == MazeTile.TileType.WATER ? 1 : 0,
                tile.getElevation() / 10.0,
                tile.getDistanceToObstacle() / 10.0
        };
        return safetyPerceptron.predict(features) == 1;
    }

    // Getters
    public MazeTile[][] getGrid() { return grid; }
    public Position getStart() { return start; }
    public Position getEnd() { return end; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    // Helper method to check if path exists
    public boolean isPathPossible() {
        if (start == null || end == null) return false;
        return grid[start.y][start.x].isWalkable() && grid[end.y][end.x].isWalkable();
    }
}