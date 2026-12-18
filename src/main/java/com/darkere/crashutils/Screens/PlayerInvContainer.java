package com.darkere.crashutils.Screens;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Map;

public class PlayerInvContainer extends AbstractContainerMenu {
    Container playerInventory;
    Container otherPlayerInventory;
    String otherPlayerName;
    Level level;
    Player player;
    Player otherPlayer;
    private static final EquipmentSlot[] SLOT_IDS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Map<EquipmentSlot, Identifier> TEXTURE_EMPTY_SLOTS = Map.of(
            EquipmentSlot.FEET,
            InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS,
            EquipmentSlot.LEGS,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
            EquipmentSlot.CHEST,
            InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            EquipmentSlot.HEAD,
            InventoryMenu.EMPTY_ARMOR_SLOT_HELMET
    );
    public Map<String, Integer> slotAmounts;

    public PlayerInvContainer(Player player, Player otherPlayer, int id, String otherPlayerName, Map<String, Integer> slotAmounts, int curioSlotcount) {
        super(null, id);
        this.otherPlayerName = otherPlayerName;
        this.level = player.level();
        this.player = player;
        this.slotAmounts = slotAmounts;
        // A vanilla Inventory exposes 41 container slots: 0-35 items, 36-39 armor, 40 offhand.
        this.playerInventory = player.getInventory();
        if (otherPlayer == null) {
            otherPlayerInventory = new SimpleContainer(41) {
                @Override
                public boolean canPlaceItem(int index, ItemStack stack) {
                    if (index == 36) {
                        return player.isEquippableInSlot(stack, EquipmentSlot.FEET);
                    } else if (index == 37) {
                        return player.isEquippableInSlot(stack, EquipmentSlot.LEGS);
                    } else if (index == 38) {
                        return player.isEquippableInSlot(stack, EquipmentSlot.CHEST);
                    } else if (index == 39) {
                        return player.isEquippableInSlot(stack, EquipmentSlot.HEAD);
                    }
                    return true;
                }
            };
        } else {
            this.otherPlayer = otherPlayer;
            otherPlayerInventory = otherPlayer.getInventory();
        }

        layoutPlayerInventorySlots(playerInventory, 25, 105);
        layoutPlayerInventorySlots(otherPlayerInventory, 25, -13);
        layoutArmorAndOffhandSlots(playerInventory, -10, 97);
        layoutArmorAndOffhandSlots(otherPlayerInventory, -10, -21);
    }

    private void layoutArmorAndOffhandSlots(Container inventory, int x, int y) {
        y += 18 * 3;
        for (int i = 0; i < 4; i++) {
            int finalI = 36 + i;
            addSlot(new Slot(inventory, finalI, x, y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    if (finalI == 36) {
                        return player.isEquippableInSlot(stack, EquipmentSlot.FEET);
                    } else if (finalI == 37) {
                        return player.isEquippableInSlot(stack, EquipmentSlot.LEGS);
                    } else if (finalI == 38) {
                        return player.isEquippableInSlot(stack, EquipmentSlot.CHEST);
                    } else if (finalI == 39) {
                        return player.isEquippableInSlot(stack, EquipmentSlot.HEAD);
                    }
                    return true;
                }
            });
            y -= 18;
        }
        addSlot(new Slot(inventory, 40, x, y + 18 * 5 + 4));
    }

    @Override
    public boolean stillValid(Player playerIn) {
        return true;
    }

    private int addSlotRange(Container handler, int index, int x, int y, int amount, int dx) {
        for (int i = 0; i < amount; i++) {
            addSlot(new Slot(handler, index, x, y));
            x += dx;
            index++;
        }
        return index;
    }

    private int addSlotBox(Container handler, int index, int x, int y, int horAmount, int dx, int verAmount, int dy) {
        for (int j = 0; j < verAmount; j++) {
            index = addSlotRange(handler, index, x, y, horAmount, dx);
            y += dy;
        }
        return index;
    }

    private void layoutPlayerInventorySlots(Container inventory, int leftCol, int topRow) {
        // Player inventory
        addSlotBox(inventory, 9, leftCol, topRow, 9, 18, 3, 18);

        // Hotbar
        topRow += 58;
        addSlotRange(inventory, 0, leftCol, topRow, 9, 18);
    }

    @Override
    public void removed(Player playerIn) {
        super.removed(playerIn);

        if (!level.isClientSide() && otherPlayer != null
                && !playerIn.level().getServer().getPlayerList().getPlayers().contains(otherPlayer)) {
            ((ServerLevel) level).getServer().playerDataStorage.save(otherPlayer);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player playerIn, int index) {
        return ItemStack.EMPTY;
    }
}
