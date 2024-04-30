package cz.cvut.fel.zavadmak.magic_adventure.views;

import cz.cvut.fel.zavadmak.engine.scenario.ScenarioMeta;
import cz.cvut.fel.zavadmak.engine.scenario.Scenarios;
import cz.cvut.fel.zavadmak.magic_adventure.views.components.MenuButton;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.ArrayList;

public class MainMenuView extends Scene {
    public MainMenuView() {
        super(new AnchorPane());
        showMenu();
    }

    private VBox getMenuItems() {
        MenuButton continueGameButton = new MenuButton("Continue game") {
            @Override
            public void fire() {
                // some logic ...
            }
        };
        MenuButton newGameButton = new MenuButton("New game");
        MenuButton scenariosButton = new MenuButton("Scenarios") {
            @Override
            public void fire() {
                showScenarios();
            }
        };
        MenuButton settingsButton = new MenuButton("Settings") {
            @Override
            public void fire() {
                showSettings();
            }
        };

        return new VBox(continueGameButton, newGameButton, scenariosButton, settingsButton);
    }

    private void showMenu() {
        Image logo = new Image("assets/logo.png");
        ImageView logoContainer = new ImageView(logo);

        // Button actions
        VBox menuItems = getMenuItems();
        menuItems.setSpacing(1);

        // Position menu items
        AnchorPane.setLeftAnchor(menuItems, 60.0);
        AnchorPane.setBottomAnchor(menuItems, 60.0);

        // Center logo
        AnchorPane.setTopAnchor(logoContainer, 60.0);
        AnchorPane.setLeftAnchor(logoContainer, 400.0);

        // Add children to root
        AnchorPane root = (AnchorPane) this.getRoot();
        root.getChildren().clear();
        root.getChildren().addAll(menuItems, logoContainer);
    }

    private HBox getScenariosList(ArrayList<ScenarioMeta> scenarios) {
        HBox listItems = new HBox();
        for (ScenarioMeta scenario : scenarios) {
            // Scenario preview image
            ImageView scenarioPreview;

            try{
                scenarioPreview = new ImageView(scenario.getPreviewImagePath());
            } catch (Exception e) {
                String pathToImage = "assets/default-scenario-image.png";
                scenarioPreview = new ImageView(pathToImage);
            }

            scenarioPreview.setFitWidth(256);
            scenarioPreview.setFitHeight(256);

            // About scenario
            Text scenarioTitle = new Text(scenario.getTitle());
            Text scenarioProgression = new Text("Progress");

            // About scenario container
            VBox aboutScenario = new VBox();
            aboutScenario.setSpacing(2);
            aboutScenario.getChildren().addAll(scenarioTitle, scenarioProgression);

            // Scenario item wrapper
            StackPane scenarioListItem = new StackPane();
            scenarioListItem.setAlignment(Pos.BOTTOM_LEFT);
            scenarioListItem.getChildren().addAll(scenarioPreview, aboutScenario);

            scenarioListItem.setOnMouseClicked(new EventHandler<>() {
                private final String scenarioId = scenario.getId();

                @Override
                public void handle(MouseEvent mouseEvent) {
                    System.out.println("Run scenario: " + scenarioId);
                    // Show view and run controller
                }
            });

            // Add item to list of items
            listItems.getChildren().add(scenarioListItem);
        }
        return listItems;
    }

    private void showScenarios() {
        // Get scenarios
        ArrayList<ScenarioMeta> scenarios = Scenarios.getAvailableScenarioNames();
        // Prepare markup
        MenuButton backToMenu = new MenuButton("\uD83E\uDC14 Back to menu"){
            @Override
            public void fire() {
                showMenu();
            }
        };
        backToMenu.setHoverStyles(backToMenu.getBasicStyles());
        Text sectionTitle = new Text("Select scenario");
        Font sectionFont = new Font(24);
        sectionTitle.setFont(sectionFont);
        VBox navBar = new VBox(sectionTitle, backToMenu);
        navBar.setSpacing(5);

        HBox scenarioList = getScenariosList(scenarios);

        scenarioList.setSpacing(20);

        Scene self = this;
        // Scroll wrapper
        VBox contentWrapper = new VBox();

        contentWrapper.setMaxWidth(1200);

        ScrollPane scenariosWrapper = new ScrollPane();
        scenariosWrapper.setMaxWidth(self.getWidth() - 200);
        scenariosWrapper.setMinHeight(275);
        scenariosWrapper.setContent(scenarioList);

        contentWrapper.getChildren().addAll(navBar, scenariosWrapper);

        AnchorPane.setTopAnchor(contentWrapper, 80.0);
        AnchorPane.setLeftAnchor(contentWrapper, 120.0);

        AnchorPane root = (AnchorPane) this.getRoot();
        root.getChildren().clear();
        root.getChildren().add(contentWrapper);
    }

    private void showSettings() {
        // Get current settings ...
//        ArrayList<ScenarioMeta> scenarios = Scenarios.getAvailableScenarioNames();
        // Prepare markup
        MenuButton backToMenu = new MenuButton("\uD83E\uDC14 Back to menu"){
            @Override
            public void fire() {
                showMenu();
            }
        };
        backToMenu.setHoverStyles(backToMenu.getBasicStyles());
        Text sectionTitle = new Text("Settings");
        Font sectionFont = new Font(24);
        sectionTitle.setFont(sectionFont);
        VBox navBar = new VBox(sectionTitle, backToMenu);
        navBar.setSpacing(5);

        HBox scenarioList = getSettings();

        Scene self = this;
        // Scroll wrapper
        VBox contentWrapper = new VBox();
        contentWrapper.setMaxWidth(1200);

        // Show settings ...

        contentWrapper.getChildren().addAll(navBar);

        AnchorPane.setTopAnchor(contentWrapper, 80.0);
        AnchorPane.setLeftAnchor(contentWrapper, 120.0);

        AnchorPane root = (AnchorPane) this.getRoot();
        root.getChildren().clear();
        root.getChildren().add(contentWrapper);
    }

    private HBox getSettings() {
        return new HBox();
    }
}
