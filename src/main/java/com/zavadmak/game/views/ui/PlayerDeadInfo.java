package com.zavadmak.game.views.ui;

import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class PlayerDeadInfo extends BorderPane {
    private final long respawnCoolDown;
    private final Text text;
    private boolean shown = false;

    public PlayerDeadInfo(double respawnCoolDownInSeconds) {
        this.respawnCoolDown = (long)((double) 1_000_000_000 * respawnCoolDownInSeconds);
        text = new Text();
        text.setFont(Font.font("Calibri", FontWeight.BOLD, 32));
        this.setCenter(text);
        text.setFill(Paint.valueOf("white"));
    }

    public boolean isShown() {
        return shown;
    }

    public void setShown(boolean shown) {
        this.shown = shown;
        setVisible(this.shown);
    }

    public void update(long now, long deadAt) {
        if (now - deadAt > respawnCoolDown) {
            text.setText("Press SPACE to respawn");
        } else {
            int seconds = (int)((respawnCoolDown - (now - deadAt)) / 1_000_000_000L);
            text.setText("Remaining time to respawn: " + seconds);
        }
    }
}
