package dev.anvilcraft.rg.redstonetweaks;

import com.mojang.logging.LogUtils;
import dev.anvilcraft.rg.redstonetweaks.command.RedstoneTweaksCommands;
import dev.anvilcraft.rg.redstonetweaks.event.RedstoneTweaksEvents;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

@Mod(RedstoneTweaks.MOD_ID)
public class RedstoneTweaks {
    public static final String MOD_ID = "redstone_tweaks";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RedstoneTweaks(@SuppressWarnings("unused") @NotNull IEventBus modEventBus, @SuppressWarnings("unused") @NotNull ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(RedstoneTweaksEvents::onExplosionDetonate);
        NeoForge.EVENT_BUS.addListener(RedstoneTweaksEvents::onEntityJoinLevel);
        NeoForge.EVENT_BUS.addListener(RedstoneTweaksEvents::onNeighborNotify);
        NeoForge.EVENT_BUS.addListener(RedstoneTweaksEvents::onPistonPre);
        NeoForge.EVENT_BUS.addListener(RedstoneTweaksEvents::onPistonPost);
        NeoForge.EVENT_BUS.addListener(RedstoneTweaksEvents::onServerTickPost);
        NeoForge.EVENT_BUS.addListener(RedstoneTweaksEvents::onServerStopped);
        NeoForge.EVENT_BUS.addListener(RedstoneTweaksCommands::register);
    }

    public static @NotNull Identifier id(@NotNull String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
