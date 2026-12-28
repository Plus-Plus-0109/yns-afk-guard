package com.yanostar.ynsafkguard;

import com.mojang.blaze3d.platform.InputConstants;
import com.yanostar.ynsafkguard.config.ActivationMode;
import com.yanostar.ynsafkguard.config.ConfigManager;
import com.yanostar.ynsafkguard.config.GuardConfig;
import net.minecraft.client.gui.screens.PauseScreen;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

/**
 * Owns the guard state machine: activation, the per-tick safety checks and the
 * "pause or disconnect" reaction.
 */
public final class GuardManager {
    private static final long TRIGGER_HUD_MILLIS = 6000L;

    private static boolean active;
    private static ClientLevel activeLevel;
    private static int lastHealth = -1;
    private static int lastHurtTime = -1;
    private static String lastTriggerKey;
    private static long lastTriggerAt;

    private GuardManager() {
    }

    public static boolean isActive() {
        return active;
    }

    public static int getFpsLimit() {
        return ConfigManager.get().fpsLimit;
    }

    public static boolean shouldLockKeyboard() {
        return ConfigManager.get().lockKeyboard;
    }

    public static boolean shouldLockMouse() {
        return ConfigManager.get().lockMouse;
    }

    public static String getLastTriggerKey() {
        return lastTriggerKey;
    }

    public static boolean isTriggerHudVisible() {
        return lastTriggerKey != null && System.currentTimeMillis() - lastTriggerAt < TRIGGER_HUD_MILLIS;
    }

    public static void toggle() {
        if (active) {
            deactivate();
        } else {
            activate();
        }
    }

    public static void activate() {
        Minecraft mc = Minecraft.getInstance();
        if (active || mc.player == null || mc.level == null || mc.gui.screen() != null || mc.isPaused()) {
            return;
        }
        active = true;
        activeLevel = mc.level;
        LocalPlayer player = mc.player;
        lastHealth = Math.round(player.getHealth());
        lastHurtTime = player.hurtTime;
        lastTriggerKey = null;
        lastTriggerAt = 0L;
        if (ConfigManager.get().lockKeyboard) {
            KeyMapping.releaseAll();
        }
        player.sendOverlayMessage(Component.translatable("ynsafkguard.message.enabled"));
    }

