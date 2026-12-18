package com.darkere.crashutils.Network;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;

/**
 * Loader independent view of the networking context, so the payload classes do not have to
 * reference Fabric's client/server specific context types.
 */
public interface IPayloadContext {
    Player player();

    MinecraftServer server();
}
