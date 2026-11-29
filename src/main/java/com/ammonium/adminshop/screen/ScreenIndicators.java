package com.ammonium.adminshop.screen;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Status labels shared by the creative shop machine screens. Coordinates are relative
 * to the container's top-left corner, as in {@code renderLabels}.
 */
final class ScreenIndicators {
    private static final int CONFIGURE_MODE_COLOR = 0xFFFFFF55;
    private static final int LOCKED_COLOR = 0xFFAA0000;
    private static final String ELLIPSIS = "...";

    private ScreenIndicators() {}

    /** Draws the "Configure Mode Active" banner centered just above the container. */
    static void drawConfigureMode(GuiGraphics guiGraphics, Font font, int imageWidth) {
        guiGraphics.drawCenteredString(font, Component.translatable("gui.adminshop.configure_mode"),
                imageWidth / 2, -font.lineHeight - 2, CONFIGURE_MODE_COLOR);
    }

    /** Draws a "Locked" label, truncated with an ellipsis so it never exceeds {@code maxWidth}. */
    static void drawLocked(GuiGraphics guiGraphics, Font font, int x, int y, int maxWidth) {
        String text = Component.translatable("gui.adminshop.locked").getString();
        if (font.width(text) > maxWidth) {
            text = font.plainSubstrByWidth(text, maxWidth - font.width(ELLIPSIS)) + ELLIPSIS;
        }
        guiGraphics.drawString(font, text, x, y, LOCKED_COLOR, false);
    }
}
