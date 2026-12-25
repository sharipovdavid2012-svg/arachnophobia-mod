package com.davadelux.arachnophobia;

public enum SpiderKind {
    HOUSE(false, 1.25F, 0x4A3A2E, 0x261C15, 0xD12A2A),
    WOLF(true, 1.25F, 0x5A4C3E, 0x2B241E, 0xFFD038),
    WIDOW(true, 1.0F, 0x111114, 0x050507, 0xFF1A1A),
    TARANTULA(true, 1.6F, 0x3D261B, 0x1A0F0A, 0xFF6B1A),
    WEAVER(true, 1.1F, 0x7A7E82, 0x383B3E, 0xC8FF3D),
    JUMPER(true, 0.78F, 0x2A2330, 0x141018, 0x38FFE8),
    TANK(true, 1.0F, 0x2C1B18, 0x120908, 0xFF002B);

    public final boolean canLeap;
    public final float baseScale;
    public final int primaryColor;
    public final int secondaryColor;
    public final int eyeColor;

    SpiderKind(boolean canLeap, float baseScale, int primaryColor, int secondaryColor, int eyeColor) {
        this.canLeap = canLeap;
        this.baseScale = baseScale;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.eyeColor = eyeColor;
    }
}
