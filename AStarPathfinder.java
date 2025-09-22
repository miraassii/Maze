package org.example;

import java.util.*;

public class AStarPathfinder {

    public static List<Position> findPath(MazeGrid maze, TileSafetyChecker checker) {
        MazeTile[][] grid = maze.getGrid();
        Position start = maze.getStart();
        Position end = maze.getEnd();

        // Ensure start and end are always safe
        forceTileSafe(grid, start);
        forceTileSafe(grid, end);

        PriorityQueue<Node> openSet = new PriorityQueue<>();
        Set<Position> closedSet = new HashSet<>();
        Map<Position, Node> allNodes = new HashMap<>();

        Node startNode = new Node(start, null, 0, heuristic(start, end, grid));
        openSet.add(startNode);
        allNodes.put(start, startNode);

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            if (current.position.equals(end)) {
                return reconstructPath(current);
            }

            closedSet.add(current.position);

            for (Position neighborPos : getSafeNeighborsWithFallback(grid, current.position, end)) {
                if (closedSet.contains(neighborPos)) {
                    continue;
                }

                double movementCost = calculateMovementCost(grid, current.position, neighborPos);
                double g = current.gCost + movementCost;
                double h = heuristic(neighborPos, end, grid);

                Node existing = allNodes.get(neighborPos);
                if (existing == null || g < existing.gCost) {
                    Node neighborNode = new Node(neighborPos, current, g, h);
                    openSet.add(neighborNode);
                    allNodes.put(neighborPos, neighborNode);
                }
            }
        }

        return null; 
    }

    private static void forceTileSafe(MazeTile[][] grid, Position pos) {
        MazeTile tile = grid[pos.y][pos.x];
        tile.setType(MazeTile.TileType.GRASS);
        tile.setElevation(5);
        tile.setDistanceToObstacle(10);

    }

    private static List<Position> getSafeNeighborsWithFallback(MazeTile[][] grid, Position current, Position end) {
        List<Position> neighbors = TileSafetyChecker.getSafeNeighbors(grid, current);

        for (int[] dir : new int[][]{{0,1}, {1,0}, {0,-1}, {-1,0}}) {
            Position neighbor = new Position(current.x + dir[0], current.y + dir[1]);
            if (neighbor.equals(end)) {
                if (!neighbors.contains(end)) {
                    neighbors.add(end);
                }
                break;
            }
        }

        return neighbors;
    }

    private static double calculateMovementCost(MazeTile[][] grid, Position from, Position to) {
        double baseCost = 1.0;
        MazeTile fromTile = grid[from.y][from.x];
        MazeTile toTile = grid[to.y][to.x];

        double elevationCost = Math.max(0, toTile.getElevation() - fromTile.getElevation()) * 0.05;

        double waterPenalty = toTile.getType() == MazeTile.TileType.WATER ? 0.3 : 0;

        return baseCost + elevationCost + waterPenalty;
    }

    private static double heuristic(Position a, Position b, MazeTile[][] grid) {
        double distance = Math.abs(a.x - b.x) + Math.abs(a.y - b.y);

        MazeTile tile = grid[a.y][a.x];
        if (tile.getType() == MazeTile.TileType.WATER) {
            distance += 0.5;
        }

        return distance;
    }

    private static List<Position> reconstructPath(Node endNode) {
        LinkedList<Position> path = new LinkedList<>();
        Node current = endNode;
        while (current != null) {
            path.addFirst(current.position);
            current = current.parent;
        }
        return path;
    }

    static class Node implements Comparable<Node> {
        Position position;
        Node parent;
        double gCost;
        double hCost; 

        public Node(Position position, Node parent, double gCost, double hCost) {
            this.position = position;
            this.parent = parent;
            this.gCost = gCost;
            this.hCost = hCost;
        }

        public double fCost() {
            return gCost + hCost;
        }

        @Override
        public int compareTo(Node other) {
            int compare = Double.compare(this.fCost(), other.fCost());
            if (compare == 0) {
                return Double.compare(this.hCost, other.hCost);
            }
            return compare;
        }
    }
}