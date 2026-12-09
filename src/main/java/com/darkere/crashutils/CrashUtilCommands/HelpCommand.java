package com.darkere.crashutils.CrashUtilCommands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.util.List;

import static com.darkere.crashutils.Translations.text;

public class HelpCommand {

    public static ArgumentBuilder<CommandSourceStack, ?> register() {
        return Commands.literal("help")
            .executes(HelpCommand::run);


    }

    private static int run(CommandContext<CommandSourceStack> context) {
        List<Component> lines = List.of(
                text("command.help.entities"),
                text("command.help.entities_list"),
                text("command.help.entities_find"),
                text("command.help.entities_remove"),
                text("command.help.entities_by_type"),
                text("command.help.entities_hostile"),
                text("command.help.entities_regex"),
                text("command.help.block_entities"),
                text("command.help.block_entities_list"),
                text("command.help.block_entities_find"),
                text("command.help.block_entities_delete"),
                text("command.help.inventory"),
                text("command.help.inventory_read"),
                text("command.help.inventory_remove"),
                text("command.help.inventory_open"),
                text("command.help.inventory_ender_chest"),
                text("command.help.activity"),
                text("command.help.teleport"),
                text("command.help.teleport_position"),
                text("command.help.teleport_player"),
                text("command.help.chunks")
        );

        for (Component line : lines) {
            context.getSource().sendSuccess(() -> line, true);
        }
        return 1;
    }
}
