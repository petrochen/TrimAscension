package com.trimascension.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.trimascension.boss.BossData;
import com.trimascension.boss.BossRegistry;
import com.trimascension.boss.TrimBoss;
import com.trimascension.lore.LoreBooks;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.world.item.ItemStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;

import java.util.concurrent.CompletableFuture;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class BossCommand {

    private static final SuggestionProvider<CommandSourceStack> TRIM_ID_SUGGESTIONS =
        (context, builder) -> {
            for (TrimBoss boss : BossRegistry.getAll()) {
                builder.suggest(boss.getTrimId());
            }
            return builder.buildFuture();
        };

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                literal("trimascension")
                    .then(literal("boss")
                        .requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()))
                        .then(argument("trimId", StringArgumentType.word())
                            .suggests(TRIM_ID_SUGGESTIONS)
                            .executes(BossCommand::spawnBoss)
                        )
                    )
                    .then(literal("bossstatus")
                        .requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()))
                        .executes(BossCommand::listBossStatus)
                    )
                    .then(literal("bossreset")
                        .requires(source -> Commands.LEVEL_ADMINS.check(source.permissions()))
                        .then(argument("trimId", StringArgumentType.word())
                            .suggests(TRIM_ID_SUGGESTIONS)
                            .executes(BossCommand::resetBoss)
                        )
                    )
                    .then(literal("lore")
                        .then(argument("trimId", StringArgumentType.word())
                            .suggests(TRIM_ID_SUGGESTIONS)
                            .executes(BossCommand::giveLoreBook)
                        )
                    )
            );
        });
    }

    private static int spawnBoss(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        String trimId = StringArgumentType.getString(ctx, "trimId");

        TrimBoss boss = BossRegistry.getBoss(trimId);
        if (boss == null) {
            source.sendSuccess(() -> Component.literal("§cUnknown boss trim ID: " + trimId), false);
            return 0;
        }

        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception e) {
            source.sendSuccess(() -> Component.literal("§cThis command must be run by a player."), false);
            return 0;
        }

        ServerLevel world = (ServerLevel) player.level();
        BlockPos pos = player.blockPosition();

        boolean spawned = boss.trySpawnBoss(world, pos, player);
        if (spawned) {
            source.sendSuccess(() -> Component.literal("§aSpawned boss §6" + boss.getBossName() + " §aat your location."), false);
        }
        return spawned ? 1 : 0;
    }

    private static int listBossStatus(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();

        ServerLevel world;
        try {
            world = source.getPlayerOrException().level();
        } catch (Exception e) {
            // Fall back to overworld if not run by a player
            world = source.getServer().overworld();
        }

        BossData data = BossData.get(world);
        StringBuilder sb = new StringBuilder("§6[Trim Ascension] Boss Status:\n");

        for (TrimBoss boss : BossRegistry.getAll()) {
            boolean defeated = data.isDefeated(boss.getTrimId());
            sb.append("  §7").append(boss.getTrimId())
              .append(" §f(").append(boss.getBossName()).append("): ")
              .append(defeated ? "§aDefeated" : "§cAlive")
              .append("\n");
        }

        String message = sb.toString();
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    private static int resetBoss(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        String trimId = StringArgumentType.getString(ctx, "trimId");

        TrimBoss boss = BossRegistry.getBoss(trimId);
        if (boss == null) {
            source.sendSuccess(() -> Component.literal("§cUnknown boss trim ID: " + trimId), false);
            return 0;
        }

        ServerLevel world;
        try {
            world = source.getPlayerOrException().level();
        } catch (Exception e) {
            world = source.getServer().overworld();
        }

        BossData data = BossData.get(world);
        data.removeDefeated(trimId);
        source.sendSuccess(
            () -> Component.literal("§aBoss §6" + boss.getBossName() + " §ahas been reset and can be fought again."),
            true
        );
        return 1;
    }

    private static int giveLoreBook(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        String trimId = StringArgumentType.getString(ctx, "trimId");

        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception e) {
            source.sendSuccess(() -> Component.literal("§cThis command must be run by a player."), false);
            return 0;
        }

        ItemStack book = LoreBooks.createLoreBook(trimId);
        if (book.isEmpty()) {
            source.sendSuccess(() -> Component.literal("§cNo lore book found for trim ID: " + trimId), false);
            return 0;
        }

        if (!player.getInventory().add(book)) {
            // Inventory full — drop at feet
            player.drop(book, false);
        }

        source.sendSuccess(
            () -> Component.literal("§aGave lore book for §6" + trimId + " §ato §e" + player.getName().getString()),
            false
        );
        return 1;
    }
}
