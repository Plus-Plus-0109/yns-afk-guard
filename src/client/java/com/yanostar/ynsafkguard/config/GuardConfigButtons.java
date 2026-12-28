package com.yanostar.ynsafkguard.config;

import com.yanostar.ynsafkguard.YnsAfkGuardClient;
import com.yanostar.ynsafkguard.mixin.ScreenAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import me.shedaniel.clothconfig2.api.ConfigScreen;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Replaces Cloth's default bottom buttons with Apply / Cancel / OK.
 *
 * <p>Apply saves and stays, Cancel closes without saving, OK saves and closes.</p>
 */
final class GuardConfigButtons {
    private GuardConfigButtons() {
    }

    static void install(Screen screen, Screen parent) {
        if (!(screen instanceof ConfigScreen configScreen)) {
            return;
        }

        List<Button> bottom = new ArrayList<>();
        for (GuiEventListener child : screen.children()) {
            if (child instanceof Button button
                    && button.getY() >= screen.height - 40
                    && button.getWidth() >= 100) {
                bottom.add(button);
            }
        }
        bottom.sort(Comparator.comparingInt(Button::getX));
        for (Button button : bottom) {
            button.visible = false;
            button.active = false;
        }

        int height = 20;
        int y = screen.height - 27;
        if (!bottom.isEmpty()) {
            height = bottom.get(0).getHeight();
            y = bottom.get(0).getY();
        }

        int width = 100;
        int gap = 5;
        int total = width * 3 + gap * 2;
        int left = screen.width / 2 - total / 2;

        InputConstants.Key originalKey = KeyMappingHelper.getBoundKeyOf(YnsAfkGuardClient.toggleKey);

        Button cancel = Button.builder(Component.translatable("ynsafkguard.config.cancel"),
                        button -> {
                            YnsAfkGuardClient.toggleKey.setKey(originalKey);
                            Minecraft.getInstance().gui.setScreen(parent);
                        })
                .bounds(left, y, width, height)
                .build();
        Button apply = Button.builder(Component.translatable("ynsafkguard.config.apply"),
                        button -> configScreen.saveAll(false))
                .bounds(left + width + gap, y, width, height)
                .build();
        Button ok = Button.builder(Component.translatable("ynsafkguard.config.ok"),
                        button -> {
                            configScreen.saveAll(false);
                            Minecraft.getInstance().gui.setScreen(parent);
                        })
                .bounds(left + (width + gap) * 2, y, width, height)
                .build();

        ScreenAccessor accessor = (ScreenAccessor) screen;
        accessor.ynsafkguard$addRenderableWidget(cancel);
        accessor.ynsafkguard$addRenderableWidget(apply);
        accessor.ynsafkguard$addRenderableWidget(ok);
    }
}
