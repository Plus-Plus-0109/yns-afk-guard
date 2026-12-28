package com.yanostar.ynsafkguard;

import com.mojang.blaze3d.platform.InputConstants;
import com.yanostar.ynsafkguard.config.ConfigManager;
import com.yanostar.ynsafkguard.hud.GuardHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class YnsAfkGuardClient implements ClientModInitializer {
    public static final String MOD_ID = "ynsafkguard";
    public static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        ConfigManager.load();

        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.ynsafkguard.toggle",
                InputConstants.Type.KEYBOARD,
                InputConstants.UNKNOWN.getValue(),
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(GuardManager::onClientTick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "guard_status"), new GuardHud());
    }
}
