package com.trimascension.client;

import com.trimascension.TrimAscension;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class CooldownHudRenderer {

    // Colors
    private static final int COLOR_BAR_BG   = 0x80333333; // dark gray, semi-transparent
    private static final int COLOR_BAR_FILL = 0xFF9B59B6; // purple / amethyst
    private static final int COLOR_TEXT      = 0xFFFFFFFF; // white

    // Layout constants
    private static final int BAR_WIDTH  = 160;
    private static final int BAR_HEIGHT = 6;
    /** Pixels above the bottom of the screen for the top of the bar. */
    private static final int BOTTOM_OFFSET = 50;
    /** Gap between bar and ability name text. */
    private static final int TEXT_GAP = 4;
    /** Fade-out window in milliseconds once the cooldown reaches zero. */
    private static final long FADE_DURATION_MS = 1000L;

    public static void init() {
        HudElementRegistry.addLast(TrimAscension.id("cooldown_hud"), new HudElement() {
            @Override
            public void extractRenderState(GuiGraphicsExtractor drawContext, DeltaTracker renderTickCounter) {
                if (!CooldownHudData.isActive()) {
                    return;
                }

                Minecraft client = Minecraft.getInstance();
                if (client.player == null || client.options.hideGui) return;

                Font textRenderer = client.font;

                int screenWidth  = drawContext.guiWidth();
                int screenHeight = drawContext.guiHeight();

                // --- positions ---
                int barX    = (screenWidth - BAR_WIDTH) / 2;
                int barY    = screenHeight - BOTTOM_OFFSET;

                // --- bar background ---
                drawContext.fill(barX, barY, barX + BAR_WIDTH, barY + BAR_HEIGHT, COLOR_BAR_BG);

                // --- bar fill: shrinks left-to-right as cooldown ticks down ---
                double progress = CooldownHudData.getProgress(); // 1.0 = full, 0.0 = done
                int fillWidth = (int) Math.ceil(BAR_WIDTH * progress);
                if (fillWidth > 0) {
                    drawContext.fill(barX, barY, barX + fillWidth, barY + BAR_HEIGHT, COLOR_BAR_FILL);
                }

                // --- text: "AbilityName - 12s" ---
                long remainingMs = CooldownHudData.getRemainingMs();
                long remainingSec = (remainingMs + 999L) / 1000L; // round up
                String label = CooldownHudData.getCurrentAbilityName() + " - " + remainingSec + "s";
                Component labelText = Component.literal(label);

                int textY = barY - textRenderer.lineHeight - TEXT_GAP;
                int centerX = screenWidth / 2;

                drawContext.centeredText(textRenderer, labelText, centerX, textY, COLOR_TEXT);
            }
        });
    }
}
