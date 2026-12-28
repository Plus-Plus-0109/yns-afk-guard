package com.yanostar.ynsafkguard.mixin;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.InputConstants;
import me.shedaniel.clothconfig2.gui.AbstractConfigScreen;
import me.shedaniel.clothconfig2.gui.entries.SelectionListEntry;
import me.shedaniel.clothconfig2.gui.entries.SubCategoryListEntry;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Cloth's enum/selector entries only advance on left click. Right-clicking the
 * selector button now moves to the previous value instead.
 */
@Mixin(AbstractConfigScreen.class)
public abstract class ConfigScreenRightClickMixin {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void ynsafkguard$rightClickPrevious(MouseButtonEvent event, boolean doubleClick,
                                                CallbackInfoReturnable<Boolean> cir) {
        if (event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
            return;
        }
        AbstractConfigScreen screen = (AbstractConfigScreen) (Object) this;
        for (java.util.List<me.shedaniel.clothconfig2.api.AbstractConfigEntry<?>> entries : screen.getCategorizedEntries().values()) {
            for (me.shedaniel.clothconfig2.api.AbstractConfigEntry<?> entry : entries) {
                if (handle(entry, event.x(), event.y())) {
                    cir.setReturnValue(true);
                    return;
                }
            }
        }
    }

    private static boolean handle(GuiEventListener element, double mouseX, double mouseY) {
        if (element instanceof SelectionListEntry<?> selection) {
            SelectionListEntryAccessor<?> accessor = (SelectionListEntryAccessor<?>) selection;
            Button button = accessor.ynsafkguard$getButtonWidget();
            if (button.isMouseOver(mouseX, mouseY)) {
                previous(selection);
                return true;
            }
            return false;
        }
        if (element instanceof SubCategoryListEntry subCategory) {
            for (GuiEventListener child : subCategory.children()) {
                if (handle(child, mouseX, mouseY)) {
                    return true;
                }
            }
        }
        return false;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void previous(SelectionListEntry selection) {
        SelectionListEntryAccessor accessor = (SelectionListEntryAccessor) selection;
        ImmutableList values = accessor.ynsafkguard$getValues();
        if (values.isEmpty()) {
            return;
        }
        AtomicInteger index = accessor.ynsafkguard$getIndex();
        int previousIndex = Math.floorMod(index.get() - 1, values.size());
        index.set(previousIndex);
        accessor.ynsafkguard$getButtonWidget()
                .setMessage((Component) accessor.ynsafkguard$getNameProvider().apply(values.get(previousIndex)));
    }
}
