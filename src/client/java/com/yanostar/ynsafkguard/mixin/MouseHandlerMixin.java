package com.yanostar.ynsafkguard.mixin;

import com.yanostar.ynsafkguard.GuardManager;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Freezes mouse clicks, wheel and camera movement while the guard is active.
 * The toggle hotkey may itself be bound to a mouse button.
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void ynsafkguard$onButton(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        boolean inGame = net.minecraft.client.Minecraft.getInstance().gui.screen() == null;
        if (action == 1 && inGame && GuardManager.isHotkeyMouse(info)) {
            GuardManager.toggle();
            ci.cancel();
            return;
        }
        if (GuardManager.isActive() && GuardManager.shouldLockMouse()) {
            ci.cancel();
        }
    }

    @Inject(method = "onMove", at = @At("HEAD"), cancellable = true)
    private void ynsafkguard$onMove(long window, double x, double y, double deltaX, double deltaY, CallbackInfo ci) {
        if (GuardManager.isActive() && GuardManager.shouldLockMouse()) {
            ci.cancel();
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void ynsafkguard$onScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (GuardManager.isActive() && GuardManager.shouldLockMouse()) {
            ci.cancel();
        }
    }

    @Inject(method = "handleAccumulatedMovement", at = @At("HEAD"), cancellable = true)
    private void ynsafkguard$handleAccumulatedMovement(CallbackInfo ci) {
        if (GuardManager.isActive() && GuardManager.shouldLockMouse()) {
            ci.cancel();
        }
    }
}
