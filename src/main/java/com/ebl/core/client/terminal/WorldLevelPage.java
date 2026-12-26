package com.ebl.core.client.terminal;

import com.ebl.core.spawn.SpawnerProgressClientState;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Displays the shared world balance and progress within the current level interval. */
public final class WorldLevelPage {
    private static int scrollOffset;
    private static int maxScroll;
    private WorldLevelPage() {}

    public static void resetScroll() { scrollOffset = maxScroll = 0; }

    /** Scroll only this page; the sidebar keeps its existing independent scrolling. */
    public static boolean scroll(double amount) {
        if (maxScroll == 0) return false;
        scrollOffset = Math.clamp(scrollOffset - (int) Math.round(amount * 24), 0, maxScroll);
        return true;
    }

    public static void render(TerminalRenderContext context) {
        var data = SpawnerProgressClientState.current();
        var world = Minecraft.getInstance().level;
        int y = context.top();
        if (data == null || world == null
                || !data.dimension().equals(world.dimension().location().toString())) {
            text(context, Component.translatable("terminal.ebl_core.progress.loading"), y, 0xFFAAC3C1);
            return;
        }
        if (!data.available()) {
            text(context, Component.translatable("terminal.ebl_core.progress.unavailable"), y, 0xFFFFB080);
            return;
        }

        y -= scrollOffset;
        y = text(context, Component.translatable("terminal.ebl_core.progress.level",
                data.level(), data.maxLevel()), y, 0xFF87CEFA) + 8;
        y = text(context, Component.translatable("terminal.ebl_core.progress.score", data.score()), y, 0xFFE4FAF7) + 6;
        boolean maxed = data.level() >= data.maxLevel();
        if (maxed) {
            y = text(context, Component.translatable("terminal.ebl_core.progress.max"), y, 0xFF8BE0AD) + 8;
        } else {
            y = text(context, Component.translatable("terminal.ebl_core.progress.next",
                    data.level() + 1, data.next()), y, 0xFFE4FAF7) + 4;
            y = text(context, Component.translatable("terminal.ebl_core.progress.remaining",
                    Math.max(0L, data.next() - data.score())), y, 0xFFAAC3C1) + 8;
        }

        // Fill relative to this level's starting threshold, rather than all-time score.
        double progress = maxed ? 1.0 : Math.clamp(
                (double) (data.score() - data.floor()) / Math.max(1L, data.next() - data.floor()), 0.0, 1.0);
        int barWidth = Math.max(1, context.width());
        context.graphics().fill(context.left(), y, context.left() + barWidth, y + 12, 0xFF24282D);
        int fill = (int) Math.round((barWidth - 2) * progress);
        if (fill > 0) context.graphics().fill(context.left() + 1, y + 1,
                context.left() + 1 + fill, y + 11, maxed ? 0xFF8BE0AD : 0xFF87CEFA);
        y = text(context, Component.literal(String.format(Locale.ROOT, "%.1f%%", progress * 100)),
                y + 18, 0xFF87CEFA) + 10;
        int bottom = text(context, Component.translatable("terminal.ebl_core.progress.shared"), y, 0xFFAAC3C1);
        maxScroll = Math.max(0, bottom + scrollOffset - context.top() - context.height());
        scrollOffset = Math.min(scrollOffset, maxScroll);
        if (maxScroll > 0) {
            int trackLeft = context.left() + context.width() - 2;
            int thumbHeight = Math.max(8, context.height() * context.height() / (context.height() + maxScroll));
            int thumbTop = context.top() + (context.height() - thumbHeight) * scrollOffset / maxScroll;
            context.graphics().fill(trackLeft, thumbTop, trackLeft + 2, thumbTop + thumbHeight, 0xFF87CEFA);
        }
    }

    /** Wrap labels at the terminal content edge so narrow GUI scales remain readable. */
    private static int text(TerminalRenderContext context, Component text, int y, int color) {
        for (var line : context.font().split(text, Math.max(1, context.width()))) {
            context.graphics().drawString(context.font(), line, context.left(), y, color, false);
            y += context.font().lineHeight + 2;
        }
        return y;
    }
}
