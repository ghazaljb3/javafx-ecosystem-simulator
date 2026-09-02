package com.ghazal.ecosystem.core;

/**
 * Immutable row and column coordinates on an ecosystem board.
 */
public record Position(int row, int column) {

    public Position move(Direction direction) {
        return new Position(
                row + direction.rowDelta(),
                column + direction.columnDelta()
        );
    }
}
