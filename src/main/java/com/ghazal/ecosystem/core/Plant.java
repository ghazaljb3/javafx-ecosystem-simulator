package com.ghazal.ecosystem.core;

public final class Plant extends Organism {
    private static final int INITIAL_ENERGY = 20;
    private static final int DAILY_GROWTH = 10;

    Plant(int id, Position position) {
        super(id, position, INITIAL_ENERGY);
    }

    @Override
    public OrganismType type() {
        return OrganismType.PLANT;
    }

    void grow() {
        changeEnergy(DAILY_GROWTH);
    }
}
