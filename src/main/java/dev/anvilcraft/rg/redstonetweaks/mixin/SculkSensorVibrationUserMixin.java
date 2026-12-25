package dev.anvilcraft.rg.redstonetweaks.mixin;

import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.level.block.entity.SculkSensorBlockEntity$VibrationUser")
public abstract class SculkSensorVibrationUserMixin {
    @Inject(method = "getListenerRadius", at = @At("HEAD"), cancellable = true)
    private void redstoneTweaks$sculkSensorRange(CallbackInfoReturnable<Integer> cir) {
        if (RedstoneTweaksServerRules.sculkSensorRange != 8) {
            cir.setReturnValue(Math.clamp(RedstoneTweaksServerRules.sculkSensorRange, 1, 64));
        }
    }
}
