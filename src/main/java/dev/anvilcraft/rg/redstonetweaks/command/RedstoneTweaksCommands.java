package dev.anvilcraft.rg.redstonetweaks.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.anvilcraft.rg.api.server.TranslationUtil;
import dev.anvilcraft.rg.redstonetweaks.RedstoneTweaksServerRules;
import dev.anvilcraft.rg.redstonetweaks.util.CustomMovableBlockManager;
import dev.anvilcraft.rg.redstonetweaks.util.MicroTimingManager;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jetbrains.annotations.NotNull;

public final class RedstoneTweaksCommands {
    private static final SuggestionProvider<CommandSourceStack> BLOCK_SUGGESTIONS =
        SuggestionProviders.serverOnly((server, ctx, builder) ->
            SuggestionContext.suggestResource(BuiltInRegistries.BLOCK.keySet(), builder)
        );

    private RedstoneTweaksCommands() {
    }

    public static void register(@NotNull RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(
            Commands.literal("customMovableBlock")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("list").executes(ctx -> {
                    var all = CustomMovableBlockManager.getAll();
                    ctx.getSource().sendSuccess(() -> TranslationUtil.trans(
                        "redstone_tweaks.command.custom_movable.list",
                        String.valueOf(all.size()),
                        String.valueOf(all)
                    ).withStyle(ChatFormatting.AQUA), false);
                    return all.size();
                }))
                .then(Commands.literal("add")
                    .then(Commands.argument("block", IdentifierArgument.id())
                        .suggests(BLOCK_SUGGESTIONS)
                        .executes(ctx -> {
                            Identifier id = IdentifierArgument.getId(ctx, "block");
                            CustomMovableBlockManager.add(id);
                            ctx.getSource().sendSuccess(() -> TranslationUtil.trans(
                                "redstone_tweaks.command.custom_movable.add",
                                id.toString()
                            ).withStyle(ChatFormatting.GREEN), false);
                            return 1;
                        })))
                .then(Commands.literal("remove")
                    .then(Commands.argument("block", IdentifierArgument.id())
                        .suggests(BLOCK_SUGGESTIONS)
                        .executes(ctx -> {
                            Identifier id = IdentifierArgument.getId(ctx, "block");
                            boolean removed = CustomMovableBlockManager.remove(id);
                            ctx.getSource().sendSuccess(() -> TranslationUtil.trans(
                                removed
                                    ? "redstone_tweaks.command.custom_movable.remove"
                                    : "redstone_tweaks.command.custom_movable.not_found",
                                id.toString()
                            ).withStyle(removed ? ChatFormatting.YELLOW : ChatFormatting.RED), false);
                            return removed ? 1 : 0;
                        })))
        );

        dispatcher.register(
            Commands.literal("microtiming")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("on").executes(ctx -> {
                    RedstoneTweaksServerRules.microTiming = true;
                    ctx.getSource().sendSuccess(() -> TranslationUtil.trans(
                        "redstone_tweaks.command.microtiming.enabled",
                        String.valueOf(MicroTimingManager.getBroadcastRadius())
                    ).withStyle(ChatFormatting.GREEN), false);
                    return 1;
                }))
                .then(Commands.literal("off").executes(ctx -> {
                    RedstoneTweaksServerRules.microTiming = false;
                    ctx.getSource().sendSuccess(() -> TranslationUtil.trans(
                        "redstone_tweaks.command.microtiming.disabled"
                    ).withStyle(ChatFormatting.YELLOW), false);
                    return 1;
                }))
                .then(Commands.literal("radius")
                    .then(Commands.argument("blocks", IntegerArgument.integer(4, 256)).executes(ctx -> {
                        int r = IntegerArgument.getInteger(ctx, "blocks");
                        MicroTimingManager.setBroadcastRadius(r);
                        ctx.getSource().sendSuccess(() -> TranslationUtil.trans(
                            "redstone_tweaks.command.microtiming.radius",
                            String.valueOf(r)
                        ).withStyle(ChatFormatting.AQUA), false);
                        return 1;
                    })))
        );
    }
}
