package com.yanostar.ynsafkguard.config;

import com.yanostar.ynsafkguard.YnsAfkGuardClient;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Optional;
import java.util.function.Consumer;

public final class GuardConfigScreen {
    private GuardConfigScreen() {
    }

    public static Screen create(Screen parent) {
        GuardConfig config = ConfigManager.get();

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("ynsafkguard.config.title"))
                .setSavingRunnable(ConfigManager::save)
                .setAfterInitConsumer(screen -> GuardConfigButtons.install(screen, parent));

        ConfigEntryBuilder entries = builder.entryBuilder();
        ConfigCategory category = builder.getOrCreateCategory(Component.translatable("ynsafkguard.config.category"));

        category.addEntry(entries.startTextDescription(Component.translatable("ynsafkguard.config.version")).build());
        category.addEntry(entries.startTextDescription(Component.translatable("ynsafkguard.config.intro")).build());
        category.addEntry(entries.startTextDescription(Component.translatable("ynsafkguard.config.mode.note")).build());

        // ---- general -----------------------------------------------------
        SubCategoryBuilder general = entries.startSubCategory(Component.translatable("ynsafkguard.config.section.general"))
                .setExpanded(true);
        general.add(entries.fillKeybindingField(Component.translatable("ynsafkguard.config.hotkey"), YnsAfkGuardClient.toggleKey)
                .setTooltip(Component.translatable("ynsafkguard.config.hotkey.tooltip"))
                .build());
        general.add(entries.startIntSlider(Component.translatable("ynsafkguard.config.fps"), config.fpsLimit, 1, 60)
                .setDefaultValue(10)
                .setTextGetter(value -> Component.translatable("ynsafkguard.config.fps.value", value))
                .setTooltip(Component.translatable("ynsafkguard.config.fps.tooltip"))
                .setSaveConsumer(value -> config.fpsLimit = value)
                .build());
        general.add(entries.startBooleanToggle(Component.translatable("ynsafkguard.config.lockKeyboard"), config.lockKeyboard)
                .setDefaultValue(true)
                .setTooltip(Component.translatable("ynsafkguard.config.lockKeyboard.tooltip"))
                .setSaveConsumer(value -> config.lockKeyboard = value)
                .build());
        general.add(entries.startBooleanToggle(Component.translatable("ynsafkguard.config.lockMouse"), config.lockMouse)
                .setDefaultValue(true)
                .setTooltip(Component.translatable("ynsafkguard.config.lockMouse.tooltip"))
                .setSaveConsumer(value -> config.lockMouse = value)
                .build());
        general.add(entries.startBooleanToggle(Component.translatable("ynsafkguard.config.hud"), config.showHud)
                .setDefaultValue(true)
                .setTooltip(Component.translatable("ynsafkguard.config.hud.tooltip"))
                .setSaveConsumer(value -> config.showHud = value)
                .build());
        general.add(entries.startEnumSelector(Component.translatable("ynsafkguard.config.hudPosition"), HudPosition.class, config.hudPosition)
                .setDefaultValue(HudPosition.CENTER_LOWER)
                .setEnumNameProvider(position -> Component.translatable("ynsafkguard.hudPosition." + ((HudPosition) position).id()))
                .setTooltip(Component.translatable("ynsafkguard.config.hudPosition.tooltip"))
                .setSaveConsumer(value -> config.hudPosition = value)
                .build());
        general.add(entries.startTextDescription(Component.translatable("ynsafkguard.config.note")).build());
        category.addEntry(general.build());

        // ---- status checks ----------------------------------------------
        SubCategoryBuilder status = entries.startSubCategory(Component.translatable("ynsafkguard.config.section.status"))
                .setExpanded(true);
        status.add(mode(entries, "ynsafkguard.config.damage", config.damageProtection,
                value -> config.damageProtection = value,
                Component.translatable("ynsafkguard.config.damage.tooltip")));
        status.add(mode(entries, "ynsafkguard.config.health", config.lowHealthProtection,
                value -> config.lowHealthProtection = value,
                Component.translatable("ynsafkguard.config.health.tooltip")));
        status.add(entries.startIntSlider(Component.translatable("ynsafkguard.config.health.threshold"), config.lowHealthThreshold, 1, 20)
                .setDefaultValue(6)
                .setTextGetter(value -> Component.translatable("ynsafkguard.config.health.value", value))
                .setTooltip(Component.translatable("ynsafkguard.config.health.threshold.tooltip"))
                .setSaveConsumer(value -> config.lowHealthThreshold = value)
                .build());
        status.add(mode(entries, "ynsafkguard.config.hunger", config.lowHungerProtection,
                value -> config.lowHungerProtection = value,
                Component.translatable("ynsafkguard.config.hunger.tooltip")));
        status.add(entries.startIntSlider(Component.translatable("ynsafkguard.config.hunger.threshold"), config.lowHungerThreshold, 0, 20)
                .setDefaultValue(6)
                .setTextGetter(value -> Component.translatable("ynsafkguard.config.hunger.value", value))
                .setTooltip(Component.translatable("ynsafkguard.config.hunger.threshold.tooltip"))
                .setSaveConsumer(value -> config.lowHungerThreshold = value)
                .build());
        status.add(mode(entries, "ynsafkguard.config.totem", config.lowTotemProtection,
                value -> config.lowTotemProtection = value,
                Component.translatable("ynsafkguard.config.totem.tooltip")));
        status.add(entries.startIntSlider(Component.translatable("ynsafkguard.config.totem.threshold"), config.lowTotemThreshold, 0, 64)
                .setDefaultValue(1)
                .setTextGetter(value -> Component.translatable("ynsafkguard.config.totem.value", value))
                .setTooltip(Component.translatable("ynsafkguard.config.totem.threshold.tooltip"))
                .setSaveConsumer(value -> config.lowTotemThreshold = value)
                .build());
        category.addEntry(status.build());

