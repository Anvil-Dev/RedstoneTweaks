package dev.anvilcraft.rg.redstonetweaks.util;

import dev.anvilcraft.rg.api.server.TranslationUtil;
import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/**
 * Carpet TIS Addition style MicroTiming marker:
 * Placing an End Rod pointing into a Wool block logs neighbor/piston/block events on that block
 * to nearby players when `microTiming` is enabled.
 */
public final class MicroTimingManager {
    private static volatile int broadcastRadius = 32;

    private MicroTimingManager() {
    }

    public static int getBroadcastRadius() {
        return broadcastRadius;
    }

    public static void setBroadcastRadius(int radius) {
        broadcastRadius = Math.clamp(radius, 4, 256);
    }

    public static void logEvent(@NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull String eventName) {
        if (!RedstoneTweaksServerRules.microTiming) return;
        BlockState wool = findAdjacentMarkedWool(level, pos);
        if (wool == null) return;

        String woolName = BuiltInRegistries.BLOCK.getKey(wool.getBlock()).getPath();
        long tick = level.getGameTime();
        Component msg = TranslationUtil.trans(
            "redstone_tweaks.command.microtiming.log",
            String.valueOf(tick),
            Component.literal(woolName).withStyle(ChatFormatting.AQUA),
            pos.toShortString(),
            Component.literal(eventName).withStyle(ChatFormatting.YELLOW)
        ).withStyle(ChatFormatting.GRAY);

        double maxDistSq = (double) broadcastRadius * broadcastRadius;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= maxDistSq) {
                player.sendSystemMessage(msg);
            }
        }
    }

    private static BlockState findAdjacentMarkedWool(@NotNull ServerLevel level, @NotNull BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos woolPos = pos.relative(dir);
            BlockState state = level.getBlockState(woolPos);
            if (!state.is(BlockTags.WOOL)) continue;
            for (Direction rodDir : Direction.values()) {
                if (level.getBlockState(woolPos.relative(rodDir)).is(Blocks.END_ROD)) {
                    return state;
                }
            }
        }
        return null;
    }
}
