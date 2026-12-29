package dev.anvilcraft.rg.redstonetweaks.event;

import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaks;
import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import dev.anvilcraft.rg.redstonetweaks.util.MicroTimingManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.PistonEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure NeoForge event handlers for explosions/TNT, neighbor updates, piston NBT preservation,
 * rotator blocks, and MicroTiming logging.
 */
public final class RedstoneTweaksEvents {
    private static final int PENDING_BE_TIMEOUT_TICKS = 10;

    private record DimPos(ResourceKey<Level> dimension, BlockPos pos) {
    }

    private record StagedBlockEntity(BlockPos destPos, CompoundTag savedTag) {
    }

    private static final class PendingBlockEntity {
        final ResourceKey<Level> dimension;
        final BlockPos destPos;
        final CompoundTag savedTag;
        int ticksRemaining;

        PendingBlockEntity(ResourceKey<Level> dimension, BlockPos destPos, CompoundTag savedTag, int ticksRemaining) {
            this.dimension = dimension;
            this.destPos = destPos;
            this.savedTag = savedTag;
            this.ticksRemaining = ticksRemaining;
        }
    }

    private static final Map<DimPos, List<StagedBlockEntity>> STAGED_MOVED_BE = new ConcurrentHashMap<>();
    private static final Map<DimPos, PendingBlockEntity> PENDING_MOVED_BE_NBT = new ConcurrentHashMap<>();

    private RedstoneTweaksEvents() {
    }

    public static void onExplosionDetonate(@NotNull ExplosionEvent.Detonate event) {
        if (RedstoneTweaksServerRules.explosionNoBlockDamage) {
            event.getAffectedBlocks().clear();
        }
    }

