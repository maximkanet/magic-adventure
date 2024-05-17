package com.zavadmak.game.views;

import com.zavadmak.game.utils.ViewsDispatcher;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

public class WinView extends BorderPane implements View {
    public WinView(int destroyedSpawners) {
        Text winText = new Text("Level completed!" + System.lineSeparator() + "You destroy: " + destroyedSpawners + " spawners");
        winText.setTextAlignment(TextAlignment.CENTER);
        winText.setFont(Font.font("Calibri", FontWeight.BOLD, 32));
        Button toScenariosMenu = new Button("Back to scenarios") {
            @Override
            public void fire() {
                super.fire();
                MainMenuView view = new MainMenuView();
                view.showScenarios();
                ViewsDispatcher.getInstance().setNext(view);
                ViewsDispatcher.getInstance().show();
            }
        };
        VBox container = new VBox(
                winText,
                toScenariosMenu
        );
        container.setSpacing(30);
        container.setAlignment(Pos.CENTER);
        container.setFillWidth(false);
        this.setCenter(container);
    }
}
