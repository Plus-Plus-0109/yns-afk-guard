package com.yanostar.ynsafkguard.mixin;

import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Gives the config-screen code access to {@link Screen#addRenderableWidget} so
 * the custom Apply / OK buttons can be added after Cloth has built its screen.
 */
@Mixin(Screen.class)
public interface ScreenAccessor {
    @Invoker("addRenderableWidget")
    GuiEventListener ynsafkguard$addRenderableWidget(GuiEventListener widget);
}
