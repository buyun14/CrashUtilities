package com.darkere.crashutils;

import com.darkere.crashutils.CrashUtilCommands.EntityCommands.EntitiesCommands;
import com.darkere.crashutils.CrashUtilCommands.HelpCommand;
import com.darkere.crashutils.CrashUtilCommands.InventoryCommands.InventoryCommands;
import com.darkere.crashutils.CrashUtilCommands.ItemClearCommand;
import com.darkere.crashutils.CrashUtilCommands.LoadedChunksCommand;
import com.darkere.crashutils.CrashUtilCommands.MemoryCommand;
import com.darkere.crashutils.CrashUtilCommands.PlayerCommands.ActivityCommand;
import com.darkere.crashutils.CrashUtilCommands.PlayerCommands.TeleportCommand;
import com.darkere.crashutils.CrashUtilCommands.PlayerCommands.UnstuckCommand;
import com.darkere.crashutils.CrashUtilCommands.TileEntityCommands.TileEntitiesCommands;
import com.darkere.crashutils.DataStructures.PlayerActivityHistory;
import com.darkere.crashutils.Network.Network;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

// The mod id here must match the entry in fabric.mod.json
public class CrashUtils implements ModInitializer {
    // Directly reference a log4j logger.
    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MODID = "crashutilities";
    public static final ServerConfig SERVER_CONFIG = new ServerConfig();
    public static boolean curiosLoaded = false;
    Timer chunkcleaner;
    public static boolean sparkLoaded = false;
    public static List<Consumer<ServerLevel>> runnables = new CopyOnWriteArrayList<>();
    public static List<Runnable> runnablesClient = new CopyOnWriteArrayList<>();
    public static boolean skipNext = false;
    public static boolean skipNextClient = false;
    public static boolean isServer = false;
    public static ProblemReporter.Collector PROBLEM_COLLECTOR = new ProblemReporter.Collector();
    public static Permission.HasCommandLevel GAMEMASTER_PERMISSIONS = new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS);

    private static MinecraftServer currentServer = null;

    public static boolean HasCUPerms(Player player) {
        return player.permissions().hasPermission(GAMEMASTER_PERMISSIONS);
    }

    public static boolean HasCUPerms(CommandSourceStack Stack) {
        return !Stack.isPlayer() || CrashUtils.HasCUPerms(Stack.getPlayer());
    }

    public static Identifier Identifier(String Path) {
        return Identifier.fromNamespaceAndPath(MODID, Path);
    }

    /**
     * Replacement for NeoForge's ServerLifecycleHooks.getCurrentServer().
     */
    public static MinecraftServer getCurrentServer() {
        return currentServer;
    }

    @Override
    public void onInitialize() {
        SERVER_CONFIG.load();
        curiosLoaded = FabricLoader.getInstance().isModLoaded("curios");
        sparkLoaded = FabricLoader.getInstance().isModLoaded("spark");

        Network.registerPayloads();
        Network.registerServerReceivers();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> registerCommands(dispatcher));

        ServerLifecycleEvents.SERVER_STARTING.register(server -> currentServer = server);
        ServerLifecycleEvents.SERVER_STARTED.register(this::serverStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            isServer = false;
            currentServer = null;
            if (chunkcleaner != null) {
                chunkcleaner.cancel();
                chunkcleaner = null;
            }
        });
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> configReload());

        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
        ServerChunkEvents.CHUNK_LOAD.register((world, chunk, newChunk) -> DeleteBlocks.onChunkLoad(world, chunk));
    }

    public void configReload() {
        SERVER_CONFIG.load();
        if (isServer) {
            ClearItemTask.restart();
            MemoryChecker.restart();
        }

        MinecraftServer server = getCurrentServer();
        if (server != null) {
            ServerLevel world = server.getLevel(Level.OVERWORLD);
            if (world != null) {
                setupFtbChunksUnloading(world);
            }
        }
    }

    public void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        CommandNode<CommandSourceStack> entitiesCommands = EntitiesCommands.register();
        CommandNode<CommandSourceStack> tileEntitiesCommands = TileEntitiesCommands.register();
        CommandNode<CommandSourceStack> inventoryCommands = InventoryCommands.register();

        LiteralCommandNode<CommandSourceStack> cmd = dispatcher.register(LiteralArgumentBuilder.<CommandSourceStack>literal(MODID)
                .requires(CrashUtils::HasCUPerms)
                .then(TeleportCommand.register())
                .then(UnstuckCommand.register())
                .then(MemoryCommand.register())
                .then(ItemClearCommand.register())
                //.then(GetLogCommand.register())
                .then(HelpCommand.register())
                //.then(ProfilingCommands.register())
                .then(LoadedChunksCommand.register())
                .then(ActivityCommand.register())
                .then(entitiesCommands)
                .then(Commands.literal("entities")
                        .redirect(entitiesCommands))
                .then(Commands.literal("entity")
                        .redirect(entitiesCommands))
                .then(tileEntitiesCommands)
                .then(Commands.literal("te")
                        .redirect(tileEntitiesCommands))
                .then(Commands.literal("tileentities")
                        .redirect(tileEntitiesCommands))
                .then(Commands.literal("tileentity")
                        .redirect(tileEntitiesCommands))
                .then(Commands.literal("be")
                        .redirect(tileEntitiesCommands))
                .then(Commands.literal("blockentities")
                        .redirect(tileEntitiesCommands))
                .then(inventoryCommands)
                .then(Commands.literal("inventory")
                        .redirect(inventoryCommands))

        );
        dispatcher.register(Commands.literal("cu")
                .requires(CrashUtils::HasCUPerms)
                .redirect(cmd)
        );
    }

    public void serverStarted(MinecraftServer server) {
        currentServer = server;
        isServer = true;
        ClearItemTask.start();
        MemoryChecker.start();
        setupFtbChunksUnloading(server.getLevel(Level.OVERWORLD));
    }

    private void setupFtbChunksUnloading(ServerLevel world) {
        if (chunkcleaner != null) {
            chunkcleaner.cancel();
            chunkcleaner = null;
        }
        if (SERVER_CONFIG.shouldChunksExpire()) {
            chunkcleaner = new Timer(true);
            chunkcleaner.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    PlayerActivityHistory history = new PlayerActivityHistory(world);
                    LOGGER.info("Unloading chunks for players that have not been online in: " + SERVER_CONFIG.getExpireTimeInDays() + " Days");
                    LOGGER.info(history.getPlayersInChunkClearTime().size() + " Player(s) affected ");
                    for (String player : history.getPlayersInChunkClearTime()) {
                        LOGGER.info("Unloading " + player + "'s Chunks");
                        world.getServer().getCommands().performPrefixedCommand(world.getServer().createCommandSourceStack(),
                                "ftbchunks unload_all " + player);
                    }
                }
            }, 5, 60 * 60 * 1000);
        }
    }

    public static void runNextTick(Consumer<ServerLevel> run) {
        runnables.add(run);
    }

    public static void runInTwoTicks(Consumer<ServerLevel> run) {
        runnables.add(run);
        skipNext = true;
    }

    public static void runNextTickClient(Runnable run) {
        runnablesClient.add(run);
    }

    public static void runInTwoTicksClient(Runnable run) {
        runnablesClient.add(run);
        skipNextClient = true;
    }

    public void onServerTick(MinecraftServer server) {
        if (!runnables.isEmpty()) {
            if (skipNext) {
                skipNext = false;
                return;
            }
            var level = server.getLevel(Level.OVERWORLD);
            runnables.forEach(c -> c.accept(level));
            runnables.clear();
        }
    }

    public static void onClientTick() {
        if (!runnablesClient.isEmpty()) {
            if (skipNextClient) {
                skipNextClient = false;
                return;
            }
            runnablesClient.forEach(Runnable::run);
            runnablesClient.clear();
        }
    }
}
