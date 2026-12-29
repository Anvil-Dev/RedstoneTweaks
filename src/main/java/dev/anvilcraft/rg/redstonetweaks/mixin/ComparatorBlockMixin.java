package dev.anvilcraft.rg.redstonetweaks.mixin;

import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ComparatorBlock.class)
public abstract class ComparatorBlockMixin {
    @Inject(method = "getInputSignal", at = @At("RETURN"), cancellable = true)
    private void redstoneTweaks$comparatorClockAndItemFrames(
        Level level,
        BlockPos pos,
        BlockState state,
        CallbackInfoReturnable<Integer> cir
    ) {
        if (!RedstoneTweaksServerRules.comparatorReadsClock && !RedstoneTweaksServerRules.comparatorBetterItemFrames) {
            return;
        }
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        BlockPos behind = pos.relative(facing);
        List<ItemFrame> frames = level.getEntitiesOfClass(
            ItemFrame.class,
            new AABB(behind),
            frame -> frame.getDirection() == facing.getOpposite()
        );
        if (frames.isEmpty()) {
            // Also check standard item frame mounted on the back of a solid block behind the comparator
            BlockPos twoBehind = behind.relative(facing);
            frames = level.getEntitiesOfClass(
                ItemFrame.class,
                new AABB(twoBehind),
                frame -> frame.getDirection() == facing
            );
        }
        if (frames.isEmpty()) return;

        ItemFrame frame = frames.getFirst();
        if (RedstoneTweaksServerRules.comparatorReadsClock && frame.getItem().is(Items.CLOCK)) {
            long dayTime = level.getOverworldClockTime() % 24000L;
            int signal = (int) ((dayTime * 15L) / 24000L) + 1;
            cir.setReturnValue(Math.clamp(signal, 1, 15));
        } else if (RedstoneTweaksServerRules.comparatorBetterItemFrames && !frame.getItem().isEmpty()) {
            int rotSignal = (frame.getRotation() % 8) + 1;
            if (rotSignal > cir.getReturnValue()) {
                cir.setReturnValue(rotSignal);
            }
        }
    }
}
