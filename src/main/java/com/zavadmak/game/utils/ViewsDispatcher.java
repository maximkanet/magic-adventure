package com.zavadmak.game.utils;

import com.zavadmak.game.views.View;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.util.logging.Logger;

public class ViewsDispatcher {
    private static final Logger LOGGER = Logger.getLogger(ViewsDispatcher.class.getName());
    private View next;
    private View current;
    private final Scene sceneRef;

    private static ViewsDispatcher instance = null;

    private ViewsDispatcher(Scene s) {
        sceneRef = s;
    }

    /**
     * Initialize view dispatcher
     *
     * @param s The scene to dispatch
     */
    public static void init(Scene s) {
        if (instance != null) {
            LOGGER.severe("Views dispatcher already initialized");
            return;
        }
        instance = new ViewsDispatcher(s);
    }

    /**
     * Set null instance
     */
    public static void restore() {
        instance = null;
    }

    /**
     * Get instance of the ViewDispatcher.
     *
     * @return ViewDispatcher if view dispatcher is initialized, NULL otherwise
     */
    public static ViewsDispatcher getInstance() {
        return instance;
    }

    /**
     * Get reference to scene
     *
     * @return Scene
     */
    public Scene getSceneRef() {
        return sceneRef;
    }

    /**
     * Set next view
     *
     * @param v The view
     */
    public void setNext(View v) {
        next = v;
    }

    /**
     * Show the new scene content. Set next view as current, next view as null
     */
    public void show() {
        if (sceneRef == null) {
            LOGGER.severe("View dispatcher is not initialized");
            return;
        }
        current = next;
        next = null;
        sceneRef.setRoot((Parent) current);
    }
}
