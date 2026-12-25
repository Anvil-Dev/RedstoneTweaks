package dev.anvilcraft.rg.redstonetweaks.mixin;

import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import net.minecraft.world.level.block.PoweredRailBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(PoweredRailBlock.class)
public abstract class PoweredRailBlockMixin {
    @ModifyConstant(method = "findPoweredRailSignal", constant = @Constant(intValue = 8), require = 0)
    private int redstoneTweaks$railPowerLimit(int original) {
        return Math.max(1, RedstoneTweaksServerRules.railPowerLimit - 1);
    }
}
