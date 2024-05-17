package com.zavadmak.game.views;

import com.zavadmak.game.Debug;
import com.zavadmak.game.domain.FollowCamera;
import com.zavadmak.game.domain.Player;
import com.zavadmak.game.input.Input;
import com.zavadmak.game.utils.ViewsDispatcher;
import com.zavadmak.game.views.ui.HealthPoints;
import com.zavadmak.game.world.World;
import com.zavadmak.game.world.WorldLoader;
import javafx.animation.AnimationTimer;
import javafx.concurrent.Service;
import javafx.concurrent.Task;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class WorldView extends StackPane implements View {
    private final String levelId;
    private GameLoop gameLoop = null;

    private final SaveWorldService saveWorldService = new SaveWorldService();

    private static class LoadWorldService extends Service<Void> {
        private final String levelId;
        public LoadWorldService(String levelId) {
            this.levelId = levelId;
        }
        @Override
        protected Task<Void> createTask() {
            return new Task<>() {
                @Override
                protected Void call() throws Exception {
                    Player player = new Player();
                    FollowCamera camera = new FollowCamera(player);
                    World.init(camera, player);
                    WorldLoader.loadLevel(levelId);
                    return null;
                }
            };
        }
    }

    private class SaveWorldService extends Service<Void> {
        @Override
        protected Task<Void> createTask() {
            return null;
        }
    }

    private static class GameLoop extends AnimationTimer {
        private final World world = World.getInstance();
        private GraphicsContext gc;
        private HealthPoints hpPanel = new HealthPoints(0);

        boolean confirmed = false;
        boolean pressed = false;

        public GameLoop(GraphicsContext gc) {
            this.gc = gc;
        }

        public void setPlayerHPPanel(HealthPoints p) {
            this.hpPanel = p;
        }

        @Override
        public void start() {
            super.start();
            Canvas c = gc.getCanvas();
            world.getCamera().setWidth(c.getWidth());
            world.getCamera().setHeight(c.getHeight());
        }

        @Override
        public void handle(long l) {
            world.update(l);
            world.render(gc);

            hpPanel.update(world.getPlayer().getHealthPoints());

            if (Input.keyPressed("F3")) {
                confirmed = false;
                pressed = true;
            }
            if (Input.keyReleased("F3") && !confirmed && pressed) {
                confirmed = true;
                Debug.isDebug = !Debug.isDebug;
            }
        }
    }

    public WorldView(String levelId) {
        this.levelId = levelId;
        final LoadWorldService loadWorldService = new LoadWorldService(levelId);

        loadWorldService.setOnSucceeded((e) -> {
            Canvas canvas = getCanvas();
            HealthPoints hp = new HealthPoints(0);

            gameLoop = new GameLoop(canvas.getGraphicsContext2D());
            gameLoop.setPlayerHPPanel(hp);

            AnchorPane ap = new AnchorPane(hp);
            AnchorPane.setLeftAnchor(hp, 10.0);
            AnchorPane.setTopAnchor(hp, 10.0);

            getChildren().clear();
            getChildren().addAll(
                    canvas,
                    ap
            );
            gameLoop.start();
        });

        loadWorldService.setOnRunning((e) -> {
            showLoadingScreen();
        });

        loadWorldService.start();
    }

    public void showLoadingScreen() {
        this.getChildren().clear();
        Text loadingText = new Text("Loading ...");
        loadingText.setFont(new Font("Calibri", 32));
        this.getChildren().addAll(
                loadingText
        );
    }

    public Canvas getCanvas() {
        ViewsDispatcher dispatcher = ViewsDispatcher.getInstance();
        return new Canvas(dispatcher.getSceneRef().getWidth(),
                dispatcher.getSceneRef().getHeight());
    }

    public void addUI() {
        Text healthPoints = new Text();
        Player p = World.getInstance().getPlayer();
        healthPoints.setText("Health points: " + p.getHealthPoints());
        this.getChildren().addAll(
                healthPoints
        );
    }
}
