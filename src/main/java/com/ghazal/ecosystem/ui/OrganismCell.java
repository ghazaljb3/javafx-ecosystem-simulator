package com.ghazal.ecosystem.ui;

import com.ghazal.ecosystem.core.Organism;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.util.function.Consumer;

public final class OrganismCell extends StackPane {
    private final Label symbol = new Label();
    private Organism organism;

    public OrganismCell(Consumer<Organism> onInspect) {
        setMinSize(48, 48);
        setPrefSize(48, 48);
        setMaxSize(48, 48);

        getStyleClass().add("board-cell");
        symbol.getStyleClass().add("organism-symbol");
        getChildren().add(symbol);

        setOnMouseClicked(event -> onInspect.accept(organism));
    }

    public void display(Organism organism) {
        this.organism = organism;
        getStyleClass().setAll("board-cell");

        if (organism == null) {
            symbol.setText("");
            setAccessibleText("Empty cell");
            return;
        }

        symbol.setText(organism.type().symbol());
        getStyleClass().add(organism.type().name().toLowerCase() + "-cell");
        setAccessibleText(
                organism.type().displayName()
                        + ", id " + organism.id()
                        + ", energy " + organism.energy()
        );
    }
}
