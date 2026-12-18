package com.darkere.crashutils;

import com.darkere.crashutils.Network.ClientNetwork;
import com.darkere.crashutils.Screens.CUScreen;
import com.darkere.crashutils.Screens.PlayerInvContainer;
import com.darkere.crashutils.Screens.PlayerInvScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;

import java.util.Map;

import static com.darkere.crashutils.Translations.text;

public class ClientEvents {

    public static KeyMapping.Category CrashUtilsCat = new KeyMapping.Category(CrashUtils.Identifier("keys"));
    public static KeyMapping OPENSCREEN;

    public static KeyMapping COPYCLASS;
    public static KeyMapping TOGGLEINDEXES;

    private static boolean renderslotnumbers;

    public static void registerKeybindings() {
        OPENSCREEN = new KeyMapping("crashutils.openscreen",
                InputConstants.Type.KEYBOARD, InputConstants.KEY_U, CrashUtilsCat);
        KeyMappingHelper.registerKeyMapping(OPENSCREEN, KeyMappingContext.IN_GAME);
        COPYCLASS =
                new KeyMapping("crashutils.copycontainer",
                        InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CrashUtilsCat);
        KeyMappingHelper.registerKeyMapping(COPYCLASS, KeyMappingContext.IN_SCREEN);
        TOGGLEINDEXES =
                new KeyMapping("crashutils.slottooltips",
                        InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CrashUtilsCat);
        KeyMappingHelper.registerKeyMapping(TOGGLEINDEXES, KeyMappingContext.IN_GAME);
    }

    /**
     * Hooked through ScreenEvents.beforeExtract(screen).
     */
    public static void drawEvent(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
        if (!renderslotnumbers) return;
        if (screen instanceof AbstractContainerScreen<?> containerScreen) {
            Slot slot = containerScreen.hoveredSlot;
            if (slot == null) return;
            graphics.setTooltipForNextFrame(Minecraft.getInstance().font, text("gui.slot_index", slot.index), mouseX, mouseY);
        }
    }

    /**
     * Hooked through ScreenKeyboardEvents.afterKeyPress(screen).
     */
    public static void guiKeyEvent(Screen screen) {
        if (Minecraft.getInstance().player == null || !(screen instanceof AbstractContainerScreen)) return;
        if (COPYCLASS.consumeClick()) {
            String toCopy = Minecraft.getInstance().player.containerMenu.getClass().getName();
            Minecraft.getInstance().keyboardHandler.setClipboard(toCopy);
        }
        if (TOGGLEINDEXES.consumeClick()) {
            renderslotnumbers = !renderslotnumbers;
        }
    }

    /**
     * Polled once per client tick, replacing NeoForge's InputEvent.Key.
     */
    public static void keyEvent() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) return;
        // Always drain the click so a press without the modifier does not fire later.
        if (!OPENSCREEN.consumeClick()) return;
        // NeoForge used KeyModifier.CONTROL, Fabric has no modifier support for key mappings.
        if (!InputConstants.isKeyDown(InputConstants.KEY_LCONTROL)
                && !InputConstants.isKeyDown(InputConstants.KEY_RCONTROL)) return;
        ResourceKey<Level> worldKey = minecraft.player.level().dimension();
        if (CrashUtils.HasCUPerms(minecraft.player)) {
            minecraft.gui.setScreen(CUScreen.openCUScreen(worldKey, minecraft.player.blockPosition()));
        } else {
            minecraft.gui.hud.setOverlayMessage(minecraft.hasSingleplayerServer()
                    ? text("gui.permission.cheats")
                    : text("gui.permission.operator"), false);
        }
    }

    public static void openContainerAndScreen(int id, String playerName, Map<String, Integer> curios) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        PlayerInvContainer c = new PlayerInvContainer(player, /*clientside null */null, id, playerName, curios, curios.values().stream().mapToInt(x -> x).sum());
        player.containerMenu = c;
        Minecraft.getInstance().gui.setScreen(new PlayerInvScreen(c, player.getInventory(), text("gui.player_inventory", playerName)));
    }

    public static void registerClientNetworking() {
        ClientNetwork.registerReceivers();
    }
}
