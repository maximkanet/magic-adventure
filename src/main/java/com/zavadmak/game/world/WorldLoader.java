package com.zavadmak.game.world;

import com.zavadmak.game.domain.FollowCamera;
import com.zavadmak.game.domain.Player;
import com.zavadmak.game.graphics.utils.Resolution;
import com.zavadmak.game.domain.Block;
import com.zavadmak.game.graphics.Texture;
import com.zavadmak.game.utils.Vector;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

public class WorldLoader {
    private static final Logger LOGGER = Logger.getLogger(WorldLoader.class.getName());

    public static World load(String scenario, String part) {
        Path path = Path.of("scenarios/" + scenario + "/parts/" + part + ".json");
        if (!Files.exists(path)) {
            return null;
        }
        Player player = new Player();
        FollowCamera camera = new FollowCamera(player);
        World world = new World(camera, player);
        try {
            byte[] allBytes = Files.readAllBytes(path);
            JSONObject jsonPart = new JSONObject(new String(allBytes));
            JSONObject jsonLayers = jsonPart.getJSONObject("layers");
            JSONObject ground = jsonLayers.getJSONObject("bg");
            JSONArray groundComponents = ground.getJSONArray("components");
            for (Object obj : groundComponents) {
                if (obj instanceof JSONObject) {
                    JSONObject jsonComponent = (JSONObject) obj;
                    // Get class
                    Class<?> componentClass = getClass(jsonComponent.getString("class"));
                    if(componentClass == null) {
                        continue;
                    }
                    Constructor<?> componentClassConstructor;
                    try {
                        componentClassConstructor = componentClass.getDeclaredConstructor(double.class, double.class);
                    } catch (NoSuchMethodException | SecurityException e) {
                        continue;
                    }
                    resolveGroundLayerComponent(world, componentClassConstructor, jsonComponent);
                }
            }
            JSONObject middle = jsonLayers.getJSONObject("md");
            for (Object obj: middle.getJSONArray("components")) {
                if(obj instanceof JSONObject) {
                    JSONObject jsonComponent = (JSONObject) obj;
                    // Get class
                    Class<?> componentClass = getClass(jsonComponent.getString("class"));
                    if(componentClass == null) {
                        continue;
                    }
                    Constructor<?> componentClassConstructor;
                    try {
                        componentClassConstructor = componentClass.getDeclaredConstructor(double.class, double.class);
                    } catch (NoSuchMethodException | SecurityException e) {
                        continue;
                    }
                    resolveMiddleLayerComponent(world, componentClassConstructor, jsonComponent);
                }
            }
        } catch (IOException e) {
            LOGGER.severe("Scenario: Cannot read part file");
            return null;
        } catch (InstantiationException | IllegalAccessException |
                 InvocationTargetException e) {
            LOGGER.severe("Part/Component: " + e.getMessage());
        }
        return world;
    }

    private static Resolution getAssetResolution(JSONObject jsonAsset, double defaultWidth, double defaultHeight) {
        if (jsonAsset.has("resolution")) {
            JSONObject resolution = jsonAsset.getJSONObject("resolution");
            return new Resolution(resolution.getDouble("width"), resolution.getDouble("height"));
        }
        return new Resolution(defaultWidth, defaultHeight);
    }

    private static Texture getAsset(JSONObject jsonAsset, Resolution resolution) {
        Texture asset = null;
        try {
            asset = new Texture(jsonAsset.getString("path"), resolution.getWidth(), resolution.getHeight());
        } catch (Exception e) {
            LOGGER.severe("Scenario/Part/asset: Asset not found. (" + e.getMessage() + ")");
        }
        return asset;
    }

    private static Vector getPosition(JSONObject position) {
        return new Vector(position.getDouble("x"), position.getDouble("y"));
    }

    private static Class<?> getClass(String name) {
        String prefix = "com.zavadmak.game";
        Class<?> gameClass = null;
        try {
            gameClass = Class.forName(name.replaceFirst("@game", prefix));
        } catch (Exception e) {
            LOGGER.severe("WorldLoader: class not found. (" + e.getMessage() + ")");
        }
        return gameClass;
    }

    /**
     * Resolve ground layer components
     * @param world The world
     * @param constructor The component constructor
     * @param component The json component
     */
    private static void resolveGroundLayerComponent(World world, Constructor<?> constructor, JSONObject component) throws InvocationTargetException, InstantiationException, IllegalAccessException {
        // get asset
        JSONObject jsonAsset = component.getJSONObject("asset");
        Resolution assetResolution = getAssetResolution(jsonAsset, 64, 64);
        // Apply asset
        Texture asset = getAsset(jsonAsset, assetResolution);
        // Resolve grid
        if (component.getString("type").equals("grid")) {
            // The first (main) block world position
            Vector gridWorldPos = getPosition(component.getJSONObject("world_pos"));
            // The grid
            JSONObject jsonGrid = component.getJSONObject("grid");
            int countX = jsonGrid.getInt("count_x");
            int countY = jsonGrid.getInt("count_y");
            for (int i = 0; i < countY; i++) {
                for (int j = 0; j < countX; j++) {
                    Block block = (Block) constructor.newInstance(assetResolution.getWidth(), assetResolution.getHeight());
                    if (asset != null) {
                        block.applyTexture(asset);
                    }
                    block.getWorldPos().set(gridWorldPos.plus(new Vector(
                            assetResolution.getWidth() * j, assetResolution.getHeight() * i)));
                    world.getGroundLayer().add(block);
                }
            }
        }
        // Resolve positions
        else if (component.getString("type").equals("positions")) {
            // The first (main) block world position
            JSONArray jsonPositions = component.getJSONArray("positions");
            for (Object posObj: jsonPositions) {
                Vector worldPos = getPosition((JSONObject) posObj);
                Block block = (Block) constructor.newInstance(assetResolution.getWidth(), assetResolution.getHeight());
                if (asset != null) {
                    block.applyTexture(asset);
                }
                block.getWorldPos().set(worldPos);
                world.getGroundLayer().add(block);
            }
        }
    }

    /**
     * Resolve middle layer components
     * @param world The world
     * @param constructor The component constructor
     * @param component The json component
     */
    private static void resolveMiddleLayerComponent(World world, Constructor<?> constructor, JSONObject component) throws InvocationTargetException, InstantiationException, IllegalAccessException {
        JSONObject jsonAsset = component.getJSONObject("asset");
        Resolution assetResolution = getAssetResolution(jsonAsset, 64, 64);
        // Get asset
        Texture asset = getAsset(jsonAsset, assetResolution);
        JSONArray jsonPositions = component.getJSONArray("positions");
        for (Object posObj: jsonPositions) {
            Vector worldPos = getPosition((JSONObject) posObj);
            Block block = (Block) constructor.newInstance(assetResolution.getWidth(), assetResolution.getHeight());
            if (asset != null) {
                block.applyTexture(asset);
            }
            block.getWorldPos().set(worldPos);
            world.getGroundLayer().add(block);
        }
    }
}
