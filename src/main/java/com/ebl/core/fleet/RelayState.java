package com.ebl.core.fleet;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** The relay belongs to this save, including multiplayer and server restarts. */
public final class RelayState extends SavedData {
    private boolean open;
    public static RelayState get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new Factory<>(RelayState::new,
                (tag,lookup)->{var s=new RelayState(); s.open=tag.getBoolean("Open"); return s;},null),"ebl_home_relay");
    }
    public boolean open(){return open;}
    public void activate(){open=true;setDirty();}
    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup){
        tag.putBoolean("Open",open);return tag;
    }
}
