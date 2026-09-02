package com.ghazal.ecosystem.core;

public final class Carnivore extends Animal {
    private static final int INITIAL_ENERGY = 40;
    private static final int MOVEMENT_COST = 15;

    Carnivore(int id, Position position) {
        super(id, position, INITIAL_ENERGY);
    }

    @Override
    public OrganismType type() {
        return OrganismType.CARNIVORE;
    }

    @Override
    OrganismType preyType() {
        return OrganismType.HERBIVORE;
    }

    @Override
    int movementCost() {
        return MOVEMENT_COST;
    }
}
