package com.darkere.crashutils.CrashUtilCommands.InventoryCommands;

import com.darkere.crashutils.CommandUtils;
import com.darkere.crashutils.WorldUtils;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static com.darkere.crashutils.Translations.text;

public class RemoveFromInventorySlotCommand {
    private static final List<String> invTypes = new ArrayList<>(Arrays.asList("inventory", "equipment"));
    private static SuggestionProvider<CommandSourceStack> invtype;

    public static ArgumentBuilder<CommandSourceStack, ?> register() {

        invtype = (ctx, builder) -> SharedSuggestionProvider.suggest(invTypes.stream(), builder);

        return Commands.literal("remove")
            .then(Commands.argument("name", StringArgumentType.string())
                .suggests(CommandUtils.PROFILEPROVIDER)
                .then(Commands.argument("slotType", StringArgumentType.string())
                    .suggests(invtype)
                    .then(Commands.argument("slot", IntegerArgumentType.integer())
                        .executes(ctx -> removeFromSlot(ctx, StringArgumentType.getString(ctx, "name"), StringArgumentType.getString(ctx, "slotType"), IntegerArgumentType.getInteger(ctx, "slot")))))
                .then(Commands.argument("slot", IntegerArgumentType.integer())
                    .executes(ctx -> removeFromSlot(ctx, StringArgumentType.getString(ctx, "name"), "inventory", IntegerArgumentType.getInteger(ctx, "slot")))));
    }

    private static int removeFromSlot(CommandContext<CommandSourceStack> context, String name, String inventoryType, int slot) {
        AtomicReference<MutableComponent> text = new AtomicReference<>(CommandUtils.CreateTextComponent(""));
        AtomicBoolean success = new AtomicBoolean(false);
        WorldUtils.applyToPlayer(name, context.getSource().getServer(), (player) -> {
            switch (inventoryType) {
                case "inventory": {
                    if (player.getInventory().getItem(slot).isEmpty()) {
                        success.set(false);
                        return;
                    }
                    text.set(player.getInventory().getItem(slot).getDisplayName().copy());
                    player.getInventory().getNonEquipmentItems().set(slot, ItemStack.EMPTY);
                    break;
                }
                case "equipment": {
                    if (player.getInventory().getItem(slot + Inventory.INVENTORY_SIZE).isEmpty()) {
                        success.set(false);
                        return;
                    }
                    text.set(player.getInventory().getItem(slot + Inventory.INVENTORY_SIZE).getDisplayName().copy());
                    player.getInventory().setItem(slot + Inventory.INVENTORY_SIZE, ItemStack.EMPTY);
                    break;
                }
                default: {
                    success.set(false);
                    return;
                }
            }
            success.set(true);
        });
        if (success.get()) {
            context.getSource().sendSuccess(() -> text("command.inventory.removed", text.get(), name), true);
        } else {
            context.getSource().sendSuccess(() -> text("command.inventory.remove_failed", slot), true);
        }

        return 1;
    }
}
