package com.ghazal.ecosystem.core;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EcosystemTest {

    @Test
    void initializesExpectedPopulationAtDayZero() {
        Ecosystem ecosystem = new Ecosystem(10, 10, 7L);

        ecosystem.initialize(8, 16, 28);

        assertEquals(0, ecosystem.day());
        assertEquals(8, ecosystem.count(OrganismType.CARNIVORE));
        assertEquals(16, ecosystem.count(OrganismType.HERBIVORE));
        assertEquals(28, ecosystem.count(OrganismType.PLANT));
    }

    @Test
    void rejectsPopulationAboveEightyPercent() {
        Ecosystem ecosystem = new Ecosystem(10, 10, 7L);

        assertThrows(
                IllegalArgumentException.class,
                () -> ecosystem.initialize(30, 30, 21)
        );
    }

    @Test
    void assignsUniquePositiveIds() {
        Ecosystem ecosystem = new Ecosystem(4, 4, 7L);
        ecosystem.placeOrganism(OrganismType.CARNIVORE, new Position(0, 0));
        ecosystem.placeOrganism(OrganismType.HERBIVORE, new Position(1, 1));
        ecosystem.placeOrganism(OrganismType.PLANT, new Position(2, 2));

        Set<Integer> ids = new HashSet<>();
        ecosystem.organisms().forEach(organism -> {
            assertTrue(organism.id() > 0);
            ids.add(organism.id());
            assertNotNull(organism.position());
        });

        assertEquals(3, ids.size());
    }

    @Test
    void herbivoreEatsPlantThenMovesOnlyOnce() {
        Ecosystem ecosystem = new Ecosystem(3, 3, 7L);
        Herbivore herbivore = (Herbivore) ecosystem.placeOrganism(
                OrganismType.HERBIVORE,
                new Position(0, 0)
        );
        ecosystem.placeOrganism(OrganismType.PLANT, new Position(1, 0));

        ecosystem.advanceDay();

        assertEquals(1, ecosystem.day());
        assertEquals(0, ecosystem.count(OrganismType.PLANT));
        assertEquals(new Position(1, 0), herbivore.position());
        assertEquals(70, herbivore.energy());
    }

    @Test
    void plantGainsEnergyOncePerDay() {
        Ecosystem ecosystem = new Ecosystem(3, 3, 7L);
        Plant plant = (Plant) ecosystem.placeOrganism(
                OrganismType.PLANT,
                new Position(2, 2)
        );

        ecosystem.advanceDay();

        assertEquals(30, plant.energy());
    }

    @Test
    void animalFallsBackToNextAvailableDirection() {
        Ecosystem ecosystem = new Ecosystem(3, 3, 7L);
        Herbivore herbivore = (Herbivore) ecosystem.placeOrganism(
                OrganismType.HERBIVORE,
                new Position(1, 1)
        );
        ecosystem.placeOrganism(
                OrganismType.CARNIVORE,
                new Position(2, 1)
        );

        ecosystem.advanceDay();

        assertEquals(new Position(1, 0), herbivore.position());
        assertEquals(Direction.LEFT, herbivore.preferredDirection());
    }
}
