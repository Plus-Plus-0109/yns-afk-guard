package com.yanostar.ynsafkguard.mixin;

import com.google.common.collect.ImmutableList;
import me.shedaniel.clothconfig2.gui.entries.SelectionListEntry;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

@Mixin(SelectionListEntry.class)
public interface SelectionListEntryAccessor<T> {
    @Accessor("index")
    AtomicInteger ynsafkguard$getIndex();

    @Accessor("values")
    ImmutableList<T> ynsafkguard$getValues();

    @Accessor("buttonWidget")
    Button ynsafkguard$getButtonWidget();

    @Accessor("nameProvider")
    Function<T, Component> ynsafkguard$getNameProvider();
}
