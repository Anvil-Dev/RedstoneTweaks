package dev.anvilcraft.rg.redstonetweaks.mixin;

import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(PistonStructureResolver.class)
public abstract class PistonStructureResolverMixin {
    @ModifyConstant(method = "addBlockLine", constant = @Constant(intValue = 12), require = 0)
    private int redstoneTweaks$pushLimit(int original) {
        return Math.max(0, RedstoneTweaksServerRules.pushLimit);
    }
}
