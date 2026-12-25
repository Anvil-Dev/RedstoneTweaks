package dev.anvilcraft.rg.redstonetweaks.mixin;

import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RepeaterBlock.class)
public abstract class RepeaterBlockMixin {
    @Inject(method = "getDelay", at = @At("RETURN"), cancellable = true)
    private void redstoneTweaks$repeaterHalfDelay(BlockState state, CallbackInfoReturnable<Integer> cir) {
        if (RedstoneTweaksServerRules.repeaterHalfDelay) {
            cir.setReturnValue(Math.max(1, cir.getReturnValue() / 2));
        }
    }
}
