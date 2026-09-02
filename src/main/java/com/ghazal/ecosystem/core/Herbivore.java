package com.ghazal.ecosystem.core;

public final class Herbivore extends Animal {
    private static final int INITIAL_ENERGY = 60;
    private static final int MOVEMENT_COST = 10;

    Herbivore(int id, Position position) {
        super(id, position, INITIAL_ENERGY);
    }

    @Override
    public OrganismType type() {
        return OrganismType.HERBIVORE;
    }

    @Override
    OrganismType preyType() {
        return OrganismType.PLANT;
    }

    @Override
    int movementCost() {
        return MOVEMENT_COST;
    }
}
