package com.ebl.core.spawn;

import com.ebl.core.EBLCore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Sends only server-owned score and configured thresholds to the terminal. */
public record SpawnerProgressPayload(int session, boolean available, String dimension, long score,
                                     int level, int maxLevel, long floor, long next) implements CustomPacketPayload {
    public static final Type<SpawnerProgressPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(EBLCore.MOD_ID, "spawner_progress"));
    public static final StreamCodec<FriendlyByteBuf, SpawnerProgressPayload> CODEC =
            CustomPacketPayload.codec(SpawnerProgressPayload::write, SpawnerProgressPayload::read);

    private void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(session);
        buffer.writeBoolean(available);
        buffer.writeUtf(dimension);
        buffer.writeVarLong(score);
        buffer.writeVarInt(level);
        buffer.writeVarInt(maxLevel);
        buffer.writeVarLong(floor);
        buffer.writeVarLong(next);
    }

    private static SpawnerProgressPayload read(FriendlyByteBuf buffer) {
        return new SpawnerProgressPayload(buffer.readVarInt(), buffer.readBoolean(), buffer.readUtf(),
                buffer.readVarLong(), buffer.readVarInt(), buffer.readVarInt(),
                buffer.readVarLong(), buffer.readVarLong());
    }

    public static SpawnerProgressPayload unavailable(int session, String dimension) {
        return new SpawnerProgressPayload(session, false, dimension, 0, 1, 1, 0, -1);
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(TYPE, CODEC, (payload, context) ->
                context.enqueueWork(() -> SpawnerProgressClientState.accept(payload)));
        registrar.playToServer(Request.TYPE, Request.CODEC, (request, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                // Resolve optional Spawner classes only when the mod is present.
                var response = ModList.get().isLoaded("sablespawner")
                        ? SpawnerProgressProvider.snapshot(player, request.session())
                        : unavailable(request.session(), player.serverLevel().dimension().location().toString());
                PacketDistributor.sendToPlayer(player, response);
                // Share relay status on the existing terminal refresh interval.
                com.ebl.core.fleet.FleetOrder.status(player);
            }
        }));
    }

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    /** Requests are read-only and never accept a score or player identity from the client. */
    public record Request(int session) implements CustomPacketPayload {
        public static final Type<Request> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(EBLCore.MOD_ID, "spawner_progress_request"));
        public static final StreamCodec<FriendlyByteBuf, Request> CODEC =
                CustomPacketPayload.codec((payload, buffer) -> buffer.writeVarInt(payload.session()),
                        buffer -> new Request(buffer.readVarInt()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}
