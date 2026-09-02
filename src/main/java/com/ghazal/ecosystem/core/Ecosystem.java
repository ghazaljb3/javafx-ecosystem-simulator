package com.ghazal.ecosystem.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Owns the simulation board and applies one row-major turn per organism each day.
 */
public final class Ecosystem {
    private static final double MAX_INITIAL_DENSITY = 0.80;

    private final int rows;
    private final int columns;
    private final Random random;
    private final Organism[][] board;

    private int day;
    private int nextId;

    public Ecosystem(int rows, int columns) {
        this(rows, columns, new Random());
    }

    public Ecosystem(int rows, int columns, long seed) {
        this(rows, columns, new Random(seed));
    }

    private Ecosystem(int rows, int columns, Random random) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive.");
        }

        this.rows = rows;
        this.columns = columns;
        this.random = Objects.requireNonNull(random, "random");
        this.board = new Organism[rows][columns];
        clear();
    }

    public void initialize(int carnivores, int herbivores, int plants) {
        validatePopulation(carnivores, herbivores, plants);
        clear();

        List<Position> availablePositions = new ArrayList<>(capacity());
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                availablePositions.add(new Position(row, column));
            }
        }
        Collections.shuffle(availablePositions, random);

        int nextPosition = 0;
        nextPosition = placeMany(
                OrganismType.CARNIVORE, carnivores, availablePositions, nextPosition
        );
        nextPosition = placeMany(
                OrganismType.HERBIVORE, herbivores, availablePositions, nextPosition
        );
        placeMany(OrganismType.PLANT, plants, availablePositions, nextPosition);
    }

    public Organism placeOrganism(OrganismType type, Position position) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(position, "position");

        if (!isInside(position)) {
            throw new IllegalArgumentException("Position is outside the board.");
        }
        if (organismAt(position).isPresent()) {
            throw new IllegalArgumentException("Position is already occupied.");
        }

        Organism organism = createOrganism(type, position);
        board[position.row()][position.column()] = organism;
        return organism;
    }

    public void advanceDay() {
        List<Organism> turnOrder = organisms();

        for (Organism organism : turnOrder) {
            if (!isPresent(organism)) {
                continue;
            }

            if (organism instanceof Plant plant) {
                plant.grow();
            } else if (organism instanceof Animal animal) {
                takeTurn(animal);
            }
        }

        day++;
    }

    public Optional<Organism> organismAt(int row, int column) {
        return organismAt(new Position(row, column));
    }

    public Optional<Organism> organismAt(Position position) {
        Objects.requireNonNull(position, "position");
        if (!isInside(position)) {
            return Optional.empty();
        }
        return Optional.ofNullable(board[position.row()][position.column()]);
    }

    public List<Organism> organisms() {
        List<Organism> result = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if (board[row][column] != null) {
                    result.add(board[row][column]);
                }
            }
        }
        return List.copyOf(result);
    }

    public long count(OrganismType type) {
        return organisms().stream()
                .filter(organism -> organism.type() == type)
                .count();
    }

    public int rows() {
        return rows;
    }

    public int columns() {
        return columns;
    }

    public int day() {
        return day;
    }

    public int capacity() {
        return rows * columns;
    }

    public int maximumInitialPopulation() {
        return (int) Math.floor(capacity() * MAX_INITIAL_DENSITY);
    }

    public void clear() {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                board[row][column] = null;
            }
        }
        day = 0;
        nextId = 1;
    }

    private int placeMany(
            OrganismType type,
            int count,
            List<Position> positions,
            int startIndex
    ) {
        for (int index = 0; index < count; index++) {
            placeOrganism(type, positions.get(startIndex + index));
        }
        return startIndex + count;
    }

    private Organism createOrganism(OrganismType type, Position position) {
        int id = nextId++;
        return switch (type) {
            case CARNIVORE -> new Carnivore(id, position);
            case HERBIVORE -> new Herbivore(id, position);
            case PLANT -> new Plant(id, position);
        };
    }

    private void takeTurn(Animal animal) {
        if (!animal.isAlive()) {
            remove(animal);
            return;
        }

        eatAdjacentPrey(animal);
        move(animal);
    }

    private void eatAdjacentPrey(Animal animal) {
        for (Direction direction : Direction.values()) {
            Position preyPosition = animal.position().move(direction);
            Optional<Organism> possiblePrey = organismAt(preyPosition);

            if (possiblePrey.isPresent()
                    && possiblePrey.get().type() == animal.preyType()) {
                Organism prey = possiblePrey.get();
                board[preyPosition.row()][preyPosition.column()] = null;
                animal.changeEnergy(prey.energy());
                return;
            }
        }
    }

    private void move(Animal animal) {
        Position startingPosition = animal.position();

        for (Direction direction : animal.movementOrder()) {
            Position destination = startingPosition.move(direction);
            if (!isInside(destination) || organismAt(destination).isPresent()) {
                continue;
            }

            board[startingPosition.row()][startingPosition.column()] = null;
            board[destination.row()][destination.column()] = animal;
            animal.moveTo(destination);
            animal.completeMove(direction);

            if (!animal.isAlive()) {
                remove(animal);
            }
            return;
        }
    }

    private void remove(Organism organism) {
        if (isPresent(organism)) {
            Position position = organism.position();
            board[position.row()][position.column()] = null;
        }
    }

    private boolean isPresent(Organism organism) {
        Position position = organism.position();
        return isInside(position)
                && board[position.row()][position.column()] == organism;
    }

    private boolean isInside(Position position) {
        return position.row() >= 0
                && position.row() < rows
                && position.column() >= 0
                && position.column() < columns;
    }

    private void validatePopulation(int carnivores, int herbivores, int plants) {
        if (carnivores < 0 || herbivores < 0 || plants < 0) {
            throw new IllegalArgumentException("Organism counts cannot be negative.");
        }

        long total = (long) carnivores + herbivores + plants;
        if (total > maximumInitialPopulation()) {
            throw new IllegalArgumentException(
                    "Initial population cannot exceed "
                            + maximumInitialPopulation()
                            + " organisms."
            );
        }
    }
}
