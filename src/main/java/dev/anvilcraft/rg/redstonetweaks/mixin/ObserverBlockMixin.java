package dev.anvilcraft.rg.redstonetweaks.mixin;

import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ObserverBlock.class)
public abstract class ObserverBlockMixin {
    @Inject(method = "updateShape", at = @At("HEAD"), cancellable = true)
    private void redstoneTweaks$observerNoDetection(
        BlockState state,
        LevelReader level,
        ScheduledTickAccess scheduledTickAccess,
        BlockPos pos,
        Direction direction,
        BlockPos neighborPos,
        BlockState neighborState,
        RandomSource random,
        CallbackInfoReturnable<BlockState> cir
    ) {
        if (RedstoneTweaksServerRules.observerNoDetection) {
            cir.setReturnValue(state);
        }
    }
}
