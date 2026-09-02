# Ecosystem Simulator

[![Java CI](https://github.com/ghazaljb3/javafx-ecosystem-simulator/actions/workflows/ci.yml/badge.svg)](https://github.com/ghazaljb3/javafx-ecosystem-simulator/actions/workflows/ci.yml)

An interactive predator-prey ecosystem simulation built with Java 17 and JavaFX.

The application models plants, herbivores and carnivores on a configurable board. Each simulated day follows deterministic action rules for growth, eating, movement and energy loss, while the graphical interface displays the board and current population.

## Features

- Interactive 10x10 JavaFX board
- Configurable starting populations
- Input validation with an 80% initial-density limit
- Plant growth, herbivore feeding and carnivore predation
- Direction memory and prioritized movement
- Unique organism IDs, energy levels and cell details
- Deterministic seeded simulations for testing
- Automated JUnit tests and GitHub Actions CI

## Design

The simulation engine is independent from the JavaFX interface, which keeps the domain logic easy to test and extend.

~~~mermaid
classDiagram
    Organism <|-- Plant
    Organism <|-- Animal
    Animal <|-- Herbivore
    Animal <|-- Carnivore
    Ecosystem "1" o-- "*" Organism
    App --> Ecosystem
~~~

Movement shared by all animals is implemented once in the Animal and Ecosystem logic. Each concrete animal supplies only its starting energy, movement cost and prey type.

## Run the application

Requirements:

- JDK 17 or newer
- Apache Maven 3.9 or newer

~~~bash
git clone https://github.com/ghazaljb3/javafx-ecosystem-simulator.git
cd javafx-ecosystem-simulator
mvn javafx:run
~~~

## Run the tests

~~~bash
mvn test
~~~

## Simulation rules

Each organism acts at most once per day in row-major order:

1. Plants gain 10 energy.
2. Animals check whether they are alive.
3. Herbivores eat adjacent plants; carnivores eat adjacent herbivores.
4. Animals try their previous direction first, then continue through down, left, up and right.
5. Successful movement costs energy. An animal is removed when its energy reaches zero.

## Background

This independent portfolio project was inspired by an object-oriented programming course exercise and was redesigned with a new structure, interface, build configuration and automated test suite.

## Author

Ghazal Jabareen
