package com.yanostar.ynsafkguard.config;

public final class GuardConfig {
    public ActivationMode damageProtection = ActivationMode.OFF;

    public ActivationMode lowHealthProtection = ActivationMode.OFF;
    public int lowHealthThreshold = 6;

    public ActivationMode lowHungerProtection = ActivationMode.OFF;
    public int lowHungerThreshold = 6;

    public ActivationMode lowTotemProtection = ActivationMode.OFF;
    public int lowTotemThreshold = 1;

    public ActivationMode creeperProtection = ActivationMode.OFF;
    public int creeperDistance = 8;

    public ActivationMode fireballProtection = ActivationMode.OFF;
    public int fireballDistance = 16;

    public ActivationMode fallProtection = ActivationMode.OFF;
    public boolean fallHeightAuto = true;
    public int fallTriggerPercent = 80;
    public int fallHeight = 24;

    public int fpsLimit = 10;

    public boolean lockKeyboard = true;
    public boolean lockMouse = true;

    public boolean showHud = true;
    public HudPosition hudPosition = HudPosition.CENTER_LOWER;
}
