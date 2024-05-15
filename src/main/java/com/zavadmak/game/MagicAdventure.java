package com.zavadmak.game;

import com.zavadmak.game.domain.Block;
import com.zavadmak.game.domain.FollowCamera;
import com.zavadmak.game.domain.Player;
import com.zavadmak.game.domain.environment.Cat;
import com.zavadmak.game.input.Input;
import com.zavadmak.game.input.InputController;
import com.zavadmak.game.world.WorldLoader;
import com.zavadmak.game.world.World;
import com.zavadmak.game.graphics.Texture;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.util.logging.Logger;

public class MagicAdventure extends Application {
    private static final Logger LOGGER = Logger.getLogger(MagicAdventure.class.getName());

    @Override
    public void start(Stage stage) throws Exception {
        Group root = new Group();
        Canvas canvas = new Canvas(1200, 700);
        root.getChildren().add(canvas);
        Scene scene = new Scene(root, 1200, 700);

//        World world = getWorld();
        System.out.println("Load ...");
        World world = WorldLoader.load("test-scenario", "village");
        System.out.println(world == null ? "Not loaded." : "Loaded");

        AnimationTimer gameLoop = new AnimationTimer() {
            GraphicsContext gc = canvas.getGraphicsContext2D();

            @Override
            public void handle(long l) {
                world.update(l);
                world.render(gc);
            }
        };

        if (world != null) {
            Player p = world.getPlayer();
            p.getWorldPos().set(0,0);
            world.getCamera().setWidth(canvas.getWidth());
            world.getCamera().setHeight(canvas.getHeight());
            gameLoop.start();
        }
        setupSceneEventHandlers(scene);

        stage.setScene(scene);
        stage.setTitle("Test canvas");
        stage.show();
    }

    private World getWorld() {
        Player player = new Player();
        FollowCamera camera = new FollowCamera(player);
        World world = new World(camera, player);
        Block grass = new Block(128, 128);
        grass.getWorldPos().set(0, 0);
        Texture texture = new Texture("assets/environment/floor/grass.png", grass.getWidth(), grass.getHeight());
        grass.applyTexture(texture);
        world.getGroundLayer().add(grass);
        // Some load logic ...
        return world;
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

    }

    public static void main(String[] args) {
        launch(args);
    }
}
