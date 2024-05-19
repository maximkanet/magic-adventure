package com.zavadmak.game.world;

import com.zavadmak.game.GameObject;
import com.zavadmak.game.MagicAdventure;
import com.zavadmak.game.domain.Player;
import com.zavadmak.game.domain.Smith;
import com.zavadmak.game.domain.items.Item;
import com.zavadmak.game.domain.spawners.Spawner;
import com.zavadmak.game.utils.Vector;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * The world loader
 */
public class WorldLoader {
    private static final Logger LOGGER = Logger.getLogger(WorldLoader.class.getName());

    private static final HashMap<String, Class<?>> registeredObjects = new HashMap<>();
    private static final HashMap<String, Class<?>> registeredItems = new HashMap<>();

    public static void registerItem(String name, Object gameItem) {
        registeredItems.put(name, gameItem.getClass());
    }

    public static void registerObject(String name, Object gameObject) {
        registeredObjects.put(name, gameObject.getClass());
    }

    /**
     * Load level names
     *
     * @param folder The scenario names
     */
    public static ArrayList<WorldMeta> loadLevelNames(String folder) {
        File scenarioFolder = new File(folder);
        ArrayList<WorldMeta> metas = new ArrayList<>();
        if (scenarioFolder.exists()) {
            File[] scenarios = scenarioFolder.listFiles();
            if (scenarios != null) {
                for (File file : scenarios) {
                    if (file.getName().endsWith(".json")) {
                        try {
                            byte[] bytes = Files.readAllBytes(Path.of(file.getPath()));
                            JSONObject jsonLevel = new JSONObject(new String(bytes));
                            WorldMeta meta = new WorldMeta();
                            meta.id = jsonLevel.optString("id", "");
                            meta.name = jsonLevel.optString("name", "");
                            meta.icon = jsonLevel.optString("icon", "");
                            metas.add(meta);
                        } catch (IOException e) {
                            LOGGER.warning("WorldLoader: Cannot read world meta (" + e.getMessage() + ")");
                        }
                    }
                }
            }
        }
        return metas;
    }

    /**
     * Load level using level id as level file name (without extension)
     *
     * @param id The level id
     */
    public static void loadLevel(String id) {
        loadLevel(id, MagicAdventure.SCENARIOS_FOLDER, MagicAdventure.SAVES_FOLDER);
    }

