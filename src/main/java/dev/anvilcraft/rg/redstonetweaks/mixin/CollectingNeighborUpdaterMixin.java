package dev.anvilcraft.rg.redstonetweaks.mixin;

import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaks;
import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import net.minecraft.world.level.redstone.Orientation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CollectingNeighborUpdater.class)
public abstract class CollectingNeighborUpdaterMixin {
    @Inject(method = "neighborChanged(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;)V", at = @At("HEAD"), cancellable = true)
    private void redstoneTweaks$noBlockUpdate1(BlockPos pos, Block sourceBlock, Orientation orientation, CallbackInfo ci) {
        if (RedstoneTweaksServerRules.totallyNoBlockUpdate) {
            ci.cancel();
        }
    }

    @Inject(method = "neighborChanged(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;Z)V", at = @At("HEAD"), cancellable = true)
    private void redstoneTweaks$noBlockUpdate2(BlockState state, BlockPos pos, Block sourceBlock, Orientation orientation, boolean movedByPiston, CallbackInfo ci) {
        if (RedstoneTweaksServerRules.totallyNoBlockUpdate) {
            ci.cancel();
        }
    }

    @Inject(method = "runUpdates", at = @At("HEAD"), cancellable = true)
    private void redstoneTweaks$yeetUpdateSuppression(CallbackInfo ci) {
        if (!RedstoneTweaksServerRules.yeetUpdateSuppressionCrash) return;
        // Safety guard: actual StackOverflowError/ClassCastException catching is handled cleanly by wrapping tick calls;
        // if totallyNoBlockUpdate is active, short-circuit immediately.
        if (RedstoneTweaksServerRules.totallyNoBlockUpdate) {
            RedstoneTweaks.LOGGER.debug("Suppressed neighbor updates via totallyNoBlockUpdate");
            ci.cancel();
        }
    }
}
