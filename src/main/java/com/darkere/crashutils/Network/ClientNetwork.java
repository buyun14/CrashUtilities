package com.darkere.crashutils.Network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client side half of the networking layer. Only ever loaded on a client.
 */
public class ClientNetwork {

    public static void registerReceivers() {
        register(EntityDataMessage.TYPE, EntityDataMessage::handle);
        register(PlayerDataMessage.TYPE, PlayerDataMessage::handle);
        register(OpenPlayerInvMessage.TYPE, OpenPlayerInvMessage::handle);
        register(LoadedChunkDataStateMessage.TYPE, LoadedChunkDataStateMessage::handle);
        register(TileEntityDataMessage.TYPE, TileEntityDataMessage::handle);
        register(LoadedChunkDataTicketsMessage.TYPE, LoadedChunkDataTicketsMessage::handle);
    }

    private static <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, Handler<T> handler) {
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, ctx) ->
                // Hop onto the client thread so screens / containers can be touched safely.
                ctx.client().execute(() -> handler.handle(payload, new ClientPayloadContext(ctx))));
    }

    @FunctionalInterface
    private interface Handler<T extends CustomPacketPayload> {
        void handle(T payload, IPayloadContext ctx);
    }

    public static void sendToServer(CustomPacketPayload message) {
        ClientPlayNetworking.send(message);
    }
}
