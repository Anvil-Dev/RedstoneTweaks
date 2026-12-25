package dev.anvilcraft.rg.redstonetweaks.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import dev.anvilcraft.rg.redstonetweaks.util.CustomMovableBlockManager;
import dev.anvilcraft.rg.redstonetweaks.util.MicroTimingManager;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jetbrains.annotations.NotNull;

public final class RedstoneTweaksCommands {
    private RedstoneTweaksCommands() {
    }

    public static void register(@NotNull RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(
            Commands.literal("customMovableBlock")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("list").executes(ctx -> {
                    var all = CustomMovableBlockManager.getAll();
                    ctx.getSource().sendSuccess(() -> Component.literal("Custom movable blocks (" + all.size() + "): " + all)
                        .withStyle(ChatFormatting.AQUA), false);
                    return all.size();
                }))
                .then(Commands.literal("add")
                    .then(Commands.argument("block", StringArgumentType.string()).executes(ctx -> {
                        Identifier id = parseId(StringArgumentType.getString(ctx, "block"));
                        CustomMovableBlockManager.add(id);
                        ctx.getSource().sendSuccess(() -> Component.literal("Added custom movable block: " + id)
                            .withStyle(ChatFormatting.GREEN), false);
                        return 1;
                    })))
                .then(Commands.literal("remove")
                    .then(Commands.argument("block", StringArgumentType.string()).executes(ctx -> {
                        Identifier id = parseId(StringArgumentType.getString(ctx, "block"));
                        boolean removed = CustomMovableBlockManager.remove(id);
                        ctx.getSource().sendSuccess(() -> Component.literal((removed ? "Removed " : "Not found: ") + id)
                            .withStyle(removed ? ChatFormatting.YELLOW : ChatFormatting.RED), false);
                        return removed ? 1 : 0;
                    })))
        );

        dispatcher.register(
            Commands.literal("microtiming")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("on").executes(ctx -> {
                    RedstoneTweaksServerRules.microTiming = true;
                    ctx.getSource().sendSuccess(() -> Component.literal("MicroTiming enabled (radius="
                        + MicroTimingManager.getBroadcastRadius() + ").").withStyle(ChatFormatting.GREEN), false);
                    return 1;
                }))
                .then(Commands.literal("off").executes(ctx -> {
                    RedstoneTweaksServerRules.microTiming = false;
                    ctx.getSource().sendSuccess(() -> Component.literal("MicroTiming disabled.")
                        .withStyle(ChatFormatting.YELLOW), false);
                    return 1;
                }))
                .then(Commands.literal("radius")
                    .then(Commands.argument("blocks", IntegerArgumentType.integer(4, 256)).executes(ctx -> {
                        int r = IntegerArgumentType.getInteger(ctx, "blocks");
                        MicroTimingManager.setBroadcastRadius(r);
                        ctx.getSource().sendSuccess(() -> Component.literal("MicroTiming broadcast radius set to " + r + ".")
                            .withStyle(ChatFormatting.AQUA), false);
                        return 1;
                    })))
        );
    }

    private static @NotNull Identifier parseId(@NotNull String raw) {
        return raw.contains(":") ? Identifier.parse(raw) : Identifier.withDefaultNamespace(raw);
    }
}
