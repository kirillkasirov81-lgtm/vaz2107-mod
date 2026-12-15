package com.vaz2107.wheel;

public enum RimStyle {
    VOSSEN("vossen", "rim.vaz2107.vossen"),
    BBS_GOLD("bbs_gold", "rim.vaz2107.bbs_gold"),
    SSR_WHITE("ssr_white", "rim.vaz2107.ssr_white"),
    CHROME_DISH("chrome_dish", "rim.vaz2107.chrome_dish");

    private final String id;
    private final String translationKey;

    RimStyle(String id, String translationKey) {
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
