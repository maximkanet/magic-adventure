package cz.cvut.fel.zavadmak.engine.scenario;

import java.util.ArrayList;

public class Scenarios {
    /**
     * Load scenario from folder
     *
     * @param path Path to scenario root folder
     */
    public static void load(String path) {

    }

    /**
     * Load scenario from folder using scenarios directory and scenario name
     *
     * @param dir  Scenarios library
     * @param name Name of scenario
     */
    public static void load(String dir, String name) {

    }

    public static void saveData(String path){}

    public static ArrayList<ScenarioMeta> getAvailableScenarioNames() {
        ArrayList<ScenarioMeta> scenarios = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            String id = "scenario-"+i;
            String title = "Scenario " + (i + 1);
            String description = "The description of the scenario " + (i + 1);
            scenarios.add(new ScenarioMeta(id, title, description));
        }
        return scenarios;
    }
}