        // ---- entity threats ---------------------------------------------
        SubCategoryBuilder entity = entries.startSubCategory(Component.translatable("ynsafkguard.config.section.entity"))
                .setExpanded(true);
        entity.add(mode(entries, "ynsafkguard.config.creeper", config.creeperProtection,
                value -> config.creeperProtection = value,
                Component.translatable("ynsafkguard.config.creeper.tooltip")));
        entity.add(entries.startIntSlider(Component.translatable("ynsafkguard.config.creeper.distance"), config.creeperDistance, 1, 32)
                .setDefaultValue(8)
                .setTextGetter(value -> Component.translatable("ynsafkguard.config.creeper.value", value))
                .setTooltip(Component.translatable("ynsafkguard.config.creeper.distance.tooltip"))
                .setSaveConsumer(value -> config.creeperDistance = value)
                .build());
        entity.add(mode(entries, "ynsafkguard.config.fireball", config.fireballProtection,
                value -> config.fireballProtection = value,
                Component.translatable("ynsafkguard.config.fireball.tooltip")));
        entity.add(entries.startIntSlider(Component.translatable("ynsafkguard.config.fireball.distance"), config.fireballDistance, 1, 48)
                .setDefaultValue(16)
                .setTextGetter(value -> Component.translatable("ynsafkguard.config.fireball.value", value))
                .setTooltip(Component.translatable("ynsafkguard.config.fireball.distance.tooltip"))
                .setSaveConsumer(value -> config.fireballDistance = value)
                .build());
        category.addEntry(entity.build());

        // ---- fall --------------------------------------------------------
        SubCategoryBuilder fall = entries.startSubCategory(Component.translatable("ynsafkguard.config.section.fall"))
                .setExpanded(true);
        fall.add(mode(entries, "ynsafkguard.config.fall", config.fallProtection,
                value -> config.fallProtection = value,
                Component.translatable("ynsafkguard.config.fall.tooltip")));
        fall.add(entries.startBooleanToggle(Component.translatable("ynsafkguard.config.fall.auto"), config.fallHeightAuto)
                .setDefaultValue(true)
                .setTooltip(Component.translatable("ynsafkguard.config.fall.auto.tooltip"))
                .setSaveConsumer(value -> config.fallHeightAuto = value)
                .build());
        fall.add(entries.startIntSlider(Component.translatable("ynsafkguard.config.fall.percent"), config.fallTriggerPercent, 1, 100)
                .setDefaultValue(80)
                .setTextGetter(value -> Component.translatable("ynsafkguard.config.fall.percent.value", value))
                .setTooltip(Component.translatable("ynsafkguard.config.fall.percent.tooltip"))
                .setSaveConsumer(value -> config.fallTriggerPercent = value)
                .build());
        fall.add(entries.startIntSlider(Component.translatable("ynsafkguard.config.fall.height"), config.fallHeight, 4, 128)
                .setDefaultValue(24)
                .setTextGetter(value -> Component.translatable("ynsafkguard.config.fall.value", value))
                .setTooltipSupplier(value -> Optional.of(new Component[]{
                        Component.translatable(config.fallHeightAuto
                                ? "ynsafkguard.config.fall.height.tooltip.inactive"
                                : "ynsafkguard.config.fall.height.tooltip")
                }))
                .setSaveConsumer(value -> config.fallHeight = value)
                .build());
        fall.add(entries.startTextDescription(Component.translatable("ynsafkguard.config.fall.note")).build());
        category.addEntry(fall.build());

        return builder.build();
    }

    @SuppressWarnings("rawtypes")
    private static AbstractConfigListEntry mode(ConfigEntryBuilder entries, String labelKey, ActivationMode value,
                                                Consumer<ActivationMode> save, Component... tooltip) {
        return entries.startEnumSelector(Component.translatable(labelKey), ActivationMode.class, value)
                .setDefaultValue(ActivationMode.OFF)
                .setEnumNameProvider(mode -> Component.translatable("ynsafkguard.mode." + ((ActivationMode) mode).id()))
                .setTooltip(tooltip)
                .setSaveConsumer(save)
                .build();
    }
}
