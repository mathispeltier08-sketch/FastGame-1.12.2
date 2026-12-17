package com.fastgame;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber(modid = FastGame.MOD_ID, value = Side.SERVER)
public final class FastGameEvents {
    private FastGameEvents() {
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer().isSneaking()) {
            return;
        }

        World world = event.getWorld();
        BlockPos origin = event.getPos();
        if (PlacedBlockData.isPlayerPlaced(world, origin)) {
            return;
        }

        BlockCluster.Type type = BlockCluster.getType(world, origin);
        if (type == null) {
            return;
        }
        if (!world.getBlockState(origin).getBlock().canHarvestBlock(world, origin, event.getPlayer())) {
            return;
        }

        List<BlockPos> blocks = BlockCluster.find(world, origin, type, true);
        if (blocks.size() < 2) {
            return;
        }

        if (type == BlockCluster.Type.TREE) {
            Collections.sort(blocks, new Comparator<BlockPos>() {
                @Override
                public int compare(BlockPos first, BlockPos second) {
                    return Integer.compare(second.getY(), first.getY());
                }
            });
        }

        BlockPos saplingPos = type == BlockCluster.Type.TREE ? findTreeBase(blocks) : null;
        int saplingMeta = type == BlockCluster.Type.TREE ? getSaplingMeta(world.getBlockState(origin)) : -1;
        boolean vanillaTree = type == BlockCluster.Type.TREE && isVanillaTreeLog(world.getBlockState(origin));
        event.setCanceled(true);
        for (BlockPos pos : blocks) {
            harvestBlock(world, pos, event.getPlayer());
        }

        if (saplingPos != null && vanillaTree) {
            replant(world, saplingPos, saplingMeta, event.getPlayer());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockPlaced(BlockEvent.PlaceEvent event) {
        World world = event.getWorld();
        if (world.isRemote || BlockCluster.getType(world, event.getPos()) == null) {
            return;
        }
        PlacedBlockData.markPlayerPlaced(world, event.getPos());
    }

    @SubscribeEvent
    public static void onBlockHarvested(BlockEvent.HarvestDropsEvent event) {
        if (!event.getWorld().isRemote) {
            PlacedBlockData.clear(event.getWorld(), event.getPos());
        }
    }

    private static void harvestBlock(World world, BlockPos pos, net.minecraft.entity.player.EntityPlayer player) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (!block.canHarvestBlock(world, pos, player)) {
            return;
        }

        ItemStack tool = player.getHeldItemMainhand();
        int silkTouch = EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, tool);
        int fortune = EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, tool);
        NonNullList<ItemStack> drops = NonNullList.create();
        boolean silkHarvest = silkTouch > 0 && block.canSilkHarvest(world, pos, state, player);
        if (silkHarvest) {
            ItemStack silkDrop = new ItemStack(block, 1, block.damageDropped(state));
            if (!silkDrop.isEmpty()) {
                drops.add(silkDrop);
            }
        } else {
            block.getDrops(drops, world, pos, state, fortune);
        }

        int experience = silkHarvest ? 0 : block.getExpDrop(state, world, pos, fortune);
        world.setBlockToAir(pos);
        world.playEvent(2001, pos, Block.getStateId(state));
        for (ItemStack drop : drops) {
            ItemStack remaining = drop.copy();
            if (!player.inventory.addItemStackToInventory(remaining) && !remaining.isEmpty()) {
                player.dropItem(remaining, false);
            }
        }
        if (experience > 0) {
            world.spawnEntity(new EntityXPOrb(world, pos.getX() + 0.5D, pos.getY() + 0.5D,
                    pos.getZ() + 0.5D, experience));
        }

        if (!tool.isEmpty()) {
            tool.damageItem(1, player);
        }
    }

    private static BlockPos findTreeBase(List<BlockPos> blocks) {
        BlockPos base = blocks.get(0);
        for (BlockPos pos : blocks) {
            if (pos.getY() < base.getY()) {
                base = pos;
            }
        }
        return base;
    }

    private static boolean isVanillaTreeLog(IBlockState state) {
        Block block = state.getBlock();
        return block == Blocks.LOG || block == Blocks.LOG2;
    }

    private static int getSaplingMeta(IBlockState state) {
        int logMeta = state.getBlock().getMetaFromState(state) & 3;
        return state.getBlock() == Blocks.LOG2 ? logMeta + 4 : logMeta;
    }

    private static void replant(World world, BlockPos pos, int metadata,
                                net.minecraft.entity.player.EntityPlayer player) {
        IBlockState sapling = Blocks.SAPLING.getStateFromMeta(metadata)
                .withProperty(BlockSapling.STAGE, Integer.valueOf(0));
        if (!world.isAirBlock(pos) || !Blocks.SAPLING.canPlaceBlockAt(world, pos)) {
            return;
        }

        ItemStack requiredSapling = new ItemStack(Blocks.SAPLING, 1, metadata);
        for (int slot = 0; slot < player.inventory.mainInventory.size(); slot++) {
            ItemStack stack = player.inventory.mainInventory.get(slot);
            if (!stack.isEmpty() && ItemStack.areItemsEqual(stack, requiredSapling)
                    && ItemStack.areItemStackTagsEqual(stack, requiredSapling)) {
                stack.shrink(1);
                world.setBlockState(pos, sapling, 3);
                return;
            }
        }
    }
}
