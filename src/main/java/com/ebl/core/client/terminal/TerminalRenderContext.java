package com.ebl.core.client.terminal;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Supplies a page renderer with terminal-relative drawing bounds and input state. */
public record TerminalRenderContext(
        GuiGraphics graphics,
        Font font,
        int left,
        int top,
        int width,
        int height,
        int mouseX,
        int mouseY,
        float partialTick
) {
}
