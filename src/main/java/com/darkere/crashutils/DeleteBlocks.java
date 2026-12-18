package com.darkere.crashutils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;

import java.util.HashSet;
import java.util.Set;

public class DeleteBlocks {
    static Set<BlockPos> toDelete = new HashSet<>();

    /**
     * Called from ServerChunkEvents.CHUNK_LOAD.
     */
    public static void onChunkLoad(net.minecraft.server.level.ServerLevel world, ChunkAccess chunk) {
        if (toDelete.isEmpty()) return;
        toDelete.forEach(x -> {
            if (isInChunk(x, chunk)) {
                deleteBlock(x, world, chunk);
            }
        });
    }

    public static void addBlockToRemove(BlockPos pos) {
        toDelete.add(pos);
    }

    private static boolean isInChunk(BlockPos pos, ChunkAccess chunk) {
        return pos.getX() > chunk.getPos().getMinBlockX() &&
            pos.getX() < chunk.getPos().getMaxBlockX() &&
            pos.getZ() > chunk.getPos().getMinBlockZ() &&
            pos.getZ() < chunk.getPos().getMaxBlockZ();
    }

    private static void deleteBlock(BlockPos pos, net.minecraft.world.level.LevelAccessor world, ChunkAccess chunk) {
        world.setBlock(pos, Blocks.AIR.defaultBlockState(), 01);
        chunk.removeBlockEntity(pos);
    }
}
