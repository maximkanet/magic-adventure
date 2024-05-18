package com.zavadmak.game;

import com.zavadmak.game.domain.environment.Cat;
import com.zavadmak.game.domain.environment.Shop;
import com.zavadmak.game.domain.environment.Wall;
import com.zavadmak.game.domain.ground.Grass;
import com.zavadmak.game.domain.spawners.Spawner;
import com.zavadmak.game.domain.weapon.MagicStuff;
import com.zavadmak.game.input.Input;
import com.zavadmak.game.input.InputController;
import com.zavadmak.game.utils.ViewsDispatcher;
import com.zavadmak.game.views.MainMenuView;
import com.zavadmak.game.world.WorldLoader;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

public class MagicAdventure extends Application {
    private static final Logger LOGGER = Logger.getLogger(MagicAdventure.class.getName());

    public static final String SAVES_FOLDER = "saves";
    public static final String SCENARIOS_FOLDER = "scenarios";

    @Override
    public void init() throws Exception {
        Path savePath = Path.of(SAVES_FOLDER);
        Path scenariosPath = Path.of(SCENARIOS_FOLDER);
        if(!Files.exists(savePath)) {
            Files.createDirectory(savePath);
        }
        if (!Files.exists(scenariosPath)) {
            Files.createDirectory(scenariosPath);
        }
    }

    @Override
    public void start(Stage stage) throws Exception {

        WorldLoader.registerItem("magic_stuff", new MagicStuff());
        WorldLoader.registerObject("grass", new Grass());
        WorldLoader.registerObject("cat", new Cat());
        WorldLoader.registerObject("wall", new Wall());
        WorldLoader.registerObject("spawner", new Spawner());
        WorldLoader.registerObject("shop", new Shop());

        Scene scene = new Scene(new Group(), 1200, 700);

        ViewsDispatcher.init(scene);
        ViewsDispatcher.getInstance().setNext(new MainMenuView());
        ViewsDispatcher.getInstance().show();

        setupSceneEventHandlers(scene);

        stage.setScene(scene);
        stage.setResizable(false);
        stage.setTitle("Magic adventure");
        stage.show();
    }

    private void setupSceneEventHandlers(Scene scene) {
        InputController inputController = Input.getInputController();

        scene.addEventHandler(KeyEvent.KEY_PRESSED, (event) -> {
            inputController.pressKey(event.getCode().toString());
        });
        scene.addEventHandler(KeyEvent.KEY_RELEASED, (event) -> {
            inputController.releaseKey(event.getCode().toString());
        });
        scene.addEventHandler(MouseEvent.ANY, (event) -> {
            inputController.setSceneMousePosition(event.getSceneX(), event.getSceneY());
        });

        scene.addEventHandler(MouseEvent.MOUSE_PRESSED, (event) -> {
            inputController.pressMouseButton(event.getButton().toString());
        });
        scene.addEventHandler(MouseEvent.MOUSE_RELEASED, (event) -> {
            inputController.releaseMouseButton(event.getButton().toString());
        });
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        LOGGER.info("Stop app");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
