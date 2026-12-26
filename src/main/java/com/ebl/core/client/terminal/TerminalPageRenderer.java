package com.ebl.core.client.terminal;

/** Draws the contents of a terminal page inside its clipped content region. */
@FunctionalInterface
public interface TerminalPageRenderer {
    void render(TerminalRenderContext context);
}
