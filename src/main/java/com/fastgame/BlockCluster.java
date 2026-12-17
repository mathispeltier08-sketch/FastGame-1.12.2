package com.fastgame;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class BlockCluster {
    static final int MAX_BLOCKS = 256;

    enum Type {
        TREE,
        ORE
    }

    private BlockCluster() {
    }

    static Type getType(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof BlockLog) {
            return Type.TREE;
        }
        return isOre(state) ? Type.ORE : null;
    }

    static List<BlockPos> find(World world, BlockPos origin, Type type, boolean naturalOnly) {
        IBlockState originState = world.getBlockState(origin);
        Block originBlock = originState.getBlock();
        int originMeta = getMatchingMeta(originBlock, originState, type);
        Set<BlockPos> visited = new HashSet<BlockPos>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        List<BlockPos> found = new ArrayList<BlockPos>();
        queue.add(origin);
        visited.add(origin);

        while (!queue.isEmpty() && found.size() < MAX_BLOCKS) {
            BlockPos current = queue.removeFirst();
            if (naturalOnly && PlacedBlockData.isPlayerPlaced(world, current)) {
                continue;
            }
            IBlockState state = world.getBlockState(current);
            if (!matches(state, originBlock, originMeta, type)) {
                continue;
            }

            found.add(current);
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && y == 0 && z == 0) {
                            continue;
                        }
                        BlockPos neighbor = current.add(x, y, z);
                        if (visited.add(neighbor)) {
                            queue.addLast(neighbor);
                        }
                    }
                }
            }
        }
        return found;
    }

    private static boolean matches(IBlockState state, Block originBlock, int originMeta, Type type) {
        Block block = state.getBlock();
        if (block != originBlock || getMatchingMeta(block, state, type) != originMeta) {
            return false;
        }
        return type == Type.TREE ? block instanceof BlockLog : isOre(state);
    }

    private static int getMatchingMeta(Block block, IBlockState state, Type type) {
        int metadata = block.getMetaFromState(state);
        return type == Type.TREE ? metadata & 3 : metadata;
    }

    private static boolean isOre(IBlockState state) {
        Block block = state.getBlock();
        if (state.getMaterial() != net.minecraft.block.material.Material.ROCK) {
            return false;
        }

        if (isOreName(block)) {
            return true;
        }

        ItemStack stack = new ItemStack(block, 1, block.getMetaFromState(state));
        if (stack.isEmpty()) {
            return false;
        }
        for (int oreId : OreDictionary.getOreIDs(stack)) {
            if (OreDictionary.getOreName(oreId).startsWith("ore")) {
                return true;
            }
        }
        return false;
    }

    private static boolean isOreName(Block block) {
        if (block.getRegistryName() == null) {
            return false;
        }
        String path = block.getRegistryName().getPath().toLowerCase();
        return path.startsWith("ore") || path.endsWith("_ore");
    }
}
