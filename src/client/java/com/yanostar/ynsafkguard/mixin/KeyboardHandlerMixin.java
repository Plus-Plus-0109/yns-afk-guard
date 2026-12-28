package com.yanostar.ynsafkguard.mixin;

import com.yanostar.ynsafkguard.GuardManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * While the guard is active, everything except the toggle hotkey and ESC is
 * swallowed before vanilla can turn it into movement, hotbar or chat input.
 */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void ynsafkguard$onKeyPress(long window, int action, KeyEvent event, CallbackInfo ci) {
        if (action == 0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        boolean inGame = mc.gui.screen() == null;
        if (action == 1 && inGame && GuardManager.isHotkey(event)) {
            GuardManager.toggle();
            ci.cancel();
            return;
        }
        if (!GuardManager.isActive()) {
            return;
        }
        if (event.key() == InputConstants.KEY_ESCAPE) {
            // ESC is deliberately passed through: it releases the guard (handled
            // above) and vanilla then opens the pause menu.
            GuardManager.deactivate();
            return;
        }
        if (GuardManager.shouldLockKeyboard()) {
            ci.cancel();
        }
    }
}