    public static void deactivate() {
        if (!active) {
            return;
        }
        reset();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.sendOverlayMessage(Component.translatable("ynsafkguard.message.disabled"));
        }
    }

    private static void reset() {
        active = false;
        activeLevel = null;
        lastTriggerKey = null;
        lastTriggerAt = 0L;
        if (ConfigManager.get().lockKeyboard) {
            KeyMapping.releaseAll();
        }
    }

    public static void onClientTick(Minecraft mc) {
        if (!active) {
            return;
        }
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.level != activeLevel || player.isDeadOrDying()) {
            reset();
            return;
        }

        GuardConfig config = ConfigManager.get();
        int health = Math.round(player.getHealth());
        int food = player.getFoodData().getFoodLevel();
        int totems = countTotems(player);

        if (allowed(config.damageProtection, mc)) {
            boolean hurtStarted = player.hurtTime > 0 && lastHurtTime == 0;
            boolean healthDropped = lastHealth >= 0 && health < lastHealth;
            if (hurtStarted || healthDropped) {
                trigger("ynsafkguard.trigger.damage", mc);
                return;
            }
        }
        if (allowed(config.lowHealthProtection, mc) && health < config.lowHealthThreshold) {
            trigger("ynsafkguard.trigger.health", mc);
            return;
        }
        if (allowed(config.lowHungerProtection, mc) && food < config.lowHungerThreshold) {
            trigger("ynsafkguard.trigger.hunger", mc);
            return;
        }
        if (allowed(config.lowTotemProtection, mc) && totems < config.lowTotemThreshold) {
            trigger("ynsafkguard.trigger.totem", mc);
            return;
        }
        if (allowed(config.creeperProtection, mc) && creeperNear(mc, config.creeperDistance)) {
            trigger("ynsafkguard.trigger.creeper", mc);
            return;
        }
        if (allowed(config.fireballProtection, mc) && ghastFireballNear(mc, config.fireballDistance)) {
            trigger("ynsafkguard.trigger.fireball", mc);
            return;
        }
        if (allowed(config.fallProtection, mc) && fallRisk(player, config)) {
            trigger("ynsafkguard.trigger.fall", mc);
            return;
        }

        lastHealth = health;
        lastHurtTime = player.hurtTime;
    }

    private static void trigger(String reasonKey, Minecraft mc) {
        reset();
        lastTriggerKey = reasonKey;
        lastTriggerAt = System.currentTimeMillis();

        Component reason = Component.translatable(reasonKey);
        if (mc.player != null) {
            mc.player.sendSystemMessage(Component.translatable("ynsafkguard.message.triggered", reason));
        }

        if (isTrueSingleplayer(mc)) {
            // Same as pressing ESC in singleplayer: the full pause menu opens and
            // the integrated server pauses on the next tick.
            mc.gui.setScreen(new PauseScreen(true));
        } else if (mc.getConnection() != null) {
            mc.disconnect(new DisconnectedScreen(
                    new TitleScreen(),
                    Component.translatable("ynsafkguard.disconnect.title"),
                    Component.translatable("ynsafkguard.disconnect.reason", reason)
            ), false);
        }
    }

    /**
     * ALWAYS means "singleplayer pauses, multiplayer disconnects"; SINGLEPLAYER
     * only runs where pausing is actually possible.
     */
    private static boolean allowed(ActivationMode mode, Minecraft mc) {
        if (mode == ActivationMode.OFF) {
            return false;
        }
        if (mode == ActivationMode.ALWAYS) {
            return true;
        }
        return isTrueSingleplayer(mc);
    }

    private static boolean isTrueSingleplayer(Minecraft mc) {
        if (!mc.hasSingleplayerServer()) {
            return false;
        }
        var server = mc.getSingleplayerServer();
        return server != null && !server.isPublished();
    }

    public static int countTotems(LocalPlayer player) {
        Inventory inventory = player.getInventory();
        int count = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && stack.getItem() == Items.TOTEM_OF_UNDYING) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static boolean creeperNear(Minecraft mc, int range) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return false;
        }
        double r = range;
        AABB box = player.getBoundingBox().inflate(r);
        for (Creeper creeper : mc.level.getEntitiesOfClass(Creeper.class, box,
                entity -> entity.isAlive() && !entity.isRemoved())) {
            if (creeper.distanceToSqr(player) <= r * r) {
                return true;
            }
        }
        return false;
    }

    private static boolean ghastFireballNear(Minecraft mc, int range) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return false;
        }
        double r = range;
        AABB box = player.getBoundingBox().inflate(r);
        for (LargeFireball fireball : mc.level.getEntitiesOfClass(LargeFireball.class, box,
                entity -> entity.isAlive() && !entity.isRemoved())) {
            // LargeFireball is the projectile ghasts shoot; the owner reference is
            // not reliably available on the client, so the class check is enough.
            if (fireball.distanceToSqr(player) <= r * r) {
                return true;
            }
        }
        return false;
    }

    private static boolean fallRisk(LocalPlayer player, GuardConfig config) {
        if (player.isSpectator() || player.getAbilities().flying || player.onGround()
                || player.isInWater() || player.isInLava() || player.onClimbable()
                || player.isFallFlying() || player.isPassenger()) {
            return false;
        }
        double fallDistance = player.fallDistance;
        if (fallDistance < 1.0) {
            return false;
        }
        double threshold;
        if (config.fallHeightAuto) {
            threshold = autoFallHeight(player) * config.fallTriggerPercent / 100.0;
        } else {
            threshold = config.fallHeight;
        }
        return fallDistance >= threshold;
    }

    /**
     * Rough lethal fall height from current health and armour, ignoring
     * Protection / Feather Falling enchantments (so it errs on the safe side).
     */
    private static double autoFallHeight(LocalPlayer player) {
        double health = Math.max(1.0, player.getHealth() + player.getAbsorptionAmount());
        double reduction = Math.min(0.8, player.getArmorValue() * 0.04);
        double rawDamage = health / (1.0 - reduction);
        return 3.0 + Math.ceil(rawDamage) + 1.0;
    }

    public static boolean isHotkey(KeyEvent event) {
        KeyMapping key = YnsAfkGuardClient.toggleKey;
        if (key == null || event.key() == InputConstants.KEY_ESCAPE) {
            return false;
        }
        return key.matches(event);
    }

    public static boolean isHotkeyMouse(MouseButtonInfo info) {
        KeyMapping key = YnsAfkGuardClient.toggleKey;
        if (key == null) {
            return false;
        }
        InputConstants.Key bound = KeyMappingHelper.getBoundKeyOf(key);
        return bound.getType() == InputConstants.Type.MOUSE && bound.getValue() == info.button();
    }
}
