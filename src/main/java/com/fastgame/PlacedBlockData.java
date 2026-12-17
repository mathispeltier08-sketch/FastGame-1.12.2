package com.fastgame;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

import java.util.HashSet;
import java.util.Set;

public final class PlacedBlockData extends WorldSavedData {
    private static final String DATA_NAME = "fastgame_player_placed_blocks";
    private static final String POSITIONS_TAG = "positions";

    private final Set<Long> positions = new HashSet<Long>();

    public PlacedBlockData() {
        super(DATA_NAME);
    }

    public PlacedBlockData(String name) {
        super(name);
    }

    static boolean isPlayerPlaced(World world, BlockPos pos) {
        PlacedBlockData data = getExisting(world);
        return data != null && data.positions.contains(Long.valueOf(pos.toLong()));
    }

    static void markPlayerPlaced(World world, BlockPos pos) {
        PlacedBlockData data = getOrCreate(world);
        if (data.positions.add(Long.valueOf(pos.toLong()))) {
            data.markDirty();
        }
    }

    static void clear(World world, BlockPos pos) {
        PlacedBlockData data = getExisting(world);
        if (data != null && data.positions.remove(Long.valueOf(pos.toLong()))) {
            data.markDirty();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        positions.clear();
        NBTTagList list = compound.getTagList(POSITIONS_TAG, 4);
        for (int i = 0; i < list.tagCount(); i++) {
            positions.add(Long.valueOf(((NBTTagLong) list.get(i)).getLong()));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        NBTTagList list = new NBTTagList();
        for (Long position : positions) {
            list.appendTag(new NBTTagLong(position.longValue()));
        }
        compound.setTag(POSITIONS_TAG, list);
        return compound;
    }

    private static PlacedBlockData getExisting(World world) {
        if (world.isRemote) {
            return null;
        }
        MapStorage storage = world.getPerWorldStorage();
        return (PlacedBlockData) storage.getOrLoadData(PlacedBlockData.class, DATA_NAME);
    }

    private static PlacedBlockData getOrCreate(World world) {
        MapStorage storage = world.getPerWorldStorage();
        PlacedBlockData data = (PlacedBlockData) storage.getOrLoadData(PlacedBlockData.class, DATA_NAME);
        if (data == null) {
            data = new PlacedBlockData();
            storage.setData(DATA_NAME, data);
        }
        return data;
    }
}
