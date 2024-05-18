package com.zavadmak.game.views.ui;

import javafx.geometry.Pos;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class HealthPoints extends HBox {
    private final Text pointsText;

    public HealthPoints(double points) {
        super(10);

        setAlignment(Pos.CENTER);

        ImageView heart = new ImageView("assets/interface/hp.png");
        heart.setFitWidth(64);
        heart.setFitHeight(64);
        heart.setPreserveRatio(true);

        pointsText = new Text(String.valueOf(points));

        pointsText.setFont(Font.font("Calibri", FontWeight.EXTRA_BOLD, 32));
        pointsText.setUnderline(true);
        pointsText.setFill(Paint.valueOf("#D7263D"));

        getChildren().addAll(
                heart,
                pointsText
        );

        setFillHeight(false);
    }

    public void update(double points) {
        pointsText.setText(String.valueOf(points));
    }
}
