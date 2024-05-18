package com.zavadmak.game.views;

import com.zavadmak.game.Debug;
import com.zavadmak.game.domain.FollowCamera;
import com.zavadmak.game.domain.Player;
import com.zavadmak.game.input.Input;
import com.zavadmak.game.utils.ViewsDispatcher;
import com.zavadmak.game.views.ui.HealthPoints;
import com.zavadmak.game.views.ui.PlayerDeadInfo;
import com.zavadmak.game.views.ui.SavingInfo;
import com.zavadmak.game.world.World;
import com.zavadmak.game.world.WorldLoader;
import com.zavadmak.game.world.WorldSaver;
import javafx.animation.AnimationTimer;
import javafx.concurrent.Service;
import javafx.concurrent.Task;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.logging.Logger;

public class WorldView extends StackPane implements View {
    private final String levelId;
    private GameLoop gameLoop = null;

    private final SaveWorldService saveWorldService;
    private final LoadWorldService loadWorldService;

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

    private static class SaveWorldService extends Service<Void> {
        private final String levelId;

        public SaveWorldService(String levelId) {
            this.levelId = levelId;
        }

        @Override
        protected Task<Void> createTask() {
            return new Task<Void>() {
                @Override
                protected Void call() throws Exception {
                    WorldSaver.save(levelId);
                    return null;
                }
            };
        }
    }

    private class GameLoop extends AnimationTimer {
        private final Logger LOGGER = Logger.getLogger(GameLoop.class.getName());
        private final World world = World.getInstance();
        private GraphicsContext gc;
        private HealthPoints hpPanel = new HealthPoints(0);
        private PlayerDeadInfo deadInfo = new PlayerDeadInfo(1);
        private SavingInfo savingInfo = new SavingInfo();

        boolean f3Confirmed = false;
        boolean f3Pressed = false;

        boolean escConfirmed = false;
        boolean escPressed = false;

        public GameLoop(GraphicsContext gc) {
            this.gc = gc;
        }

        public void setPlayerHPPanel(HealthPoints p) {
            this.hpPanel = p;
        }

        public void setDeadInfo(PlayerDeadInfo info) {
            this.deadInfo = info;
        }

        public void setSavingInfo(SavingInfo savingInfo) {
            this.savingInfo = savingInfo;
        }

        @Override
        public void start() {
            super.start();
            Canvas c = gc.getCanvas();
            world.getCamera().setWidth(c.getWidth());
            world.getCamera().setHeight(c.getHeight());
        }

        private final long saveDelay = 1_000_000_000L * 60;
        private long lastSaveAt = System.nanoTime();
        private boolean saving = false;

        private Thread currentTask = null;

        private boolean exitFromGame = false;

        @Override
        public void handle(long now) {

            if ((now - lastSaveAt > saveDelay || world.isWin() || exitFromGame) && !saving) {
                saving = true;
                currentTask = new Thread(saveWorldService.createTask());
                currentTask.start();
                savingInfo.start();
                LOGGER.info("Saving started ...");
            }

            if (saving && currentTask != null && !currentTask.isAlive()) {
                saving = false;
                lastSaveAt = now;
                savingInfo.complete();
                LOGGER.info("Saving is completed!");
            }

            if ((world.isWin() || exitFromGame) && currentTask != null && !currentTask.isAlive()) {
                // Mark world as completed ...
                ViewsDispatcher dispatcher = ViewsDispatcher.getInstance();
                dispatcher.setNext(new WinView(world.getDestroyedSpawners()));
                dispatcher.show();
                World.uninitialize();
                this.stop();
                return;
            }

            world.update(now);
            world.render(gc);

            hpPanel.update(world.getPlayer().getHealthPoints());
            savingInfo.update(now);

            if (World.getInstance().getPlayer().isDead() && !deadInfo.isShown()) {
                deadInfo.setShown(true);
            }

            if (!World.getInstance().getPlayer().isDead() && deadInfo.isShown()) {
                deadInfo.setShown(false);
            }

            if (deadInfo.isShown()) {
                deadInfo.update(now, World.getInstance().getPlayer().getDeadAt());
            }

            if (Input.keyPressed("F3")) {
                f3Confirmed = false;
                f3Pressed = true;
            }
            if (Input.keyReleased("F3") && !f3Confirmed && f3Pressed) {
                f3Confirmed = true;
                Debug.isDebug = !Debug.isDebug;
            }

            if (Input.keyPressed("ESCAPE")){
                escConfirmed = false;
                escPressed = true;
            }
            if (Input.keyReleased("ESCAPE") && !escConfirmed && escPressed) {
                escConfirmed = true;
                exitFromGame = true;
            }
        }
    }

    public WorldView(String levelId) {
        this.levelId = levelId;
        loadWorldService = new LoadWorldService(levelId);
        saveWorldService = new SaveWorldService(levelId);

        loadWorldService.setOnSucceeded((e) -> {
            Canvas canvas = getCanvas();
            SavingInfo savingInfo = new SavingInfo();
            HealthPoints hp = new HealthPoints(0);
            PlayerDeadInfo deadInfo = new PlayerDeadInfo((int) (World.getInstance().getPlayer().getRespawnCoolDown() / 1_000_000_000L));

            gameLoop = new GameLoop(canvas.getGraphicsContext2D());
            gameLoop.setPlayerHPPanel(hp);
            gameLoop.setDeadInfo(deadInfo);
            gameLoop.setSavingInfo(savingInfo);

            AnchorPane ap = new AnchorPane(hp, savingInfo);
            // Health points panel
            AnchorPane.setLeftAnchor(hp, 10.0);
            AnchorPane.setTopAnchor(hp, 10.0);

            // Saving info
            AnchorPane.setRightAnchor(savingInfo, 20.0);
            AnchorPane.setTopAnchor(savingInfo, 20.0);

            getChildren().clear();
            getChildren().addAll(
                    canvas,
                    ap,
                    deadInfo
            );
            gameLoop.start();
        });

        loadWorldService.setOnRunning((e) -> {
            showLoadingScreen();
        });

        loadWorldService.start();
        saveWorldService.start();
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
}
