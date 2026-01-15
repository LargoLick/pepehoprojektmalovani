package com.example.editor;

import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.image.*;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class HelloController {

    @FXML
    private ImageView imageView;

    @FXML
    private Pane imageContainer;

    // nacitani ukladanai

    @FXML
    protected void onOpen() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Vyber obrázek");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Obrázky", "*.png", "*.jpg", "*.jpeg", "*.bmp")
        );
        File file = fileChooser.showOpenDialog(imageView.getScene().getWindow());
        if (file != null) {
            Image image = new Image(file.toURI().toString());
            imageView.setImage(image);
        }
    }

    @FXML
    protected void onSave() {
        Image image = imageView.getImage();
        if (image == null) {
            ukazAlert("Chyba", "Není žádný obrázek k uložení.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Uložit obrázek");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PNG obrázek", "*.png"),
                new FileChooser.ExtensionFilter("JPEG Obrázek", "*.jpg")
        );
        File file = fileChooser.showSaveDialog(imageView.getScene().getWindow());

        if (file != null) {
            try {
                // Javafx img na buffered img
                ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", file);
                ukazInfo("info", "Obrázek byl úspěšně uložen.");
            } catch (IOException e) {
                ukazAlert("Chyba, obrázek neuloěn", e.getMessage());
            }
        }
    }

    @FXML
    protected void onExit() {
        Platform.exit();
        System.exit(0);
    }

    // funkce

    // generovani rgb
    @FXML
    protected void onGenerateRGB() {
        int width = 600;
        int height = 600;
        WritableImage wImage = new WritableImage(width, height);
        PixelWriter writer = wImage.getPixelWriter();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                double r = (x % 256) / 255.0;
                double g = (y % 256) / 255.0;
                double b = ((x + y) % 256) / 255.0;
                writer.setColor(x, y, new Color(r, g, b, 1.0));
            }
        }
        imageView.setImage(wImage);
    }

    // negativ
    @FXML
    protected void onNegative() {
        Image original = imageView.getImage();
        if (original == null) return;

        int w = (int) original.getWidth();
        int h = (int) original.getHeight();
        WritableImage newImage = new WritableImage(w, h);
        PixelReader reader = original.getPixelReader();
        PixelWriter writer = newImage.getPixelWriter();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = reader.getColor(x, y);
                // inverze = 1.0 - hodnota
                writer.setColor(x, y, new Color(1.0 - c.getRed(), 1.0 - c.getGreen(), 1.0 - c.getBlue(), c.getOpacity()));
            }
        }
        imageView.setImage(newImage);
    }

    // cerna a bila
    @FXML
    protected void onThreshold() {
        Image original = imageView.getImage();
        if (original == null) return;

        int w = (int) original.getWidth();
        int h = (int) original.getHeight();
        WritableImage newImage = new WritableImage(w, h);
        PixelReader reader = original.getPixelReader();
        PixelWriter writer = newImage.getPixelWriter();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = reader.getColor(x, y);
                // jas
                double brightness = (c.getRed() + c.getGreen() + c.getBlue()) / 3.0;
                // rozhodnuti
                if (brightness > 0.5) {
                    writer.setColor(x, y, Color.WHITE);
                } else {
                    writer.setColor(x, y, Color.BLACK);
                }
            }
        }
        imageView.setImage(newImage);
    }

    // about info
    @FXML
    protected void onAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("O aplikaci");
        alert.setHeaderText("Projekt editor Obrázků");
        alert.setContentText("\nCermak, Farmacka, Matula, Janecka");
        alert.showAndWait();
    }


    private void ukazAlert(String titulek, String zprava) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulek);
        alert.setContentText(zprava);
        alert.showAndWait();
    }

    private void ukazInfo(String titulek, String zprava) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulek);
        alert.setContentText(zprava);
        alert.showAndWait();
    }
}