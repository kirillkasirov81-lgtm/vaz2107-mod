package com.vaz2107.wheel;

public enum TireType {
    SUMMER("summer", "tire.vaz2107.summer"),
    WINTER("winter", "tire.vaz2107.winter");

    private final String id;
    private final String translationKey;

    TireType(String id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    public String getId() {
        return id;
    }

    public String getTranslationKey() {
        return translationKey;
    }
}
