package com.zavadmak.game.world;

import com.zavadmak.game.domain.FollowCamera;
import com.zavadmak.game.domain.GameObject;
import com.zavadmak.game.domain.Player;
import com.zavadmak.game.graphics.Texture;
import com.zavadmak.game.utils.ClassHelper;
import com.zavadmak.game.utils.Vector;
import com.zavadmak.game.utils.scenario.Template;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

public class WorldLoader {
    private static final Logger LOGGER = Logger.getLogger(WorldLoader.class.getName());

    public static World load(String scenario, String part) {
        Path path = Path.of("scenarios/" + scenario + "/parts/" + part + ".json");
        if (!Files.exists(path)) {
            LOGGER.severe("Scenario/Part: file not exists (path: " + path + ")");
            return null;
        }
        Player player = new Player();
        FollowCamera camera = new FollowCamera(player);
        World world = new World(camera, player);
        try {
            byte[] allBytes = Files.readAllBytes(path);
            JSONObject jsonPart = new JSONObject(new String(allBytes));
            Template template = new Template();
            template.parse(jsonPart);
            for (Template.Layer layer : template.layers) {
                String layerName = layer.name;
                for (Template.Layer.Component component : layer.components) {
                    ClassHelper classComponent = new ClassHelper(component.className);
                    classComponent.replacePrefix("@game", "com.zavadmak.game");
                    classComponent.prepare();
                    if (!classComponent.isPrepared()) {
                        // Class component not found. Go to the next component
                        continue;
                    }
                    // Prepare asset
                    Texture texture = null;
                    if (component.asset.path != null) {
                        texture = new Texture(component.asset.path,
                                component.asset.resolution.width,
                                component.asset.resolution.height);
                    }
                    if (component.isGrid()) {
                        for (int i = 0; i < component.grid.countY; i++) {
                            for (int j = 0; j < component.grid.countX; j++) {
                                GameObject o = (GameObject) classComponent.newInstance(
                                        component.asset.resolution.width,
                                        component.asset.resolution.height
                                );
                                Vector componentRelativePos = new Vector(j * component.asset.resolution.width,
                                        i * component.asset.resolution.height);
                                o.getWorldPos().set(componentRelativePos.plus(component.transform.position));
                                if (classComponent.hasPublicMethod("applyTexture") && texture != null) {
                                    classComponent.callMethod(o, "applyTexture", texture);
                                }
                                resolveLayer(world, layerName, o);
                            }
                        }
                    } else if (component.isPositions()) {
                        for (Vector pos: component.positions) {
                            GameObject o = (GameObject) classComponent.newInstance(
                                    component.asset.resolution.width,
                                    component.asset.resolution.height
                            );
                            o.getWorldPos().set(pos);
                            o.setAngle(component.transform.rotation);
                            if(classComponent.hasPublicMethod("applyTexture") && texture != null) {
                                classComponent.callMethod(o, "applyTexture", texture);
                            }
                            resolveLayer(world, layerName, o);
                        }
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.severe("Scenario: Cannot read part file");
            return null;
        } catch (Exception e) {
            LOGGER.severe("Scenario: " + e.getMessage());
        }
        return world;
    }

    private static void resolveLayer(World world, String layerName, GameObject o) {
        switch (layerName) {
            case "ground": {
                world.getGroundLayer().add(o);
                break;
            }
            case "middle": {
                world.getMiddleLayer().add(o);
                break;
            }
        }
    }
}