    /**
     * Load level using level id as level file name (without extension)
     *
     * @param id             The level id
     * @param templateFolder The levels folder
     */
    public static void loadLevel(String id, String templateFolder, String saveFolder) {
        if (World.getInstance() == null) {
            LOGGER.severe("WorldLoader: World not initialized");
            return;
        }
        Path pathToLevelTemplate = Path.of(templateFolder + "/" + id + ".json");
        Path pathToLevelSave = Path.of(saveFolder + "/" + id + ".json");
        if (!Files.exists(pathToLevelTemplate)) {
            LOGGER.severe("WorldLoader: Level " + id + " not found");
            return;
        }
        if (!Files.exists(pathToLevelSave)) {
            try {
                Path pathToSave = Files.createFile(pathToLevelSave);
                Files.writeString(pathToSave, "{}");
            } catch (IOException e) {
                LOGGER.warning("WorldLoader: Save " + id + " not created");
                LOGGER.info("WorldLoader: Loading has been stop");
                return;
            }
        }
        try {
            byte[] templateBytes = Files.readAllBytes(pathToLevelTemplate);
            byte[] saveBytes = Files.readAllBytes(pathToLevelSave);
            JSONObject jsonLevel = new JSONObject(new String(templateBytes));
            JSONObject jsonSave = new JSONObject(new String(saveBytes));
            // Load template ...
            JSONObject jsonTemplate = jsonLevel.optJSONObject("template", new JSONObject());

            // Template components
            JSONArray groundComponents = jsonTemplate.optJSONArray("ground", new JSONArray());
            JSONArray middleComponents = jsonTemplate.optJSONArray("middle", new JSONArray());
            JSONArray topComponents = jsonTemplate.optJSONArray("top", new JSONArray());

            loadTemplateLayer("ground", groundComponents);
            loadTemplateLayer("middle", middleComponents);
            loadTemplateLayer("top", topComponents);

            // Load player ...
            JSONObject jsonPlayer = jsonLevel.optJSONObject("player", new JSONObject());
            JSONObject jsonPlayerSave = jsonSave.optJSONObject("player", new JSONObject());

            loadPlayer(jsonPlayer, jsonPlayerSave);

            // Load entities ...
            JSONObject jsonEntities = jsonLevel.optJSONObject("entities", null);
            if (jsonEntities != null) {
                JSONObject jsonSmith = jsonEntities.optJSONObject("smith", null);
                if (jsonSmith != null) {
                    Smith smith = new Smith();
                    JSONObject jsonPos = jsonSmith.optJSONObject("spawn_point", new JSONObject());
                    smith.getWorldPos().set(
                            jsonPos.optDouble("x", 0),
                            jsonPos.optDouble("y", 0)
                    );
                    World.getInstance().addEntity(smith);
                }
            }
            // Load enemies ...
            // Load spawners ...
            JSONArray jsonSpawners = jsonSave.optJSONArray("spawners",
                    jsonLevel.optJSONArray("spawners", new JSONArray()));
            World world = World.getInstance();
            int countSpawners = 0;
            for (Object obj : jsonSpawners) {
                JSONObject jsonSpawner = (JSONObject) obj;
                String name = jsonSpawner.optString("name", "");
                GameObject o = getGameObject(name);
                if (o == null) {
                    LOGGER.warning("Game object " + name + " not found");
                    continue;
                }
                JSONObject jsonPos = jsonSpawner.optJSONObject("position", new JSONObject());
                Vector pos = new Vector(
                        jsonPos.optDouble("x", 0),
                        jsonPos.optDouble("y", 0)
                );
                o.getWorldPos().set(pos);
                if (o instanceof Spawner) {
                    ((Spawner) o).setCoolDown(jsonSpawner.optDouble("cool_down", 1));
                    ((Spawner) o).setHealthPoints(jsonSpawner.optDouble("health_points", 100));
                    countSpawners += 1;
                }
                world.addEntity(o);
            }
            world.setMaxDestroyedSpawners(countSpawners);
        } catch (IOException e) {
            LOGGER.severe("WorldLoader: cannot read file (" + e.getMessage() + ")");
        } catch (Exception e) {
            LOGGER.warning("WorldLoader: parsing exception (" + e.getMessage() + ")");
        }
    }

    /**
     * Load player
     *
     * @param jsonPlayer     The json player
     * @param jsonPlayerSave The json player save
     */
    public static void loadPlayer(JSONObject jsonPlayer, JSONObject jsonPlayerSave) {
        Player player = World.getInstance().getPlayer();
        // Health points
        player.setHealthPoints(jsonPlayerSave.optDouble(
                "health_points", jsonPlayer.optDouble("health_points", 10)));

        // Spawn point
        JSONObject jsonSpawnPoint = jsonPlayerSave.optJSONObject("spawn_point",
                jsonPlayer.optJSONObject("spawn_point", new JSONObject()));
        player.getSpawnPoint().set(
                jsonSpawnPoint.optDouble("x", 0),
                jsonSpawnPoint.optDouble("y", 0)
        );
        player.getWorldPos().set(
                jsonSpawnPoint.optDouble("x", 0),
                jsonSpawnPoint.optDouble("y", 0)
        );
        // Inventory
        JSONObject jsonInventory = jsonPlayerSave.optJSONObject("inventory",
                jsonPlayer.optJSONObject("inventory", new JSONObject()));
        if (jsonInventory.has("weapon")) {
            Item weapon = getItem(jsonInventory.optString("weapon", "magic_stuff"));
            if (weapon != null) {
                player.getInventory().setWeapon(weapon);
            }
        }
    }

