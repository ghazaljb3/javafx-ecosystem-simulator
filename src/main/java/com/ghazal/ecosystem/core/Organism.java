package com.ghazal.ecosystem.core;

import java.util.Objects;

public abstract class Organism {
    private final int id;
    private Position position;
    private int energy;

    protected Organism(int id, Position position, int energy) {
        if (id <= 0) {
            throw new IllegalArgumentException("Organism id must be positive.");
        }
        if (energy < 0) {
            throw new IllegalArgumentException("Initial energy cannot be negative.");
        }

        this.id = id;
        this.position = Objects.requireNonNull(position, "position");
        this.energy = energy;
    }

    public final int id() {
        return id;
    }

    public final Position position() {
        return position;
    }

    public final int energy() {
        return energy;
    }

    public final boolean isAlive() {
        return energy > 0;
    }

    public abstract OrganismType type();

    final void moveTo(Position newPosition) {
        position = Objects.requireNonNull(newPosition, "newPosition");
    }

    final void changeEnergy(int amount) {
        energy += amount;
    }
}
