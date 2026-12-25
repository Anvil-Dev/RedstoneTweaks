package dev.anvilcraft.rg.redstonetweaks.event;

import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaks;
import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import dev.anvilcraft.rg.redstonetweaks.util.MicroTimingManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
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
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure NeoForge event handlers for explosions/TNT, neighbor updates, piston NBT preservation,
 * rotator blocks, and MicroTiming logging.
 */
public final class RedstoneTweaksEvents {
    private static final Map<BlockPos, CompoundTag> PENDING_MOVED_BE_NBT = new ConcurrentHashMap<>();

    private RedstoneTweaksEvents() {
    }

    public static void onExplosionDetonate(@NotNull ExplosionEvent.Detonate event) {
        if (RedstoneTweaksServerRules.explosionNoBlockDamage) {
            event.getAffectedBlocks().clear();
        }
    }

    public static void onEntityJoinLevel(@NotNull EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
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
                for (BlockPos movedPos : resolver.getToPush()) {
                    BlockEntity be = level.getBlockEntity(movedPos);
                    if (be != null) {
                        CompoundTag tag = be.saveWithFullMetadata(level.registryAccess());
                        BlockPos dest = movedPos.relative(dir);
                        tag.putInt("x", dest.getX());
                        tag.putInt("y", dest.getY());
                        tag.putInt("z", dest.getZ());
                        PENDING_MOVED_BE_NBT.put(dest.immutable(), tag);
                    }
                }
            }
        }
    }

    public static void onPistonPost(@NotNull PistonEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Direction dir = event.getDirection();

        if (RedstoneTweaksServerRules.movableBlockEntities && !PENDING_MOVED_BE_NBT.isEmpty()) {
            PistonStructureResolver resolver = event.getStructureHelper();
            if (resolver != null) {
                for (BlockPos movedPos : resolver.getToPush()) {
                    BlockPos dest = movedPos.relative(dir);
                    CompoundTag tag = PENDING_MOVED_BE_NBT.remove(dest);
                    if (tag != null) {
                        BlockEntity be = level.getBlockEntity(dest);
                        if (be != null) {
                            try (ProblemReporter.ScopedCollector collector = new ProblemReporter.ScopedCollector(be.problemPath(), RedstoneTweaks.LOGGER)) {
                                be.loadWithComponents(TagValueInput.create(collector, level.registryAccess(), tag));
                                be.setChanged();
                            } catch (Exception e) {
                                RedstoneTweaks.LOGGER.debug("Failed to restore moved BlockEntity NBT at {}: {}", dest, e.getMessage());
                            }
                        }
                    }
                }
            }
        }

        if (RedstoneTweaksServerRules.rotatorBlock) {
            BlockPos front = event.getPos().relative(dir);
            BlockState frontState = level.getBlockState(front);
            if (frontState.is(Blocks.CACTUS) || frontState.getBlock() instanceof GlazedTerracottaBlock) {
                BlockPos target = front.relative(dir);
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

    public static void onServerStopped(@NotNull ServerStoppedEvent event) {
        PENDING_MOVED_BE_NBT.clear();
    }
}
