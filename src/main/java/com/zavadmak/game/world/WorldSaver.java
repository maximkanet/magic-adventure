package com.zavadmak.game.world;

import com.zavadmak.game.GameObject;
import com.zavadmak.game.MagicAdventure;
import com.zavadmak.game.domain.Player;
import com.zavadmak.game.domain.spawners.Spawner;
import com.zavadmak.game.utils.Vector;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.logging.Logger;

public class WorldSaver {
    private static final Logger LOGGER = Logger.getLogger(WorldSaver.class.getName());

    public static void save(String levelId) {
        save(levelId, MagicAdventure.SAVES_FOLDER);
    }

    public static void save(String levelId, String folder) {
        if (World.getInstance() == null) {
            LOGGER.warning("WorldSaver: world is not initialized");
            return;
        }

        Path pathToSave = Path.of(folder + "/" + levelId + ".json");
        try {
            if (!Files.exists(pathToSave)) {
                Files.createFile(pathToSave);
            }
            JSONObject jsonSave = new JSONObject();
            jsonSave.put("player", getJSONPlayer());
            jsonSave.put("spawners", getJSONSpawners());
            Files.writeString(pathToSave, jsonSave.toString());
        } catch (IOException e) {
            LOGGER.severe("WorldSaver: error write file (" + e.getMessage() + ")");
        } catch (Exception e) {
            LOGGER.severe("WorldSever: unknown exception" + e.getMessage());
        }
    }

    public static JSONObject getJSONPlayer() {
        if (World.getInstance() == null) {
            LOGGER.warning("WorldSaver: world is not initialized");
            return new JSONObject();
        }
        Player player = World.getInstance().getPlayer();
        JSONObject jsonPlayer = new JSONObject();
        jsonPlayer.put("health_points", player.getHealthPoints());
        jsonPlayer.put("spawn_point", getVector(player.getWorldPos()));

        JSONObject jsonInventory = new JSONObject();
        jsonInventory.put("weapon", player.getInventory().getWeapon().getName());

        jsonPlayer.put("inventory", jsonInventory);
        return jsonPlayer;
    }

    public static JSONArray getJSONSpawners() {
        if (World.getInstance() == null) {
            LOGGER.warning("WorldSaver: world is not initialized");
            return new JSONArray();
        }

        JSONArray jsonSpawners = new JSONArray();
        ArrayList<GameObject> entities = World.getInstance().getEntities();
        for (GameObject obj : entities) {
            if (obj instanceof Spawner) {
                JSONObject jsonSpawner = new JSONObject();
                jsonSpawner.put("name", obj.getName());
                jsonSpawner.put("health_points", ((Spawner) obj).getHealthPoints());
                jsonSpawner.put("position", getVector(obj.getWorldPos()));
                jsonSpawner.put("cool_down", ((Spawner) obj).getCoolDown());
                jsonSpawners.put(jsonSpawner);
            }
        }

        return jsonSpawners;
    }

    private static JSONObject getVector(Vector v) {
        JSONObject jsonV = new JSONObject();
        jsonV.put("x", v.getX());
        jsonV.put("y", v.getY());
        return jsonV;
    }
}
