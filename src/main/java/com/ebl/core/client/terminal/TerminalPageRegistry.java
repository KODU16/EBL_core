package com.ebl.core.client.terminal;

import com.ebl.core.EBLCore;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Client-side registry used by EBL modules to append terminal sidebar pages. */
public final class TerminalPageRegistry {
    private static final Map<ResourceLocation, TerminalPage> PAGES = new LinkedHashMap<>();

    static {
        // The first page reflects the server's shared Spawner progression.
        register(defaultId("world_level"), Component.translatable("terminal.ebl_core.world_level"), "W", WorldLevelPage::render);
        register(defaultId("shop"), Component.literal("舰船商店"), "$", FleetPage::market);
        register(defaultId("catalog"), Component.literal("舰装图鉴"), "I", FleetPage::guide);
        register(defaultId("relay"), Component.literal("星门任务"), "G", FleetPage::relay);
    }

    private TerminalPageRegistry() {
    }

    /** Registers a new left-side tab while preserving registration order. */
    public static synchronized TerminalPage register(ResourceLocation id, Component title, String glyph,
                                                     TerminalPageRenderer renderer) {
        if (PAGES.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate terminal page: " + id);
        }
        TerminalPage page = new TerminalPage(id, title, glyph, renderer);
        PAGES.put(id, page);
        return page;
    }

    public static synchronized List<TerminalPage> pages() {
        return List.copyOf(new ArrayList<>(PAGES.values()));
    }

    private static ResourceLocation defaultId(String path) {
        return ResourceLocation.fromNamespaceAndPath(EBLCore.MOD_ID, path);
    }
}
