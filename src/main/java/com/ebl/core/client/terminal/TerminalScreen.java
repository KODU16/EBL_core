package com.ebl.core.client.terminal;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Full-screen, code-rendered data terminal with a selectable left sidebar. */
public final class TerminalScreen extends Screen {
    private static final int FRAME_COLOR = 0xFF2E3238;
    private static final int PANEL_COLOR = 0xF23A3D42;
    private static final int SIDEBAR_COLOR = 0xF2494D52;
    private static final int ACCENT_COLOR = 0xFF87CEFA;
    private static final int TEXT_COLOR = 0xFFE4FAF7;
    private static final int MUTED_COLOR = 0xFF789B9D;
    private static final int HEADER_HEIGHT = 52;
    private static final int FOOTER_HEIGHT = 24;
    private static final int SIDEBAR_WIDTH = 142;
    private static final int TAB_HEIGHT = 44;

    private List<TerminalPage> pages = List.of();
    private int selectedIndex;
    private int firstVisibleTab;
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int progressSession;
    private int refreshTicks;

    public TerminalScreen() {
        super(Component.translatable("screen.ebl_core.terminal"));
    }

    @Override
    protected void init() {
        pages = TerminalPageRegistry.pages();
        selectedIndex = Math.min(selectedIndex, Math.max(0, pages.size() - 1));
        panelWidth = Math.min(920, Math.max(300, width - 36));
        panelHeight = Math.min(560, Math.max(220, height - 32));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;
        keepSelectionVisible();
        // Clear cached data on every new screen session, including a GUI resize.
        progressSession = com.ebl.core.spawn.SpawnerProgressClientState.beginSession();
        refreshTicks = 0;
        WorldLevelPage.resetScroll();
        FleetPage.reset();
        com.ebl.core.fleet.FleetOrder.Status.clientOpen = null;
        requestProgress();
    }

    @Override
    public void tick() {
        super.tick();
        // A small read-only packet once per second; never poll from each render frame.
        if (++refreshTicks >= 20) {
            refreshTicks = 0;
            requestProgress();
        }
    }

