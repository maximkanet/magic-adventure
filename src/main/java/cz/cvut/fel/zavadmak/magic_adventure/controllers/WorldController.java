package cz.cvut.fel.zavadmak.magic_adventure.controllers;

import cz.cvut.fel.zavadmak.engine.GameObject;
import cz.cvut.fel.zavadmak.engine.ViewController;
import cz.cvut.fel.zavadmak.engine.input.InputManager;
import cz.cvut.fel.zavadmak.engine.material.Material;
import cz.cvut.fel.zavadmak.engine.utils.JSONLoader;
import cz.cvut.fel.zavadmak.magic_adventure.FollowCamera;
import cz.cvut.fel.zavadmak.magic_adventure.domain.Player;
import cz.cvut.fel.zavadmak.magic_adventure.helpers.PlayerMeta;
import cz.cvut.fel.zavadmak.magic_adventure.helpers.SaveHelper;
import cz.cvut.fel.zavadmak.engine.utils.Vector;
import cz.cvut.fel.zavadmak.magic_adventure.domain.World;
import cz.cvut.fel.zavadmak.magic_adventure.domain.block.Grass;
import cz.cvut.fel.zavadmak.engine.scenario.ScenarioHelper;
import cz.cvut.fel.zavadmak.magic_adventure.helpers.Settings;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.logging.Logger;

public class WorldController extends AnimationTimer implements ViewController {
    private static final Logger LOGGER = Logger.getLogger(WorldController.class.getName());
    /**
     * Input manager instance
     */
    private final InputManager inputManager = InputManager.getInstance();

    /**
     * Game settings
     */
    private final Settings settings = new Settings();

    /**
     * Delta time between new time and last time
     */
    private long deltaTime = 0;

    /**
     * Last update time
     */
    protected long lastTime = 0;

    /**
     * World wrapper (model).
     */
    private final World theWorld = new World();

    private final FollowCamera followCamera = new FollowCamera(theWorld.getPlayer());

    /**
     * Main graphics context
     */
    private GraphicsContext graphicsContext;

    public WorldController() {
    }

    public World getWorld() {
        return theWorld;
    }

    @Override
    public void startHandling() {
        if (graphicsContext != null) {
            followCamera.setGraphicsContext(graphicsContext);
            super.start();
        } else {
            LOGGER.warning("Set graphics context before starting");
        }
    }

    @Override
    public void shutdownController() {
        super.stop();
    }

    public void setGraphicsContext(GraphicsContext gc) {
        this.graphicsContext = gc;
    }

    /**
     * Load world from scenarios folder. It is a model of the world.
     *
     * @param scenarioName The save folder name
     */
    public void loadWorld(String scenarioName, String part) {
        String scenariosDir = "scenarios";
        ScenarioHelper scenarioHelper = new ScenarioHelper(scenariosDir, scenarioName);
        if (!scenarioHelper.loadPart(part)) {
            LOGGER.warning("Scenario part " + part + " is not loaded");
            return;
        }
        // 1. Load layers
        scenarioHelper.getLayers().forEach((Object object) -> {
            // Convert object to JSON object
            JSONObject jsonLayer = (JSONObject) object;
            // Get the world layer
            ArrayList<GameObject> worldLayer = theWorld.getLayer(World.Layer.valueOf(jsonLayer.getString("name").toUpperCase()));
            // Get asset
            JSONObject asset = jsonLayer.getJSONObject("asset");
            // Get path to asset
            String assetPath = asset.getString("path");
            // Get asset resolution
            double width = 32, height = 32;
            if (asset.has("resolution")) {
                JSONObject assetResolution = asset.getJSONObject("resolution");
                width = assetResolution.getDouble("width");
                height = assetResolution.getDouble("height");
            }
            // Load asset
            Material material = new Material(assetPath, width, height, true, true);
            // Add new instances of asset to world layer
            JSONArray positions = jsonLayer.getJSONArray("positions");
            positions.forEach((positionObject) -> {
                // Get asset world position
                JSONObject assetWorldPosition = (JSONObject) positionObject;
                double assetWorldX = assetWorldPosition.getDouble("x");
                double assetWorldY = assetWorldPosition.getDouble("y");
                Grass grassBlock = new Grass(assetWorldX, assetWorldY);
                grassBlock.applyMaterial(material);
                // Add block to the world layer
                worldLayer.add(grassBlock);
            });
        });
        // 2. Process spawn points
        // ...
        // 3. Load save ... (maybe from entry application point)
    }

    /**
     * Load save
     *
     * @param saveName The save name
     * @return NULL if save is not loaded, The name of scenario otherwise
     */
    public String loadSave(String saveName) {
        String savesDir = "saves";
        SaveHelper saveHelper = new SaveHelper(savesDir, saveName);
        if (!saveHelper.load()) {
            LOGGER.warning("Save is not loaded");
            return null;
        }
        // Get player data
        PlayerMeta playerMeta = saveHelper.getPlayer();
        // Set player data
        Player worldPlayer = theWorld.getPlayer();
        worldPlayer.setWorldPosition(playerMeta.getWorldPosition());
        return playerMeta.getScenarioPart();
    }

    /**
     * Temporary method
     */
    public void loadSettings(String settingsFile) {
        // Load settings
        if (settings.load(settingsFile)) {
            theWorld.setPlayer(settings.getPlayerNickname(), new Vector(0, 0));
            Material playerMaterial = new Material("assets/actor/Hero.png", 32, 32, true, true);
            theWorld.getPlayer().applyMaterial(playerMaterial);
            theWorld.getPlayer().setSpeed(2);
        } else {
            LOGGER.warning("Settings not loaded");
        }
    }

    /**
     * Update method for game object
     *
     * @param deltaTime time from last update
     */
    public void update(long deltaTime) {
        theWorld.getPlayer().getVelocity().set(0, 0);
        if (inputManager.isKeyDown(settings.getControlKey(Settings.Controls.UP))) {
            theWorld.getPlayer().addMovementY(-1);
        }
        if (inputManager.isKeyDown(settings.getControlKey(Settings.Controls.DOWN))) {
            theWorld.getPlayer().addMovementY(1);
        }
        if (inputManager.isKeyDown(settings.getControlKey(Settings.Controls.RIGHT))) {
            theWorld.getPlayer().addMovementX(1);
        }
        if (inputManager.isKeyDown(settings.getControlKey(Settings.Controls.LEFT))) {
            theWorld.getPlayer().addMovementX(-1);
        }
        // Move player
        theWorld.getPlayer().move();
        // Move camera
        followCamera.move(deltaTime);
    }

    /**
     * Draw method for game object
     *
     * @param gc GraphicsContext
     */
    public void draw(GraphicsContext gc) {
        clearGC(gc);

        theWorld.getLayer(World.Layer.BACKGROUND).forEach((GameObject obj) -> {
            followCamera.render(obj);
//            gc.drawImage(obj.getMaterial(),
//                    obj.getWorldX() * obj.getMaterial().getWidth(),
//                    obj.getWorldY() * obj.getMaterial().getHeight());
        });
//        gc.drawImage(theWorld.getPlayer().getMaterial(), theWorld.getPlayer().getWorldX(), theWorld.getPlayer().getWorldY());
        followCamera.render(theWorld.getPlayer());
    }

    /**
     * Clear graphics context
     *
     * @param gc GraphicsContext
     */
    private void clearGC(GraphicsContext gc) {
        gc.setFill(Color.SILVER);
        gc.fillRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());
    }

    @Override
    public void handle(long l) {
        deltaTime = l - lastTime;
        lastTime = l;
        update(deltaTime);
        draw(graphicsContext);
    }
}
