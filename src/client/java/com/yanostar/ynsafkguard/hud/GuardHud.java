package com.yanostar.ynsafkguard.hud;

import com.yanostar.ynsafkguard.GuardManager;
import com.yanostar.ynsafkguard.YnsAfkGuardClient;
import com.yanostar.ynsafkguard.config.ConfigManager;
import com.yanostar.ynsafkguard.config.GuardConfig;
import com.yanostar.ynsafkguard.config.HudPosition;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

public final class GuardHud implements HudElement {
    private static final int PADDING = 5;
    private static final int BORDER_COLOR = 0x99000000;
    private static final int BACKGROUND_COLOR = 0x55000000;
    private static final int DIVIDER_COLOR = 0x55FFFFFF;
    private static final int ACTIVE_COLOR = 0xFFFFC94A;
    private static final int ALERT_COLOR = 0xFFFF6A6A;
    private static final int TEXT_COLOR = 0xFFE6E6E6;
    private static final int HINT_COLOR = 0xFFB0B0B0;
    private static final int REASON_COLOR = 0xFFFF9A9A;

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        GuardConfig config = ConfigManager.get();
        if (!config.showHud) {
            return;
        }
        if (!GuardManager.isActive() && !GuardManager.isTriggerHudVisible()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        boolean active = GuardManager.isActive();
        Font font = mc.font;
        Component title = Component.translatable(active
                        ? "ynsafkguard.hud.title"
                        : "ynsafkguard.hud.triggered_title")
                .withStyle(ChatFormatting.BOLD);
        Component stats = Component.translatable("ynsafkguard.hud.stats",
                Math.round(player.getHealth()),
                player.getFoodData().getFoodLevel(),
                GuardManager.countTotems(player),
                GuardManager.getFpsLimit());
        Component third = active
                ? Component.translatable("ynsafkguard.hud.hint", YnsAfkGuardClient.toggleKey.getTranslatedKeyMessage())
                : Component.translatable("ynsafkguard.hud.reason", Component.translatable(GuardManager.getLastTriggerKey()));

        int lineHeight = font.lineHeight;
        int contentWidth = Math.max(font.width(title), Math.max(font.width(stats), font.width(third)));
        int boxWidth = contentWidth + PADDING * 2;
        int boxHeight = PADDING * 2 + lineHeight * 3 + 4;
        int guiWidth = graphics.guiWidth();
        int guiHeight = graphics.guiHeight();

        int boxX;
        int boxY;
        switch (config.hudPosition) {
            case TOP_LEFT -> {
                boxX = 4;
                boxY = 4;
            }
            case TOP_RIGHT -> {
                boxX = Math.max(4, guiWidth - boxWidth - 4);
                boxY = 4;
            }
            case BOTTOM_LEFT -> {
                boxX = 4;
                boxY = Math.max(4, guiHeight - 26 - boxHeight);
            }
            case BOTTOM_RIGHT -> {
                boxX = Math.max(4, guiWidth - boxWidth - 4);
                boxY = Math.max(4, guiHeight - 26 - boxHeight);
            }
            case CENTER_UPPER -> {
                boxX = (guiWidth - boxWidth) / 2;
                int preferred = guiHeight / 4 - boxHeight / 2;
                int maxY = Math.max(4, guiHeight / 2 - boxHeight - 14);
                boxY = Math.max(4, Math.min(maxY, preferred));
            }
            default -> {
                boxX = (guiWidth - boxWidth) / 2;
                int minY = guiHeight / 2 + 14;
                int maxY = Math.max(minY, guiHeight - 26 - boxHeight);
                int preferred = guiHeight * 3 / 4 - boxHeight / 2;
                boxY = Math.max(minY, Math.min(maxY, preferred));
            }
        }

        graphics.fill(boxX - 1, boxY - 1, boxX + boxWidth + 1, boxY + boxHeight + 1, BORDER_COLOR);
        graphics.fill(boxX, boxY, boxX + boxWidth, boxY + boxHeight, BACKGROUND_COLOR);

        int y = boxY + PADDING;
        drawLine(graphics, font, title, boxX, boxWidth, y, active ? ACTIVE_COLOR : ALERT_COLOR);
        int dividerY = y + lineHeight + 1;
        graphics.fill(boxX + PADDING, dividerY, boxX + boxWidth - PADDING, dividerY + 1, DIVIDER_COLOR);
        y = dividerY + 3;
        drawLine(graphics, font, stats, boxX, boxWidth, y, TEXT_COLOR);
        y += lineHeight + 1;
        drawLine(graphics, font, third, boxX, boxWidth, y, active ? HINT_COLOR : REASON_COLOR);
    }

    private static void drawLine(GuiGraphicsExtractor graphics, Font font, Component text,
                                 int boxX, int boxWidth, int y, int color) {
        int x = boxX + (boxWidth - font.width(text)) / 2;
        graphics.text(font, text, x, y, color);
    }
}
