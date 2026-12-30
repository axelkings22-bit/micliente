package com.micliente;

public enum Module {
    FPS("FPS", true, 4, 4),
    CPS("CPS", true, 4, 18),
    PING("Ping", true, 4, 32),
    COORDS("Coordenadas", true, 4, 46),
    KEYSTROKES("Keystrokes", true, 4, 64),
    ARMOR("Armadura", true, 4, 140),
    POTIONS("Pociones", true, 120, 4),
    ITEMS("Totems y manzanas", true, 120, 80),
    SPRINT("Toggle Sprint", false, -1, -1),
    CROSSHAIR("Mira propia", false, -1, -1);

    public final String label;
    public boolean enabled;
    public int x, y;
    public float scale = 1f;
    public int width = 60, height = 12;

    Module(String label, boolean enabled, int x, int y) {
        this.label = label;
        this.enabled = enabled;
        this.x = x;
        this.y = y;
    }

    public boolean isHud() {
        return this != SPRINT && this != CROSSHAIR;
    }
}