    private void requestProgress() {
        if (minecraft != null && minecraft.getConnection() != null) {
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                    new com.ebl.core.spawn.SpawnerProgressPayload.Request(progressSession));
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Function: render the transparent background and widgets before the crisp code-rendered terminal overlay.
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.fill(0, 0, width, height, 0xA61C1E22);
        drawTerminalFrame(graphics, mouseX, mouseY);
        drawSelectedPage(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Function: never run the world blur shader against the main target; it softened terminal text and scan lines.
        renderTransparentBackground(graphics);
    }

    private void drawTerminalFrame(GuiGraphics graphics, int mouseX, int mouseY) {
        int right = panelLeft + panelWidth;
        int bottom = panelTop + panelHeight;
        graphics.fill(panelLeft - 3, panelTop - 3, right + 3, bottom + 3, 0xAA87CEFA);
        graphics.fill(panelLeft, panelTop, right, bottom, PANEL_COLOR);
        graphics.fill(panelLeft, panelTop, right, panelTop + HEADER_HEIGHT, FRAME_COLOR);
        graphics.fill(panelLeft, panelTop + HEADER_HEIGHT, panelLeft + SIDEBAR_WIDTH, bottom - FOOTER_HEIGHT,
                SIDEBAR_COLOR);
        graphics.fill(panelLeft, bottom - FOOTER_HEIGHT, right, bottom, FRAME_COLOR);

        graphics.drawString(font, "EBL // DATA TERMINAL", panelLeft + 18, panelTop + 16, ACCENT_COLOR, false);
        graphics.drawString(font, title, right - 18 - font.width(title), panelTop + 16, MUTED_COLOR, false);
        graphics.drawString(font, "ESC  CLOSE", panelLeft + 14, bottom - 16, MUTED_COLOR, false);
        graphics.drawString(font, String.format("%02d MODULES", pages.size()),
                right - 14 - font.width(String.format("%02d MODULES", pages.size())), bottom - 16,
                MUTED_COLOR, false);

        // Fine scan lines give the panel a holographic terminal appearance without external textures.
        for (int y = panelTop + HEADER_HEIGHT; y < bottom - FOOTER_HEIGHT; y += 4) {
            graphics.fill(panelLeft + SIDEBAR_WIDTH, y, right, y + 1, 0x0887CEFA);
        }
        drawTabs(graphics, mouseX, mouseY);
    }

    private void drawTabs(GuiGraphics graphics, int mouseX, int mouseY) {
        int visibleCount = visibleTabCount();
        int tabTop = panelTop + HEADER_HEIGHT + 8;
        for (int visibleIndex = 0; visibleIndex < visibleCount; visibleIndex++) {
            int pageIndex = firstVisibleTab + visibleIndex;
            if (pageIndex >= pages.size()) {
                break;
            }
            TerminalPage page = pages.get(pageIndex);
            int y = tabTop + visibleIndex * TAB_HEIGHT;
            boolean selected = pageIndex == selectedIndex;
            boolean hovered = mouseX >= panelLeft && mouseX < panelLeft + SIDEBAR_WIDTH
                    && mouseY >= y && mouseY < y + TAB_HEIGHT - 3;
            int background = selected ? 0xCC62686E : hovered ? 0x99565B61 : 0x00494D52;
            graphics.fill(panelLeft, y, panelLeft + SIDEBAR_WIDTH, y + TAB_HEIGHT - 3, background);
            if (selected) {
                graphics.fill(panelLeft, y, panelLeft + 4, y + TAB_HEIGHT - 3, ACCENT_COLOR);
            }
            graphics.drawCenteredString(font, page.glyph(), panelLeft + 21, y + 13,
                    selected ? ACCENT_COLOR : MUTED_COLOR);
            graphics.drawString(font, page.title(), panelLeft + 39, y + 13,
                    selected ? TEXT_COLOR : 0xFFAAC3C1, false);
        }

        if (firstVisibleTab > 0) {
            graphics.drawCenteredString(font, "▲", panelLeft + SIDEBAR_WIDTH - 12, panelTop + HEADER_HEIGHT - 1,
                    ACCENT_COLOR);
        }
        if (firstVisibleTab + visibleCount < pages.size()) {
            graphics.drawCenteredString(font, "▼", panelLeft + SIDEBAR_WIDTH - 12,
                    panelTop + panelHeight - FOOTER_HEIGHT - 10, ACCENT_COLOR);
        }
    }

    private void drawSelectedPage(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (pages.isEmpty()) {
            return;
        }
        TerminalPage page = pages.get(selectedIndex);
        int contentLeft = panelLeft + SIDEBAR_WIDTH + 22;
        int contentTop = panelTop + HEADER_HEIGHT + 18;
        int contentRight = panelLeft + panelWidth - 20;
        int contentBottom = panelTop + panelHeight - FOOTER_HEIGHT - 16;
        graphics.drawString(font, page.title(), contentLeft, contentTop, TEXT_COLOR, false);
        graphics.fill(contentLeft, contentTop + 17, contentRight, contentTop + 18, 0x6687CEFA);

        int bodyTop = contentTop + 28;
        graphics.enableScissor(contentLeft, bodyTop, contentRight, contentBottom);
        page.renderer().render(new TerminalRenderContext(
                graphics, font, contentLeft, bodyTop, contentRight - contentLeft,
                contentBottom - bodyTop, mouseX, mouseY, partialTick));
        graphics.disableScissor();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT
                && mouseX >= panelLeft && mouseX < panelLeft + SIDEBAR_WIDTH) {
            int tabTop = panelTop + HEADER_HEIGHT + 8;
            int row = (int) ((mouseY - tabTop) / TAB_HEIGHT);
            int pageIndex = firstVisibleTab + row;
            if (row >= 0 && row < visibleTabCount() && pageIndex < pages.size()) {
                FleetPage.reset();
                selectedIndex = pageIndex;
                return true;
            }
        }
        if (button == 0 && !pages.isEmpty() && FleetPage.click(pages.get(selectedIndex).id().getPath(),mouseX,mouseY)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        // Scroll order details separately from the sidebar.
        if (!pages.isEmpty() && java.util.Set.of("shop","catalog","relay").contains(pages.get(selectedIndex).id().getPath())
                && mouseX >= panelLeft + SIDEBAR_WIDTH && mouseX < panelLeft + panelWidth) return FleetPage.wheel(scrollY);
        // Keep the complete progress page reachable at small GUI resolutions.
        if (!pages.isEmpty() && pages.get(selectedIndex).id().getPath().equals("world_level")
                && mouseX >= panelLeft + SIDEBAR_WIDTH && mouseX < panelLeft + panelWidth
                && mouseY >= panelTop + HEADER_HEIGHT
                && mouseY < panelTop + panelHeight - FOOTER_HEIGHT) {
            return WorldLevelPage.scroll(scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        if (mouseX >= panelLeft && mouseX < panelLeft + SIDEBAR_WIDTH && pages.size() > visibleTabCount()) {
            int maxFirst = Math.max(0, pages.size() - visibleTabCount());
            firstVisibleTab = Math.max(0, Math.min(maxFirst, firstVisibleTab + (scrollY < 0 ? 1 : -1)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!pages.isEmpty() && (keyCode == GLFW.GLFW_KEY_UP || keyCode == GLFW.GLFW_KEY_DOWN)) {
            int direction = keyCode == GLFW.GLFW_KEY_UP ? -1 : 1;
            FleetPage.reset();
            selectedIndex = Math.floorMod(selectedIndex + direction, pages.size());
            keepSelectionVisible();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private int visibleTabCount() {
        int availableHeight = panelHeight - HEADER_HEIGHT - FOOTER_HEIGHT - 16;
        return Math.max(1, availableHeight / TAB_HEIGHT);
    }

    private void keepSelectionVisible() {
        int visibleCount = visibleTabCount();
        if (selectedIndex < firstVisibleTab) {
            firstVisibleTab = selectedIndex;
        } else if (selectedIndex >= firstVisibleTab + visibleCount) {
            firstVisibleTab = selectedIndex - visibleCount + 1;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