    /**
     * Load layer template
     *
     * @param layerName      The layer name
     * @param jsonComponents The template components
     */
    public static void loadTemplateLayer(String layerName, JSONArray jsonComponents) {
        if (World.getInstance() == null) {
            LOGGER.severe("WorldLoader: World not initialized");
            return;
        }
        for (Object obj : jsonComponents) {
            JSONObject jsonComponent = (JSONObject) obj;
            if (!jsonComponent.has("name") || !jsonComponent.has("type"))
                continue;
            String name = jsonComponent.getString("name");
            if (!hasGameObject(name)) {
                LOGGER.warning("Game object " + name + " not found");
                continue;
            }
            String type = jsonComponent.getString("type");
            if (type.equals("grid") && jsonComponent.has("grid")) {
                JSONObject jsonPosition = jsonComponent.optJSONObject("position", new JSONObject());
                JSONObject jsonGrid = jsonComponent.getJSONObject("grid");
                int count_x = jsonGrid.getInt("count_x");
                int count_y = jsonGrid.getInt("count_y");
                int gap_x, gap_y;
                if (jsonGrid.has("gap")) {
                    gap_x = gap_y = jsonGrid.getInt("gap");
                } else {
                    JSONObject gap = jsonGrid.optJSONObject("gap");
                    if (gap == null) {
                        gap_x = gap_y = 1;
                    } else {
                        gap_x = gap.getInt("x");
                        gap_y = gap.getInt("y");
                    }
                }
                Vector worldPos = new Vector(
                        jsonPosition.optDouble("x",0),
                        jsonPosition.optDouble("y",0)
                );
                for (int j = 0; j < count_y; j++) {
                    for (int i = 0; i < count_x; i++) {
                        GameObject o = getGameObject(name);
                        if (o == null) {
                            LOGGER.warning("Game object " + name + " not found");
                            break;
                        }
                        o.getWorldPos().set(new Vector(i * gap_x, j * gap_y).plus(worldPos));
                        // Add created game object to world layer
                        addGameObjectToWorldLayer(o, layerName);
                        LOGGER.finest("Game object " + o.getName() + " was added");
                    }
                }
            } else if (type.equals("positions") && jsonComponent.has("positions")) {
                JSONArray jsonPositions = jsonComponent.getJSONArray("positions");
                for (Object objPos : jsonPositions) {
                    JSONObject jsonPos = (JSONObject) objPos;
                    GameObject o = getGameObject(name);
                    if (o == null) {
                        LOGGER.warning("Game object " + name + " not found");
                        break;
                    }
                    o.getWorldPos().set(
                            jsonPos.optDouble("x", 0),
                            jsonPos.optDouble("y", 0));
                    // Add created game object to world layer
                    addGameObjectToWorldLayer(o, layerName);
                    LOGGER.finest("Game object " + o.getName() + " was added");
                }
            }
        }
    }

    /**
     * Add game object to world layer
     *
     * @param o         The Game object
     * @param layerName The layer name
     */
    public static void addGameObjectToWorldLayer(GameObject o, String layerName) {
        World world = World.getInstance();
        if (world == null) {
            LOGGER.severe("WorldLoader: World not initialized");
            return;
        }
        switch (layerName) {
            case "ground":
                world.getGroundLayer().add(o);
                break;
            case "middle":
                world.getMiddleLayer().add(o);
                break;
            case "top":
                world.getTopLayer().add(o);
                break;
            default:
                LOGGER.warning("WorldLoader: Layer " + layerName + " not found");
                break;
        }
    }

    /**
     * Gte item by name
     *
     * @param name The item name
     */
    public static Item getItem(String name) {
        Class<?> clazz = registeredItems.get(name);
        if (clazz == null)
            return null;
        try {
            return (Item) clazz.getDeclaredConstructor().newInstance();
        } catch (InvocationTargetException | InstantiationException | IllegalAccessException |
                 NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Get game object by name
     *
     * @param name The game object name
     */
    public static GameObject getGameObject(String name) {
        Class<?> clazz = registeredObjects.get(name);
        if (clazz == null)
            return null;
        try {
            return (GameObject) clazz.getDeclaredConstructor().newInstance();
        } catch (InvocationTargetException | InstantiationException | IllegalAccessException |
                 NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Checks game object in registry
     *
     * @param name The game object name
     */
    public static boolean hasGameObject(String name) {
        return registeredObjects.containsKey(name);
    }
}
