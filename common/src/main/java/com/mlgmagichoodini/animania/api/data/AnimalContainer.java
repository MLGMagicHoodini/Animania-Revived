package com.mlgmagichoodini.animania.api.data;

import com.mlgmagichoodini.animania.api.interfaces.AnimaniaType;

public class AnimalContainer {

    private final AnimaniaType type;
    private final EntityGender gender;

    public AnimalContainer(AnimaniaType type, EntityGender gender) {
        this.type = type;
        this.gender = gender;
    }

    public AnimaniaType getType() {
        return type;
    }

    public EntityGender getGender() {
        return gender;
    }

    @Override
    public String toString() {
        return this.type.toString() + ":" + this.gender.toString();
    }

    public static AnimalContainer fromString(String string) {
        String[] parts = string.split(":");
        if (parts.length != 2) return null;

        try {
            EntityGender gender = EntityGender.valueOf(parts[1]);
            // AnimaniaType lookup will be wired once the type registry exists
            return null; // TODO: resolve AnimaniaType from parts[0]
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof AnimalContainer o) {
            return o.getGender() == this.getGender() && o.getType() == this.getType();
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.gender.hashCode() + this.type.hashCode();
    }
}