package com.zavadmak.game.world;

import com.zavadmak.game.GameObject;
import com.zavadmak.game.domain.Player;
import com.zavadmak.game.domain.Smith;
import com.zavadmak.game.domain.items.Item;
import com.zavadmak.game.domain.spawners.Spawner;
import com.zavadmak.game.utils.Vector;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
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
     * Load level using level id as level file name (without extension)
     *
     * @param id The level id
     */
    public static void loadLevel(String id) {
        loadLevel(id, "scenarios");
    }

    /**
     * Load level using level id as level file name (without extension)
     *
     * @param id     The level id
     * @param folder The levels folder
     */
    public static void loadLevel(String id, String folder) {
        if (World.getInstance() == null) {
            LOGGER.severe("WorldLoader: World not initialized");
            return;
        }
        Path pathToLevel = Path.of(folder + "/" + id + ".json");
        if (!Files.exists(pathToLevel)) {
            LOGGER.severe("WorldLoader: Level " + id + " not found");
            return;
        }
        try {
            byte[] bytes = Files.readAllBytes(pathToLevel);
            JSONObject jsonLevel = new JSONObject(new String(bytes));
            // Load template ...
            JSONObject jsonTemplate = jsonLevel.optJSONObject("template", null);
            if (jsonTemplate != null) {
                // Ground layers
                JSONArray groundComponents = jsonTemplate.optJSONArray("ground", new JSONArray());
                JSONArray middleComponents = jsonTemplate.optJSONArray("middle", new JSONArray());
                JSONArray topComponents = jsonTemplate.optJSONArray("top", new JSONArray());

                loadTemplateLayer("ground", groundComponents);
                loadTemplateLayer("middle", middleComponents);
                loadTemplateLayer("top", topComponents);
            }
            // Load player ...
            JSONObject jsonPlayer = jsonLevel.optJSONObject("player", null);
            if (jsonPlayer != null) {
                Player player = World.getInstance().getPlayer();
                player.setHealthPoints(jsonPlayer.optDouble("health_points", 10));
                JSONObject jsonSpawnPoint = jsonPlayer.optJSONObject("spawn_point", null);
                if (jsonSpawnPoint != null) {
                    player.getWorldPos().set(
                            jsonSpawnPoint.optDouble("x", 0),
                            jsonSpawnPoint.optDouble("y", 0)
                    );
                }
                // Inventory
                JSONObject jsonInventory = jsonPlayer.optJSONObject("inventory", new JSONObject());
                Item weapon = getItem(jsonInventory.getString("weapon"));
                if (weapon != null) {
                    player.getInventory().setWeapon(weapon);
                }
            }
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
            JSONArray jsonSpawners = jsonLevel.optJSONArray("spawners", null);
            if (jsonSpawners != null) {
                World world = World.getInstance();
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
                    }
                    world.addEntity(o);
                }
            }
        } catch (IOException e) {
            LOGGER.severe("WorldLoader: cannot read file (" + e.getMessage() + ")");
        } catch (Exception e) {
            LOGGER.warning("WorldLoader: parsing exception (" + e.getMessage() + ")");
        }
    }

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
                for (int j = 0; j < count_y; j++) {
                    for (int i = 0; i < count_x; i++) {
                        GameObject o = getGameObject(name);
                        if (o == null) {
                            LOGGER.warning("Game object " + name + " not found");
                            break;
                        }
                        o.getWorldPos().set(i * gap_x, j * gap_y);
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

    public static boolean hasGameObject(String name) {
        return registeredObjects.containsKey(name);
    }
}
