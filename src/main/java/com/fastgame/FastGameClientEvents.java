package com.fastgame;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = FastGame.MOD_ID, value = Side.CLIENT)
public final class FastGameClientEvents {
    private static final Map<Integer, MiningSession> SESSIONS = new HashMap<Integer, MiningSession>();

    private FastGameClientEvents() {
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        EntityPlayer player = event.getEntityPlayer();
        World world = player.world;
        int playerId = player.getEntityId();
        MiningSession previous = SESSIONS.get(playerId);

        if (player.isSneaking()) {
            clearSession(world, playerId, previous);
            return;
        }

        BlockCluster.Type type = BlockCluster.getType(world, event.getPos());
        if (type == null) {
            clearSession(world, playerId, previous);
            return;
        }

        List<BlockPos> blocks = BlockCluster.find(world, event.getPos(), type);
        if (blocks.size() < 2) {
            clearSession(world, playerId, previous);
            return;
        }

        MiningSession session = previous;
        if (session == null || !session.origin.equals(event.getPos()) || session.world != world) {
            clearSession(world, playerId, previous);
            session = new MiningSession(world, event.getPos(), blocks);
            SESSIONS.put(playerId, session);
        }

        float relativeHardness = world.getBlockState(event.getPos())
                .getPlayerRelativeBlockHardness(player, world, event.getPos());
        session.progress = Math.min(1.0F, session.progress + Math.max(0.0F, relativeHardness));
        session.lastTick = world.getTotalWorldTime();
        int stage = Math.min(9, MathHelper.floor(session.progress * 10.0F));
        for (BlockPos pos : session.blocks) {
            if (!pos.equals(session.origin)) {
                world.sendBlockBreakProgress(playerId, pos, stage);
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        World world = Minecraft.getMinecraft().world;
        for (Integer playerId : new ArrayList<Integer>(SESSIONS.keySet())) {
            MiningSession session = SESSIONS.get(playerId);
            if (session != null && (world != session.world
                    || world == null || world.getTotalWorldTime() - session.lastTick > 4L)) {
                clearSession(session.world, playerId, session);
            }
        }
    }

    private static void clearSession(World world, int playerId, MiningSession session) {
        if (session == null) {
            return;
        }
        for (BlockPos pos : session.blocks) {
            if (!pos.equals(session.origin)) {
                world.sendBlockBreakProgress(playerId, pos, -1);
            }
        }
        SESSIONS.remove(playerId);
    }

    private static final class MiningSession {
        private final World world;
        private final BlockPos origin;
        private final List<BlockPos> blocks;
        private float progress;
        private long lastTick;

        private MiningSession(World world, BlockPos origin, List<BlockPos> blocks) {
            this.world = world;
            this.origin = origin.toImmutable();
            this.blocks = blocks;
        }
    }
}
