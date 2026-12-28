package com.yanostar.ynsafkguard.mixin;

import com.yanostar.ynsafkguard.GuardManager;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Caps the framerate at the configured guard limit while the guard is active.
 *
 * <p>Overriding the tracker (instead of the limiter itself) matters: when the
 * player has "unlimited" FPS selected the vanilla frame loop skips the limiter
 * call entirely, so the limiter alone would never see a value to clamp.</p>
 */
@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin {
    @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true)
    private void ynsafkguard$capFramerate(CallbackInfoReturnable<Integer> cir) {
        if (GuardManager.isActive()) {
            cir.setReturnValue(GuardManager.getFpsLimit());
        }
    }
}
