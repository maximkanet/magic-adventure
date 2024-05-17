package com.zavadmak.game.views;

import com.zavadmak.game.utils.ViewsDispatcher;
import com.zavadmak.game.world.WorldMeta;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.ArrayList;

public class MainMenuView extends BorderPane implements View {
    ButtonBase scenariosButton;
    ButtonBase backToMenuButton;

    private class ScenariosButton extends Button {
        public ScenariosButton(String name) {
            super(name);
        }

        @Override
        public void fire() {
            super.fire();
            showScenarios();
        }
    }

    private class BackToMenuButton extends Button {
        public BackToMenuButton(String name) {
            super(name);
        }

        @Override
        public void fire() {
            super.fire();
            showMainMenu();
        }
    }

    public MainMenuView() {
        scenariosButton = new ScenariosButton("Scenarios");
        backToMenuButton = new BackToMenuButton("Back to menu");
        showMainMenu();
    }

    /**
     * Show main menu
     */
    public void showMainMenu() {
        ImageView logo = new ImageView("assets/logo.png");

        logo.setPreserveRatio(true);
        logo.setFitWidth(400);
        logo.setFitHeight(250);
        VBox wrapper = new VBox(
                logo,
                scenariosButton
        );
        wrapper.setSpacing(30);
        wrapper.setAlignment(Pos.CENTER);

        this.setCenter(wrapper);
    }

    private static class LevelItem extends StackPane {
        private final String displayName, pathToIcon, levelId;

        public LevelItem(String displayName, String pathToIcon, String levelId) {
            this.displayName = displayName;
            this.pathToIcon = pathToIcon;
            this.levelId = levelId;

            VBox bottomSection = new VBox(
                    getHeader(displayName)
            );
            bottomSection.setAlignment(Pos.BOTTOM_LEFT);
            bottomSection.setPadding(new Insets(10));

            this.getChildren().addAll(
                    getPreview(pathToIcon),
                    bottomSection
            );

            setClickEventHandler();
        }

        private Text getHeader(String t, double s) {
            Font headerFont = new Font("Calibri", s);
            Text header = new Text(t);
            header.setFont(headerFont);
            return header;
        }

        private Text getHeader(String t) {
            return getHeader(t, 24);
        }

        private ImageView getPreview(String path) {
            Image image;
            if (path == null || path.isEmpty()) {
                image = new Image("assets/default-scenario-image.png");
            } else {
                image = new Image(path);
            }
            ImageView preview = new ImageView(image);
            preview.setFitHeight(256);
            preview.setFitWidth(256);
            preview.setPreserveRatio(true);
            return preview;
        }

        private void setClickEventHandler() {
            this.setOnMouseClicked((event) -> {
                ViewsDispatcher dispatcher = ViewsDispatcher.getInstance();
                dispatcher.setNext(new WorldView(levelId));
                dispatcher.show();
            });
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getLevelId() {
            return levelId;
        }

        public String getPathToIcon() {
            return pathToIcon;
        }
    }

    private Text getHeader(String t, double s) {
        Text sectionTitle = new Text(t);
        sectionTitle.setFont(new Font("Calibri", s));
        return sectionTitle;
    }

    private Text getHeader(String t) {
        return getHeader(t, 32);
    }

    /**
     * Show all available scenarios
     */
    public void showScenarios() {
//        ArrayList<Scenarios.Meta> metas = Scenarios.getAllScenariosMeta("scenarios");
        ArrayList<WorldMeta> metas = new ArrayList<>();
        metas.add(new WorldMeta("village", "Village"));
        metas.add(new WorldMeta("forest", "Forest"));
        HBox scenarios = new HBox(15);
        for (WorldMeta meta : metas) {
            scenarios.getChildren().add(new LevelItem(meta.name, meta.icon, meta.id));
        }
        scenarios.setAlignment(Pos.CENTER);
        scenarios.setFillHeight(false);
        ScrollPane scrollPane = new ScrollPane(scenarios);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setPannable(true);
//        scrollPane.setPrefViewportWidth(300);
        scrollPane.setPrefViewportHeight(256 + 10);
        VBox wrapper = new VBox(
                getHeader("Scenarios"),
                backToMenuButton,
                scrollPane
        );
        wrapper.setSpacing(10);
        wrapper.setFillWidth(false);
        wrapper.setMaxSize(900, 500);

        this.setCenter(wrapper);
    }
}
