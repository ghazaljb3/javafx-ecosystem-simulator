package com.ghazal.ecosystem.core;

import java.util.List;

public abstract class Animal extends Organism {
    private Direction preferredDirection = Direction.DOWN;

    protected Animal(int id, Position position, int initialEnergy) {
        super(id, position, initialEnergy);
    }

    abstract OrganismType preyType();

    abstract int movementCost();

    final List<Direction> movementOrder() {
        return preferredDirection.cycle();
    }

    final void completeMove(Direction direction) {
        preferredDirection = direction;
        changeEnergy(-movementCost());
    }

    public final Direction preferredDirection() {
        return preferredDirection;
    }
}
