package cz.cvut.fel.zavadmak.magic_adventure;

import cz.cvut.fel.zavadmak.magic_adventure.views.MainMenuView;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Main application. Entry point to application
 */
public class MagicAdventure extends Application {

    @Override
    public void init() throws Exception {
        super.init();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        // Set window settings
        setupPrimaryStage(primaryStage);

        MainMenuView menu = new MainMenuView();
        primaryStage.setScene(menu);

//        // Create the new view manager
//        ViewManager viewManager = new ViewManager(primaryStage);
//        // Add references to view manager
//        for (ViewList view: ViewList.values()){
//            view.getView().setViewManagerRef(viewManager);
//        }
//        // Set current view
//        WorldView worldView = (WorldView) ViewList.WORLD.getView();
//        // Initialize world controller
//        WorldController worldController = (WorldController) ViewList.WORLD.getView().getControllerRef();
//        // Load player data
//        worldController.loadSettings("settings.json");
//        // Load save data
//        String part = worldController.loadSave("first-scenario-save-0");
//        if (part == null) {
//            System.out.println("Save is not loaded");
//        } else {
//            // Load scenario part from save
//            worldController.loadWorld("first-scenario", part);
//        }
//        worldController.setGraphicsContext(worldView.getRenderProvider().getGraphicsContext2D());
//
//        // Set current view
//        viewManager.setCurrentView(ViewList.WORLD.getView());

        // Show window
        primaryStage.show();
    }

    /**
     * Setup stage settings
     *
     * @param stage The stage
     */
    private void setupPrimaryStage(Stage stage) {
        Rectangle2D screen = Screen.getPrimary().getBounds();
        stage.setWidth(screen.getWidth() / 1.5);
        stage.setHeight(screen.getHeight() / 1.5);
        stage.setResizable(false);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
