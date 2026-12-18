package com.darkere.crashutils.Network;

import com.darkere.crashutils.CrashUtils;
import com.darkere.crashutils.Screens.PlayerInvContainer;
import com.darkere.crashutils.WorldUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.LinkedHashMap;
import java.util.Map;

public record PlayerInventoryRequestMessage(String playerName) implements CustomPacketPayload {
    public static final Type<PlayerInventoryRequestMessage> TYPE = new Type<>(CrashUtils.Identifier("playerinventoryrequestmessage"));
    public static final StreamCodec<? super RegistryFriendlyByteBuf, PlayerInventoryRequestMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, PlayerInventoryRequestMessage::playerName,
            PlayerInventoryRequestMessage::new
    );

    public static boolean handle(PlayerInventoryRequestMessage data, IPayloadContext ctx) {
        ServerPlayer player = (ServerPlayer) ctx.player();
        MinecraftServer server = player.level().getServer();
        if (!CrashUtils.HasCUPerms(player))
            return true;
        Player otherPlayer = player.level().getServer().getPlayerList().getPlayerByName(data.playerName);
        if (otherPlayer == null)
            otherPlayer = WorldUtils.loadFakePlayer(data.playerName, player.level().getServer(), player);
        if (otherPlayer == null)
            return true;

        // Curios is not available on Fabric, the slot amounts stay empty.
        Map<String, Integer> curios = new LinkedHashMap<>();

        player.doCloseContainer();
        player.nextContainerCounter();
        int id = player.containerCounter;

        Network.sendToPlayer(player, new OpenPlayerInvMessage(curios, data.playerName, id));
        player.containerMenu = new PlayerInvContainer(player, otherPlayer, id, null, null, 0);
        player.initMenu(player.containerMenu);

        return true;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
