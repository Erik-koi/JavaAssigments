package com.example.virtualpet.view;

import com.example.virtualpet.controller.PetController;
import com.example.virtualpet.model.Pet;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.util.Objects;

public class VirtualPetView extends Application {
    private static final double CANVAS_WIDTH = 720;
    private static final double CANVAS_HEIGHT = 440;
    private static final double PET_SIZE = 76;

    private final Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
    private final PetController controller =
            new PetController(new Pet(CANVAS_WIDTH / 2, CANVAS_HEIGHT / 2));
    private Image petImage;

    @Override
    public void start(Stage stage) {
        petImage = new Image(Objects.requireNonNull(
                getClass().getResourceAsStream("/images/puppy.png"),
                "Could not load puppy image."));

        Label title = new Label("A Walk With Your Pet");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #354b37;");
        Label instructions = new Label("Move your mouse across the meadow to guide the puppy.");
        instructions.setStyle("-fx-font-size: 14px; -fx-text-fill: #5c715d;");

        VBox header = new VBox(7, title, instructions);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 18, 0));

        canvas.setOnMouseMoved(event -> controller.moveTowards(event.getX(), event.getY()));
        canvas.setOnMouseDragged(event -> controller.moveTowards(event.getX(), event.getY()));
        canvas.setOnMouseExited(event -> controller.stop());

        BorderPane root = new BorderPane(canvas);
        root.setTop(header);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f5f8ee;");

        Scene scene = new Scene(root);
        stage.setTitle("Virtual Pet");
        stage.setMinWidth(CANVAS_WIDTH + 64);
        stage.setMinHeight(CANVAS_HEIGHT + 120);
        stage.setScene(scene);
        stage.show();

        new AnimationTimer() {
            private long previousFrame;

            @Override
            public void handle(long now) {
                double elapsedSeconds = previousFrame == 0
                        ? 0
                        : (now - previousFrame) / 1_000_000_000.0;
                previousFrame = now;
                controller.update(elapsedSeconds);
                draw();
            }
        }.start();
    }

    private void draw() {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(javafx.scene.paint.Color.web("#dff2d8"));
        graphics.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        graphics.setStroke(javafx.scene.paint.Color.web("#c8e5c1"));
        graphics.setLineWidth(1);
        for (int x = 30; x < CANVAS_WIDTH; x += 48) {
            for (int y = 28; y < CANVAS_HEIGHT; y += 46) {
                graphics.strokeLine(x - 3, y + 3, x, y - 3);
                graphics.strokeLine(x, y - 3, x + 3, y + 3);
            }
        }

        graphics.setStroke(javafx.scene.paint.Color.web("#b6d6ad"));
        graphics.setLineWidth(3);
        graphics.strokeRoundRect(1.5, 1.5, CANVAS_WIDTH - 3, CANVAS_HEIGHT - 3, 24, 24);

        Pet pet = controller.getPet();
        graphics.drawImage(
                petImage,
                pet.getX() - PET_SIZE / 2,
                pet.getY() - PET_SIZE / 2,
                PET_SIZE,
                PET_SIZE);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
