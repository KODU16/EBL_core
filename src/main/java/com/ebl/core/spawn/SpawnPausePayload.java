package com.ebl.core.spawn;

import com.ebl.core.EBLCore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Synchronizes world state, rather than storing an independent toggle on each item stack. */
public record SpawnPausePayload(boolean paused) implements CustomPacketPayload {
    public static final Type<SpawnPausePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(EBLCore.MOD_ID, "spawn_pause"));
    public static final StreamCodec<FriendlyByteBuf, SpawnPausePayload> CODEC =
            CustomPacketPayload.codec(SpawnPausePayload::write, SpawnPausePayload::read);

    private void write(FriendlyByteBuf buffer) { buffer.writeBoolean(paused); }
    private static SpawnPausePayload read(FriendlyByteBuf buffer) { return new SpawnPausePayload(buffer.readBoolean()); }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC,
                (payload, context) -> context.enqueueWork(() -> SpawnPauseClientState.setPaused(payload.paused())));
    }

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
