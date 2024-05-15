package com.zavadmak.game.utils.scenario;

import org.json.JSONObject;

public interface Parser {

    /**
     * JSON parser
     * @param obj The json object
     */
    void parse(JSONObject obj);
}
