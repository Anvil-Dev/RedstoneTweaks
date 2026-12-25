package dev.anvilcraft.rg.redstonetweaks.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class CustomMovableBlockManager {
    private static final Set<Identifier> CUSTOM_MOVABLE = ConcurrentHashMap.newKeySet();

    private CustomMovableBlockManager() {
    }

    public static boolean add(@NotNull Identifier blockId) {
        return CUSTOM_MOVABLE.add(blockId);
    }

    public static boolean remove(@NotNull Identifier blockId) {
        return CUSTOM_MOVABLE.remove(blockId);
    }

    public static boolean isCustomMovable(@NotNull Block block) {
        if (CUSTOM_MOVABLE.isEmpty()) return false;
        return CUSTOM_MOVABLE.contains(BuiltInRegistries.BLOCK.getKey(block));
    }

    public static @NotNull Set<Identifier> getAll() {
        return Collections.unmodifiableSet(CUSTOM_MOVABLE);
    }

    public static void clear() {
        CUSTOM_MOVABLE.clear();
    }
}
