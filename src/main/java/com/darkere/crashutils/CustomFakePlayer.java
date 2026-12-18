package com.darkere.crashutils;

import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.server.level.ServerLevel;

public class CustomFakePlayer extends FakePlayer {

    public CustomFakePlayer(ServerLevel world, GameProfile name) {
        super(world, name);
    }

}
