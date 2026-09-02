package com.ghazal.ecosystem.core;

public enum OrganismType {
    PLANT("Plant", "P"),
    HERBIVORE("Herbivore", "H"),
    CARNIVORE("Carnivore", "C");

    private final String displayName;
    private final String symbol;

    OrganismType(String displayName, String symbol) {
        this.displayName = displayName;
        this.symbol = symbol;
    }

    public String displayName() {
        return displayName;
    }

    public String symbol() {
        return symbol;
    }
}
