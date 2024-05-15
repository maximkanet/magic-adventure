package com.zavadmak.game.utils.scenario;

import com.zavadmak.game.utils.Vector;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class Template implements Parser {
    public String id;
    public String name;
    public final ArrayList<Layer> layers = new ArrayList<>();
    public final ArrayList<Void> entities = new ArrayList<>();

    public static class Layer implements Parser {
        public String name;
        public final ArrayList<Component> components = new ArrayList<>();

        @Override
        public void parse(JSONObject obj) {
            if (obj == null)
                return;
            name = obj.getString("name");
            JSONArray jsonComponents = obj.optJSONArray("components", new JSONArray());
            jsonComponents.forEach((o) -> {
                Component component = new Component();
                component.parse((JSONObject) o);
                components.add(component);
            });
        }

        public static class Component implements Parser {
            public String type = null;
            public String className = null;
            public Asset asset = new Asset();
            public Transform transform = new Transform();
            public Grid grid = new Grid();
            public final ArrayList<Vector> positions = new ArrayList<>();

            public boolean isPositions() {
                return !positions.isEmpty() && type.equals("positions");
            }

            public boolean isGrid() {
                return grid != null && type.equals("grid");
            }

            @Override
            public void parse(JSONObject obj) {
                if (obj == null)
                    return;
                type = obj.optString("type", "position");
                className = obj.optString("class");
                asset.parse(obj.optJSONObject("asset"));
                transform.parse(obj.optJSONObject("transform"));
                if(type.equals("grid") && obj.has("grid")) {
                    // resolve grid
                    grid = new Grid();
                    grid.parse(obj.getJSONObject("grid"));
                } else if (type.equals("positions") && obj.has("positions")) {
                    JSONArray jsonPositions = obj.getJSONArray("positions");
                    jsonPositions.forEach((o) -> {
                        JSONObject jsonPos = (JSONObject) o;
                        positions.add(new Vector(jsonPos.optDouble("x", 0), jsonPos.optDouble("y", 0)));
                    });
                }
            }

            public static class Grid implements Parser{
                public int countX = 1, countY = 1;

                @Override
                public void parse(JSONObject obj) {
                    if (obj == null) {
                        return;
                    }
                    countX = obj.optInt("count_x", 1);
                    countY = obj.optInt("count_y", 1);
                }
            }

            public static class Asset implements Parser {
                public String path;
                public Resolution resolution = new Resolution();

                @Override
                public void parse(JSONObject obj) {
                    if (obj == null)
                        return;
                    path = obj.optString("path");
                    resolution.parse(obj.optJSONObject("resolution"));
                }

                /**
                 * Default resolution is 64x64
                 */
                public static class Resolution implements Parser {
                    public double width = 64;
                    public double height = 64;

                    @Override
                    public void parse(JSONObject obj) {
                        if(obj == null)
                            return;
                        width = obj.optDouble("width", 64);
                        height = obj.optDouble("height", 64);
                    }
                }
            }

            public static class Transform implements Parser {
                public final Vector position = new Vector();
                public double rotation = 0;

                @Override
                public void parse(JSONObject obj) {
                    if (obj == null)
                        return;
                    JSONObject jsonPos = obj.optJSONObject("position");
                    if(jsonPos != null) {
                        position.set(jsonPos.getDouble("x"), jsonPos.getDouble("y"));
                    }
                    if(obj.has("rotation")) {
                        rotation = obj.getDouble("rotation");
                    }
                }
            }
        }
    }

    public static class Entity implements Parser {
        public String name = null;
        public Class<?> clazz = null;
        public double healthPoints = 10;
        public Vector position = new Vector();
        public Inventory inventory = null;
        public Weapon currentWeapon = null;

        public static class Inventory{}
        public static class Weapon{}

        @Override
        public void parse(JSONObject obj) {
            if(obj == null)
                return;
            name = obj.optString("name");
            String clazz = obj.optString("class");
            healthPoints = obj.optDouble("health_points", 10);
            JSONObject jsonPosition = obj.optJSONObject("position");
            if (jsonPosition != null){
                position.set(
                        jsonPosition.optDouble("x", 0),
                        jsonPosition.optDouble("y", 0));
            }
            // inventory ...
            // current_weapon ...
        }
    }

    public void parse(JSONObject obj) {
        if (obj == null)
            return;
        id = obj.optString("id", null);
        name = obj.optString("name", null);
        JSONArray jsonLayers = obj.optJSONArray("layers", new JSONArray());
        jsonLayers.forEach(o -> {
            JSONObject jsonLayer = (JSONObject) o;
            Layer layer = new Layer();
            layer.parse(jsonLayer);
            layers.add(layer);
        });

        JSONArray jsonEntities = obj.optJSONArray("entities", new JSONArray());
        jsonEntities.forEach(o -> {
            JSONObject jsonEntity = (JSONObject) o;
            Entity entity = new Entity();
            entity.parse(jsonEntity);
        });
    }
}
