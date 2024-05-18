package com.zavadmak.game.views.ui;

import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class SavingInfo extends Text {
    private boolean started = false;
    private boolean completed = false;

    public SavingInfo() {
        this.setFont(Font.font("Calibri", FontWeight.BOLD, 24));
        setFill(Paint.valueOf("white"));
    }

    /**
     * Saving has been started
     */
    public void start() {
       started = true;
    }

    /**
     * Saving ended
     */
    public void complete() {
        completed = true;
    }

    private long endedAt = 0;
    private boolean showEnd = false;

    public void update(long now) {
        if (started) {
            setVisible(true);
            this.setText("Saving ...");
            started = false;
        }
        if (completed) {
            endedAt = now;
            this.setText("Saved!");
            completed = false;
            showEnd = true;
        }

        if (showEnd && now - endedAt > 1_000_000_000L * 3) {
            setVisible(false);
            showEnd = false;
        }
    }
}
