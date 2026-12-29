package dev.anvilcraft.rg.redstonetweaks.mixin;

import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import dev.anvilcraft.rg.redstonetweaks.util.CustomMovableBlockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
public abstract class PistonBaseBlockMixin {
    @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true)
    private static void redstoneTweaks$isPushable(
        BlockState state,
        Level level,
        BlockPos pos,
        Direction movementDirection,
        boolean allowDestroy,
        Direction pistonFacing,
        CallbackInfoReturnable<Boolean> cir
    ) {
        // Never bypass vanilla's fundamental build-height, world-border, indestructible, or technical-block safety guards.
        if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos)) {
            return;
        }
        if (movementDirection == Direction.DOWN && pos.getY() == level.getMinY()) {
            return;
        }
        if (movementDirection == Direction.UP && pos.getY() == level.getMaxY()) {
            return;
        }
        if (state.getDestroySpeed(level, pos) == -1.0F) {
            return;
        }
        if (state.is(Blocks.PISTON_HEAD)
            || state.is(Blocks.MOVING_PISTON)
            || state.is(Blocks.BEDROCK)
            || state.is(Blocks.STRUCTURE_BLOCK)
            || state.is(Blocks.JIGSAW)
            || state.is(Blocks.END_GATEWAY)
            || state.is(Blocks.COMMAND_BLOCK)
            || state.is(Blocks.REPEATING_COMMAND_BLOCK)
            || state.is(Blocks.CHAIN_COMMAND_BLOCK)) {
            return;
        }
        if ((state.is(Blocks.PISTON) || state.is(Blocks.STICKY_PISTON)) && state.getValue(PistonBaseBlock.EXTENDED)) {
            return;
        }

        if (RedstoneTweaksServerRules.movableAmethyst && state.is(Blocks.BUDDING_AMETHYST)) {
            cir.setReturnValue(true);
            return;
        }
        if (RedstoneTweaksServerRules.customMovableBlock && CustomMovableBlockManager.isCustomMovable(state.getBlock())) {
            cir.setReturnValue(true);
            return;
        }
        if (RedstoneTweaksServerRules.movableBlockEntities && state.hasBlockEntity()) {
            if (!state.is(Blocks.OBSIDIAN)
                && !state.is(Blocks.CRYING_OBSIDIAN)
                && !state.is(Blocks.RESPAWN_ANCHOR)
                && !state.is(Blocks.REINFORCED_DEEPSLATE)
                && !state.is(Blocks.SPAWNER)
                && !state.is(Blocks.END_PORTAL_FRAME)) {
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(method = "getNeighborSignal", at = @At("HEAD"), cancellable = true)
    private void redstoneTweaks$quasiConnectivity(
        SignalGetter level,
        BlockPos pos,
        Direction pistonFacing,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!RedstoneTweaksServerRules.quasiConnectivity) {
            for (Direction dir : Direction.values()) {
                if (dir != pistonFacing && level.hasSignal(pos.relative(dir), dir)) {
                    cir.setReturnValue(true);
                    return;
                }
            }
            cir.setReturnValue(false);
        }
    }
}
