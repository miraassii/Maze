package org.example;

import java.util.ArrayList;
import java.util.List;

public class TileSafetyChecker {
    private static final double[] WEIGHTS = {-0.2, -0.8, 0.35, 0.5};

    public static boolean isSafe(boolean isWater, int elevation, int obstacleDistance) {
        double score = WEIGHTS[0] 
                + WEIGHTS[1] * (isWater ? 1 : 0)
                + WEIGHTS[2] * (elevation / 10.0)
                + WEIGHTS[3] * (obstacleDistance / 10.0);
        return score >= 0;
    }


    public static List<Position> getSafeNeighbors(MazeTile[][] grid, Position current) {
        List<Position> safeNeighbors = new ArrayList<>();
        int[][] directions = {{0,1}, {1,0}, {0,-1}, {-1,0}}; 

        for (int[] dir : directions) {
            int nx = current.x + dir[0];
            int ny = current.y + dir[1];

            if (nx >= 0 && nx < grid[0].length && ny >= 0 && ny < grid.length) {
                MazeTile tile = grid[ny][nx];
                if (tile.getType() != MazeTile.TileType.OBSTACLE &&
                        isSafe(
                                tile.getType() == MazeTile.TileType.WATER,
                                tile.getElevation(),
                                tile.getDistanceToObstacle()
                        )) {
                    safeNeighbors.add(new Position(nx, ny));
                }
            }
        }
        return safeNeighbors;
    }
}