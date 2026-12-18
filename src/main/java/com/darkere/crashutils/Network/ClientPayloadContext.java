package com.darkere.crashutils.Network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;

public class ClientPayloadContext implements IPayloadContext {
    private final ClientPlayNetworking.Context context;

    public ClientPayloadContext(ClientPlayNetworking.Context context) {
        this.context = context;
    }

    @Override
    public Player player() {
        return context.player();
    }

    @Override
    public MinecraftServer server() {
        return null;
    }
}
