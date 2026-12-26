package com.ebl.core.client.terminal;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Describes one independently rendered page in the terminal sidebar. */
public record TerminalPage(
        ResourceLocation id,
        Component title,
        String glyph,
        TerminalPageRenderer renderer
) {
    public TerminalPage {
        if (glyph == null || glyph.isBlank()) {
            glyph = "·";
        }
    }
}
