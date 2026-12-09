package com.darkere.crashutils;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;

import java.util.*;

import static com.darkere.crashutils.Translations.text;

public class ClearItemTask extends TimerTask {

    public static ClearItemTask INSTANCE;
    int maxItems;
    List<Integer> list = new ArrayList<>();
    Timer timer;
    public int lastCount;
    public static void start(){
        if(CrashUtils.SERVER_CONFIG.getEnabled()){
            INSTANCE = new ClearItemTask();
            INSTANCE.loadConfigsAndStart();
        }
    }
    public static void restart() {
        if(INSTANCE != null){
            INSTANCE.shutdown();
        }
        if(CrashUtils.SERVER_CONFIG.getEnabled()){
            INSTANCE = new ClearItemTask();
            INSTANCE.loadConfigsAndStart();
        }
    }

    private void shutdown() {
        if(timer != null){
            timer.cancel();
        }
        list.clear();
        maxItems = 5000;
    }

    public void loadConfigsAndStart() {
        if(INSTANCE.timer != null){
            INSTANCE.timer.cancel();
        }
        INSTANCE.timer = new Timer("CU Clear Item Task",true);
        maxItems = CrashUtils.SERVER_CONFIG.getMaximum();
        list = CrashUtils.SERVER_CONFIG.getWarnings();
        list.sort(Comparator.comparing(Integer::intValue));
        int time = CrashUtils.SERVER_CONFIG.getTimer() * 60 * 1000;
        if(time == 0) time = 10000;
        if (CrashUtils.SERVER_CONFIG.getEnabled())
            timer.scheduleAtFixedRate(this, time, time);
    }

    @Override
    public void run() {
        CrashUtils.runNextTick(this::runClear);
    }

    private void runClear(ServerLevel world) {
        List<Entity> entityList = new ArrayList<>();
        world.getEntities().getAll().forEach(x->{
            if(x.is(EntityTypes.ITEM))
                entityList.add(x);

        });
        lastCount = entityList.size();
        if (lastCount < maxItems) return;
        String warningTemplate = CrashUtils.SERVER_CONFIG.getWarningText();
        int last = list.get(list.size() - 1);
        for (Integer integer : list) {
            if (integer.equals(last)) {
                new java.util.Timer().schedule(new TimerTask() {
                    @Override
                    public void run() {
                        CrashUtils.runNextTick((world)->{
                            List<Entity> entityList = new ArrayList<>();
                            world.getEntities().getAll().forEach(x->{
                                if(x.is(EntityTypes.ITEM))
                                    entityList.add(x);

                            });
                            int size = entityList.size();
                            if (size > maxItems) {
                                entityList.forEach(entity -> entity.remove(Entity.RemovalReason.DISCARDED));
                                world.getServer().getPlayerList().broadcastSystemMessage(text("message.item_clear.completed", size),false);
                            } else {
                                world.getServer().getPlayerList().broadcastSystemMessage(text("message.item_clear.cancelled", size),false);
                            }
                        });
                    }
                }, integer * 1000L);

            }
            var warning = ServerConfig.DEFAULT_CLEAR_WARNING.equals(warningTemplate)
                    ? text("message.item_clear.warning", integer)
                    : Component.literal(warningTemplate.replaceFirst("%", integer.toString()));
            Component message = Component.literal("[=== ").append(warning.withStyle(ChatFormatting.RED)).append(" ===]");
            new java.util.Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    world.getServer().getPlayerList().broadcastSystemMessage(message, false);
                }
            }, (last - integer) * 1000L);

        }


        if (!CrashUtils.SERVER_CONFIG.getTitle()) return;
        String title = CrashUtils.SERVER_CONFIG.getTitleText();
        var titleText = ServerConfig.DEFAULT_CLEAR_TITLE.equals(title) ? text("message.item_clear.title") : Component.literal(title);
        world.getServer().getPlayerList().broadcastAll(new ClientboundSetTitleTextPacket(titleText.withStyle(ChatFormatting.DARK_RED)));
    }

}