    public static void onEntityJoinLevel(@NotNull EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof PrimedTnt tnt)) return;

        if (RedstoneTweaksServerRules.tntFuseDuration != 80) {
            tnt.setFuse(Math.max(0, RedstoneTweaksServerRules.tntFuseDuration));
        }
        if (RedstoneTweaksServerRules.tntPrimerMomentumRemoved) {
            tnt.setDeltaMovement(Vec3.ZERO);
        } else if (RedstoneTweaksServerRules.tntRandomRange >= 0.0) {
            double angle = RedstoneTweaksServerRules.tntRandomRange * Math.PI * 2.0;
            tnt.setDeltaMovement(-Math.sin(angle) * 0.02, 0.2, -Math.cos(angle) * 0.02);
        }

        if (RedstoneTweaksServerRules.mergeTNT && event.getLevel() instanceof ServerLevel level) {
            AABB box = tnt.getBoundingBox().inflate(0.05);
            List<PrimedTnt> nearby = level.getEntitiesOfClass(
                PrimedTnt.class,
                box,
                other -> other != tnt && other.getFuse() == tnt.getFuse()
                    && other.position().distanceToSqr(tnt.position()) < 0.0025
            );
            if (!nearby.isEmpty()) {
                event.setCanceled(true);
            }
        }
    }

    public static void onNeighborNotify(@NotNull BlockEvent.NeighborNotifyEvent event) {
        if (RedstoneTweaksServerRules.totallyNoBlockUpdate) {
            event.setCanceled(true);
            return;
        }
        if (RedstoneTweaksServerRules.microTiming && event.getLevel() instanceof ServerLevel serverLevel) {
            MicroTimingManager.logEvent(serverLevel, event.getPos(), "NeighborNotify (" + event.getState().getBlock().getName().getString() + ")");
        }
    }

    public static void onPistonPre(@NotNull PistonEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Direction dir = event.getDirection();
        if (RedstoneTweaksServerRules.microTiming) {
            MicroTimingManager.logEvent(level, event.getPos(), "Piston " + event.getPistonMoveType().name() + " " + dir.getName());
        }

        if (RedstoneTweaksServerRules.movableBlockEntities) {
            PistonStructureResolver resolver = event.getStructureHelper();
            if (resolver != null && resolver.resolve()) {
                Direction moveDir = event.getPistonMoveType().isExtend ? dir : dir.getOpposite();
                List<StagedBlockEntity> staged = new ArrayList<>();
                for (BlockPos movedPos : resolver.getToPush()) {
                    BlockEntity be = level.getBlockEntity(movedPos);
                    if (be != null && !(be instanceof PistonMovingBlockEntity)) {
                        CompoundTag tag = be.saveWithFullMetadata(level.registryAccess());
                        BlockPos dest = movedPos.relative(moveDir).immutable();
                        tag.putInt("x", dest.getX());
                        tag.putInt("y", dest.getY());
                        tag.putInt("z", dest.getZ());
                        staged.add(new StagedBlockEntity(dest, tag));
                    }
                }
                if (!staged.isEmpty()) {
                    STAGED_MOVED_BE.put(new DimPos(level.dimension(), event.getPos().immutable()), staged);
                }
            }
        }

        if (RedstoneTweaksServerRules.rotatorBlock && event.getPistonMoveType().isExtend) {
            BlockPos front = event.getPos().relative(dir);
            BlockState frontState = level.getBlockState(front);
            if (frontState.is(Blocks.CACTUS) || frontState.getBlock() instanceof GlazedTerracottaBlock) {
                BlockPos target = event.getPos().relative(dir.getOpposite());
                BlockState targetState = level.getBlockState(target);
                if (!targetState.isAir()) {
                    BlockState rotated = targetState.rotate(Rotation.CLOCKWISE_90);
                    if (!rotated.equals(targetState)) {
                        level.setBlock(target, rotated, Block.UPDATE_ALL);
                    }
                }
            }
        }
    }

    public static void onPistonPost(@NotNull PistonEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        List<StagedBlockEntity> staged = STAGED_MOVED_BE.remove(new DimPos(level.dimension(), event.getPos().immutable()));
        if (staged != null && RedstoneTweaksServerRules.movableBlockEntities) {
            for (StagedBlockEntity entry : staged) {
                DimPos key = new DimPos(level.dimension(), entry.destPos());
                PENDING_MOVED_BE_NBT.put(
                    key,
                    new PendingBlockEntity(level.dimension(), entry.destPos(), entry.savedTag(), PENDING_BE_TIMEOUT_TICKS)
                );
            }
        }
    }

    public static void onServerTickPost(@NotNull ServerTickEvent.Post event) {
        if (!STAGED_MOVED_BE.isEmpty()) {
            STAGED_MOVED_BE.clear();
        }
        if (PENDING_MOVED_BE_NBT.isEmpty()) return;

        Iterator<Map.Entry<DimPos, PendingBlockEntity>> it = PENDING_MOVED_BE_NBT.entrySet().iterator();
        while (it.hasNext()) {
            PendingBlockEntity pending = it.next().getValue();
            ServerLevel level = event.getServer().getLevel(pending.dimension);
            if (level == null) {
                it.remove();
                continue;
            }
            BlockEntity be = level.getBlockEntity(pending.destPos);
            if (be != null && !(be instanceof PistonMovingBlockEntity)) {
                try (ProblemReporter.ScopedCollector collector = new ProblemReporter.ScopedCollector(be.problemPath(), RedstoneTweaks.LOGGER)) {
                    be.loadWithComponents(TagValueInput.create(collector, level.registryAccess(), pending.savedTag));
                    be.setChanged();
                } catch (Exception e) {
                    RedstoneTweaks.LOGGER.debug("Failed to restore moved BlockEntity NBT at {}: {}", pending.destPos, e.getMessage());
                }
                it.remove();
            } else if (--pending.ticksRemaining <= 0) {
                it.remove();
            }
        }
    }

    public static void onServerStopped(@NotNull ServerStoppedEvent event) {
        STAGED_MOVED_BE.clear();
        PENDING_MOVED_BE_NBT.clear();
    }
}
