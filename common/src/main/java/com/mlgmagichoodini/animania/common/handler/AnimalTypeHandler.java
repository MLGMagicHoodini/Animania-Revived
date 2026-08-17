package com.mlgmagichoodini.animania.common.handler;

import com.mlgmagichoodini.animania.api.interfaces.AnimaniaType;

import java.util.HashMap;
import java.util.Map;

public class AnimalTypeHandler {

    private static final Map<String, Class<? extends AnimaniaType>> animalTypes = new HashMap<>();

    public static void register(String name, Class<? extends AnimaniaType> type) {
        animalTypes.put(name, type);
    }

    public static AnimaniaType getType(String typeName, String name) {
        Class<? extends AnimaniaType> type = animalTypes.get(typeName);
        if (type == null)
            return null;

        for (AnimaniaType t : type.getEnumConstants()) {
            if (t.toString().equals(name))
                return t;
        }

        return null;
    }
}