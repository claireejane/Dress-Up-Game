import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.*;

public class Dress_Up_Game extends Application {

    public static void main(String[] args) {
        launch(args);
    }
    
    private static final int canvasH = 500;
    private static final int canvasW = 500;
    private static final double headX = -20;
    private static final double headY = 100;

    private static final List<String> HAIR = List.of("hair_bald", "hair_claire", "hair_down", "hair_space_buns");
    private static final List<String> ACC = List.of("NONE", "bows_red", "bows_blue", "bows_black");
    private static final List<String> BOTTOMS = List.of("NONE", "pants_skirt", "pants_tiered_skirt", "pants_jorts", "pants_jeans");
    private static final List<String> TOPS = List.of("NONE", "shirt_white", "shirt_black", "shirt_tank_blue", "shirt_tank_white",
            "shirt_red_jacket_white", "shirt_red_jacket_black", "shirt_dress_blue", "shirt_dress_red", "shirt_dress_white");
    private static final List<String> SHOES = List.of("NONE", "shoes_flats", "shoes_adidas", "shoes_tevas", "shoes_red_boots", "shoes_brown_boots");

    private int hairIdx = 0, accIdx = 0, topIdx = 0, bottomIdx = 0, shoesIdx = 0;

    private ImageView baseLayer, topLayer, bottomLayer, hairLayer, accLayer, shoesLayer;

    @Override
    public void start(Stage stage) {
        StackPane canvas = new StackPane();
        canvas.setPrefSize(canvasW, canvasH);
        canvas.setMinSize(canvasW, canvasH);
        canvas.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        canvas.setStyle("-fx-background-color: linear-gradient(#fdf7ef,#fffaf4); -fx-background-radius: 18; -fx-padding: 10;");

        baseLayer = iv(loadSmart("base"));
        fit(baseLayer);

        hairLayer = iv(null);
        topLayer = iv(null);
        bottomLayer = iv(null);
        shoesLayer = iv(null);
        accLayer = iv(null);

        Group headGroup = new Group(hairLayer, accLayer);
        headGroup.setTranslateX(headX);
        headGroup.setTranslateY(headY);

        canvas.getChildren().addAll(baseLayer, bottomLayer, topLayer, shoesLayer, headGroup);

        setHair(hairIdx);
        setAcc(accIdx);
        setBottom(bottomIdx);
        setShoes(shoesIdx);
        setTop(topIdx);

        makeClickable(hairLayer, () -> setHair(hairIdx + 1));
        makeClickable(shoesLayer, () -> setShoes(shoesIdx + 1));
        makeClickable(bottomLayer, () -> setBottom(bottomIdx + 1));
        makeClickable(topLayer, () -> setTop(topIdx + 1));
        makeClickable(accLayer, () -> setAcc(accIdx + 1));

        BorderPane root = new BorderPane(canvas);
        BorderPane.setAlignment(canvas, Pos.CENTER);

        Scene scene = new Scene(root, 800, 720);
        stage.setTitle("Dress-Up Claire");
        stage.setScene(scene);
        stage.show();
    }

    private void setHair(int idx) {
        hairIdx = wrap(idx, HAIR.size());
        setLayer(hairLayer, HAIR.get(hairIdx));
    }

    private void setAcc(int idx) {
        accIdx = wrap(idx, ACC.size());
        setLayer(accLayer, ACC.get(accIdx));
    }

    private void setTop(int idx) {
        topIdx = wrap(idx, TOPS.size());
        setLayer(topLayer, TOPS.get(topIdx));
    }

    private void setBottom(int idx) {
        bottomIdx = wrap(idx, BOTTOMS.size());
        setLayer(bottomLayer, BOTTOMS.get(bottomIdx));
    }

    private void setShoes(int idx) {
        shoesIdx = wrap(idx, SHOES.size());
        setLayer(shoesLayer, SHOES.get(shoesIdx));
    }

    private static int wrap(int idx, int size) {
        return (idx % size + size) % size;
    }

    private void setLayer(ImageView target, String name) {
        if ("NONE".equals(name)) {
            target.setOpacity(0.0);
            target.setMouseTransparent(false);
            return;
        }
        Image img = loadSmart(name);
        target.setImage(img);
        target.setOpacity(1.0);
        fit(target);
    }

    private Image loadSmart(String baseName) {
        List<String> candidates = new ArrayList<>();
        if (baseName.contains(".")) {
            candidates.add(baseName);
            candidates.add("img/" + baseName);
        } else {
            candidates.add(baseName + ".png");
            candidates.add("img/" + baseName + ".png");
        }

        for (String c : candidates) {
            InputStream in = getClass().getResourceAsStream("/" + c);
            if (in != null) return new Image(in);
        }
        for (String c : candidates) {
            try { return new Image(c); } catch (Exception ignored) {}
        }
        throw new RuntimeException("Image not found: " + baseName);
    }

    private ImageView iv(Image img) {
        ImageView v = new ImageView();
        if (img != null) v.setImage(img);
        return v;
    }

    private void fit(ImageView iv) {
        if (iv == null) return;
        iv.setPreserveRatio(true);
        iv.setFitWidth(canvasW);
        iv.setFitHeight(canvasH);
        StackPane.setAlignment(iv, Pos.CENTER);
    }

    private void makeClickable(ImageView layer, Runnable onClick) {
        DropShadow glow = new DropShadow(12, Color.PINK);
        glow.setSpread(0.4);

        layer.setCursor(Cursor.HAND);
        layer.setOnMouseEntered(e -> layer.setEffect(glow));
        layer.setOnMouseExited(e -> layer.setEffect(null));
        layer.setOnMouseClicked(e -> onClick.run());
    }
}
