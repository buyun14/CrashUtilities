package com.darkere.crashutils.Network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;

public class ServerPayloadContext implements IPayloadContext {
    private final ServerPlayNetworking.Context context;

    public ServerPayloadContext(ServerPlayNetworking.Context context) {
        this.context = context;
    }

    @Override
    public Player player() {
        return context.player();
    }

    @Override
    public MinecraftServer server() {
        return context.server();
    }
}
