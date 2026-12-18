package com.darkere.crashutils.Network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class Network {

    /**
     * Registers every payload type. Must run on both sides.
     */
    public static void registerPayloads() {
        // serverbound (client -> server)
        PayloadTypeRegistry.serverboundPlay().register(UpdateDataRequestMessage.TYPE, UpdateDataRequestMessage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TeleportMessage.TYPE, TeleportMessage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(PlayerInventoryRequestMessage.TYPE, PlayerInventoryRequestMessage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TeleportToPlayerMessage.TYPE, TeleportToPlayerMessage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RemoveEntitiesMessage.TYPE, RemoveEntitiesMessage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RemoveEntityMessage.TYPE, RemoveEntityMessage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenEnderChestMessage.TYPE, OpenEnderChestMessage.STREAM_CODEC);

        // clientbound (server -> client)
        PayloadTypeRegistry.clientboundPlay().register(EntityDataMessage.TYPE, EntityDataMessage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlayerDataMessage.TYPE, PlayerDataMessage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenPlayerInvMessage.TYPE, OpenPlayerInvMessage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LoadedChunkDataStateMessage.TYPE, LoadedChunkDataStateMessage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TileEntityDataMessage.TYPE, TileEntityDataMessage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LoadedChunkDataTicketsMessage.TYPE, LoadedChunkDataTicketsMessage.STREAM_CODEC);
    }

    /**
     * Registers the server side receivers. Fabric handlers already run on the server thread.
     */
    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(UpdateDataRequestMessage.TYPE,
                (payload, ctx) -> UpdateDataRequestMessage.handle(payload, new ServerPayloadContext(ctx)));
        ServerPlayNetworking.registerGlobalReceiver(TeleportMessage.TYPE,
                (payload, ctx) -> TeleportMessage.handle(payload, new ServerPayloadContext(ctx)));
        ServerPlayNetworking.registerGlobalReceiver(PlayerInventoryRequestMessage.TYPE,
                (payload, ctx) -> PlayerInventoryRequestMessage.handle(payload, new ServerPayloadContext(ctx)));
        ServerPlayNetworking.registerGlobalReceiver(TeleportToPlayerMessage.TYPE,
                (payload, ctx) -> TeleportToPlayerMessage.handle(payload, new ServerPayloadContext(ctx)));
        ServerPlayNetworking.registerGlobalReceiver(RemoveEntitiesMessage.TYPE,
                (payload, ctx) -> RemoveEntitiesMessage.handle(payload, new ServerPayloadContext(ctx)));
        ServerPlayNetworking.registerGlobalReceiver(RemoveEntityMessage.TYPE,
                (payload, ctx) -> RemoveEntityMessage.handle(payload, new ServerPayloadContext(ctx)));
        ServerPlayNetworking.registerGlobalReceiver(OpenEnderChestMessage.TYPE,
                (payload, ctx) -> OpenEnderChestMessage.handle(payload, new ServerPayloadContext(ctx)));
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload message) {
        ServerPlayNetworking.send(player, message);
    }

    /**
     * Only safe to call from a client, the actual implementation lives in {@link ClientNetwork}.
     */
    public static void sendToServer(CustomPacketPayload message) {
        ClientNetwork.sendToServer(message);
    }
}
