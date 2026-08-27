package com.agentarena.engine.pathfinding;

import java.util.ArrayList;
import java.util.List;

public class Grid {
    public enum CellType {
        EMPTY, WALL, START, GOAL, EXPLORED, PATH, MULTI_TARGET
    }

    private final int rows;
    private final int cols;
    private final CellType[][] cells;
    private int startRow = 1, startCol = 1;
    private int goalRow, goalCol;
    private final List<int[]> targets = new ArrayList<>();

    public Grid(int rows, int cols) {
        if (rows < 4 || cols < 4) {
            throw new IllegalArgumentException("Grid must be at least 4 x 4.");
        }
        this.rows = rows;
        this.cols = cols;
        this.cells = new CellType[rows][cols];
        this.goalRow = rows - 2;
        this.goalCol = cols - 2;
        reset();
    }

    public void reset() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c] = CellType.EMPTY;
            }
        }
        cells[startRow][startCol] = CellType.START;
        cells[goalRow][goalCol] = CellType.GOAL;
        targets.clear();
    }

    public void clearPath() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (cells[r][c] == CellType.EXPLORED || cells[r][c] == CellType.PATH) {
                    cells[r][c] = CellType.EMPTY;
                }
            }
        }
    }

    public void addTarget(int r, int c) {
        if (r >= 0 && r < rows && c >= 0 && c < cols && cells[r][c] == CellType.EMPTY) {
            cells[r][c] = CellType.MULTI_TARGET;
            targets.add(new int[]{r, c});
        }
    }

    public void removeTargets() {
        for (int[] t : targets) {
            if (cells[t[0]][t[1]] == CellType.MULTI_TARGET) {
                cells[t[0]][t[1]] = CellType.EMPTY;
            }
        }
        targets.clear();
    }

    public List<int[]> getTargets() {
        List<int[]> copy = new ArrayList<>(targets.size());
        for (int[] target : targets) {
            copy.add(target.clone());
        }
        return copy;
    }

    public CellType getCell(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) return CellType.WALL;
        return cells[r][c];
    }

    public void setCell(int r, int c, CellType type) {
        if (r >= 0 && r < rows && c >= 0 && c < cols) {
            cells[r][c] = type;
        }
    }

    public void toggleWall(int r, int c) {
        if (r >= 0 && r < rows && c >= 0 && c < cols) {
            if (cells[r][c] == CellType.EMPTY) {
                cells[r][c] = CellType.WALL;
            } else if (cells[r][c] == CellType.WALL) {
                cells[r][c] = CellType.EMPTY;
            }
        }
    }

    public void setWall(int r, int c) {
        if (r >= 0 && r < rows && c >= 0 && c < cols) {
            if (cells[r][c] == CellType.EMPTY) {
                cells[r][c] = CellType.WALL;
            }
        }
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public int getStartRow() { return startRow; }
    public int getStartCol() { return startCol; }
    public int getGoalRow() { return goalRow; }
    public int getGoalCol() { return goalCol; }

    public void setStart(int r, int c) {
        validateEndpoint(r, c);
        cells[startRow][startCol] = CellType.EMPTY;
        startRow = r;
        startCol = c;
        cells[r][c] = CellType.START;
    }

    public void setGoal(int r, int c) {
        validateEndpoint(r, c);
        cells[goalRow][goalCol] = CellType.EMPTY;
        goalRow = r;
        goalCol = c;
        cells[r][c] = CellType.GOAL;
    }

    private void validateEndpoint(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            throw new IllegalArgumentException("Endpoint is outside the grid.");
        }
        if (cells[r][c] == CellType.WALL) {
            throw new IllegalArgumentException("Endpoint cannot be placed on a wall.");
        }
    }

    public boolean isWalkable(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) return false;
        return cells[r][c] != CellType.WALL;
    }

    public int[][] getNeighbors(int r, int c) {
        int[][] dirs = {{-1,0},{1,0},{0,-1},{0,1}};
        int count = 0;
        for (int[] d : dirs) {
            int nr = r + d[0], nc = c + d[1];
            if (isWalkable(nr, nc)) count++;
        }
        int[][] result = new int[count][2];
        int idx = 0;
        for (int[] d : dirs) {
            int nr = r + d[0], nc = c + d[1];
            if (isWalkable(nr, nc)) {
                result[idx][0] = nr;
                result[idx][1] = nc;
                idx++;
            }
        }
        return result;
    }
}
