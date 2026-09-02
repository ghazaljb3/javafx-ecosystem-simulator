package com.ghazal.ecosystem;

import com.ghazal.ecosystem.core.Ecosystem;
import com.ghazal.ecosystem.core.Organism;
import com.ghazal.ecosystem.core.OrganismType;
import com.ghazal.ecosystem.ui.OrganismCell;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Objects;

public final class App extends Application {
    private static final int BOARD_ROWS = 10;
    private static final int BOARD_COLUMNS = 10;

    private final OrganismCell[][] cells =
            new OrganismCell[BOARD_ROWS][BOARD_COLUMNS];

    private Ecosystem ecosystem = new Ecosystem(BOARD_ROWS, BOARD_COLUMNS);
    private Label dayLabel;
    private Label populationLabel;
    private Button nextDayButton;
    private TextField carnivoreField;
    private TextField herbivoreField;
    private TextField plantField;

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        root.setTop(createHeader());
        root.setCenter(createBoardSection());
        root.setBottom(createControls());

        Scene scene = new Scene(root, 820, 790);
        scene.getStylesheets().add(
                Objects.requireNonNull(
                        getClass().getResource("/styles.css"),
                        "styles.css"
                ).toExternalForm()
        );

        stage.setTitle("Ecosystem Simulator");
        stage.setMinWidth(720);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();

        refreshView();
    }

    private VBox createHeader() {
        Label title = new Label("Ecosystem Simulator");
        title.getStyleClass().add("title");

        Label subtitle = new Label(
                "Explore how plants, herbivores and carnivores interact over time."
        );
        subtitle.getStyleClass().add("subtitle");

        VBox header = new VBox(5, title, subtitle);
        header.getStyleClass().add("header");
        return header;
    }

    private VBox createBoardSection() {
        GridPane boardGrid = new GridPane();
        boardGrid.getStyleClass().add("board-grid");
        boardGrid.setAlignment(Pos.CENTER);

        for (int row = 0; row < BOARD_ROWS; row++) {
            for (int column = 0; column < BOARD_COLUMNS; column++) {
                OrganismCell cell = new OrganismCell(this::showOrganismDetails);
                cells[row][column] = cell;
                boardGrid.add(cell, column, row);
            }
        }

        HBox legend = new HBox(
                18,
                legendItem("P", "Plant", "legend-plant"),
                legendItem("H", "Herbivore", "legend-herbivore"),
                legendItem("C", "Carnivore", "legend-carnivore")
        );
        legend.setAlignment(Pos.CENTER);

        VBox section = new VBox(14, boardGrid, legend);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(18, 24, 8, 24));
        return section;
    }

    private HBox legendItem(String symbol, String name, String styleClass) {
        Label badge = new Label(symbol);
        badge.getStyleClass().addAll("legend-badge", styleClass);

        Label label = new Label(name);
        return new HBox(7, badge, label);
    }

    private VBox createControls() {
        carnivoreField = numericField("8");
        herbivoreField = numericField("16");
        plantField = numericField("28");

        HBox inputs = new HBox(
                14,
                labeledField("Carnivores", carnivoreField),
                labeledField("Herbivores", herbivoreField),
                labeledField("Plants", plantField)
        );
        inputs.setAlignment(Pos.CENTER_LEFT);

        Button newSimulationButton = new Button("New simulation");
        newSimulationButton.getStyleClass().add("primary-button");
        newSimulationButton.setOnAction(event -> startNewSimulation());

        nextDayButton = new Button("Next day");
        nextDayButton.setDisable(true);
        nextDayButton.setOnAction(event -> {
            ecosystem.advanceDay();
            refreshView();
        });

        dayLabel = new Label("Day 0");
        dayLabel.getStyleClass().add("day-label");

        populationLabel = new Label();
        populationLabel.getStyleClass().add("population-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox actions = new HBox(
                12,
                dayLabel,
                populationLabel,
                spacer,
                nextDayButton,
                newSimulationButton
        );
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox controls = new VBox(14, inputs, actions);
        controls.getStyleClass().add("control-card");
        BorderPane.setMargin(controls, new Insets(12, 24, 24, 24));
        return controls;
    }

    private VBox labeledField(String labelText, TextField field) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");

        VBox result = new VBox(5, label, field);
        HBox.setHgrow(result, Priority.ALWAYS);
        return result;
    }

    private TextField numericField(String initialValue) {
        TextField field = new TextField(initialValue);
        field.setPrefColumnCount(5);
        field.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,3}") ? change : null
        ));
        return field;
    }

    private void startNewSimulation() {
        try {
            int carnivores = parseCount(carnivoreField, "Carnivores");
            int herbivores = parseCount(herbivoreField, "Herbivores");
            int plants = parseCount(plantField, "Plants");

            ecosystem = new Ecosystem(
                    BOARD_ROWS,
                    BOARD_COLUMNS,
                    System.nanoTime()
            );
            ecosystem.initialize(carnivores, herbivores, plants);
            nextDayButton.setDisable(false);
            refreshView();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private int parseCount(TextField field, String fieldName) {
        if (field.getText().isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return Integer.parseInt(field.getText());
    }

    private void refreshView() {
        for (int row = 0; row < BOARD_ROWS; row++) {
            for (int column = 0; column < BOARD_COLUMNS; column++) {
                cells[row][column].display(
                        ecosystem.organismAt(row, column).orElse(null)
                );
            }
        }

        dayLabel.setText("Day " + ecosystem.day());
        populationLabel.setText(
                "P " + ecosystem.count(OrganismType.PLANT)
                        + "  |  H " + ecosystem.count(OrganismType.HERBIVORE)
                        + "  |  C " + ecosystem.count(OrganismType.CARNIVORE)
        );
    }

    private void showOrganismDetails(Organism organism) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Cell details");
        alert.setHeaderText(
                organism == null ? "Empty cell" : organism.type().displayName()
        );

        if (organism == null) {
            alert.setContentText("No organism currently occupies this cell.");
        } else {
            alert.setContentText(
                    "ID: " + organism.id()
                            + "\nEnergy: " + organism.energy()
                            + "\nPosition: row " + organism.position().row()
                            + ", column " + organism.position().column()
            );
        }
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Invalid simulation settings");
        alert.setHeaderText("The simulation could not start.");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
