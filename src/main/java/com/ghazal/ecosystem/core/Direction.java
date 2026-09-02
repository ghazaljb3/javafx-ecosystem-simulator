package com.ghazal.ecosystem.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Movement directions in the simulator's priority order.
 */
public enum Direction {
    DOWN(1, 0),
    LEFT(0, -1),
    UP(-1, 0),
    RIGHT(0, 1);

    private final int rowDelta;
    private final int columnDelta;

    Direction(int rowDelta, int columnDelta) {
        this.rowDelta = rowDelta;
        this.columnDelta = columnDelta;
    }

    public int rowDelta() {
        return rowDelta;
    }

    public int columnDelta() {
        return columnDelta;
    }

    /**
     * Returns every direction once, beginning with this direction.
     */
    public List<Direction> cycle() {
        Direction[] directions = values();
        List<Direction> result = new ArrayList<>(directions.length);

        for (int offset = 0; offset < directions.length; offset++) {
            result.add(directions[(ordinal() + offset) % directions.length]);
        }

        return List.copyOf(result);
    }
}
