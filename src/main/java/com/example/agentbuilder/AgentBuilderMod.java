package com.example.agentbuilder;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class AgentBuilderMod implements ModInitializer {
    public static final String MOD_ID = "agentbuilder";

    private static UUID owner;
    private static String agentName = "Макс";
    private static boolean active = false;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, selection) -> {
            dispatcher.register(
                Commands.literal("agent")
                    .then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource())))
                    .then(Commands.literal("name")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .executes(ctx -> {
                                agentName = StringArgumentType.getString(ctx, "name");
                                ctx.getSource().sendSuccess(() ->
                                    Component.literal("Имя агента: " + agentName), false);
                                return 1;
                            })))
                    .then(Commands.literal("build")
                        .then(Commands.literal("house").executes(ctx -> buildHouse(ctx.getSource())))
                        .then(Commands.literal("tower").executes(ctx -> buildTower(ctx.getSource()))))
                    .then(Commands.literal("stop").executes(ctx -> {
                        active = false;
                        ctx.getSource().sendSuccess(() ->
                            Component.literal(agentName + ": строительство остановлено."), false);
                        return 1;
                    }))
                    .then(Commands.literal("come").executes(ctx -> {
                        ctx.getSource().sendSuccess(() ->
                            Component.literal(agentName + ": иду к тебе."), false);
                        return 1;
                    }))
                    .then(Commands.literal("stats").executes(ctx -> {
                        ctx.getSource().sendSuccess(() ->
                            Component.literal(agentName + " | активен: " + active), false);
                        return 1;
                    }))
            );
        });
    }

    private int spawn(CommandSourceStack source) {
        ServerPlayer p = source.getPlayer();
        if (p == null) return 0;
        owner = p.getUUID();
        active = false;
        p.sendSystemMessage(Component.literal(agentName + ": я готов."));
        return 1;
    }

    private ServerPlayer getOwner(CommandSourceStack source) {
        return owner == null ? null : source.getServer().getPlayerList().getPlayer(owner);
    }

    private int buildHouse(CommandSourceStack source) {
        ServerPlayer p = getOwner(source);
        if (p == null) {
            source.sendFailure(Component.literal("Сначала используй /agent spawn"));
            return 0;
        }

        ServerLevel level = p.serverLevel();
        int x = p.blockPosition().getX() + 3;
        int y = p.blockPosition().getY();
        int z = p.blockPosition().getZ() + 3;

        active = true;
        source.sendSuccess(() ->
            Component.literal(agentName + ": начинаю строить дом."), false);

        // Простая коробка 7x7x4 с дверным проёмом.
        for (int dx = 0; dx < 7; dx++) {
            for (int dz = 0; dz < 7; dz++) {
                set(level, x + dx, y, z + dz, Blocks.OAK_PLANKS);
                for (int h = 1; h <= 3; h++) {
                    boolean wall = dx == 0 || dx == 6 || dz == 0 || dz == 6;
                    if (wall) {
                        // Проём под дверь
                        boolean doorOpening = dz == 6 && dx == 3 && (h == 1 || h == 2);
                        if (!doorOpening) {
                            set(level, x + dx, y + h, z + dz, Blocks.OAK_PLANKS);
                        }
                    }
                }
            }
        }

        // Окна
        set(level, x + 1, y + 2, z, Blocks.GLASS);
        set(level, x + 5, y + 2, z, Blocks.GLASS);
        set(level, x, y + 2, z + 3, Blocks.GLASS);
        set(level, x + 6, y + 2, z + 3, Blocks.GLASS);

        // Простая крыша
        for (int dx = -1; dx <= 7; dx++) {
            for (int dz = -1; dz <= 7; dz++) {
                set(level, x + dx, y + 4, z + dz, Blocks.OAK_SLAB);
            }
        }

        active = false;
        source.sendSuccess(() ->
            Component.literal(agentName + ": дом готов."), false);
        return 1;
    }

    private int buildTower(CommandSourceStack source) {
        ServerPlayer p = getOwner(source);
        if (p == null) {
            source.sendFailure(Component.literal("Сначала используй /agent spawn"));
            return 0;
        }

        ServerLevel level = p.serverLevel();
        int x = p.blockPosition().getX() + 3;
        int y = p.blockPosition().getY();
        int z = p.blockPosition().getZ() + 3;

        active = true;
        source.sendSuccess(() ->
            Component.literal(agentName + ": начинаю строить башню."), false);

        for (int h = 0; h < 10; h++) {
            for (int dx = 0; dx < 5; dx++) {
                for (int dz = 0; dz < 5; dz++) {
                    if (dx == 0 || dx == 4 || dz == 0 || dz == 4) {
                        set(level, x + dx, y + h, z + dz, Blocks.STONE_BRICKS);
                    }
                }
            }
        }

        active = false;
        source.sendSuccess(() ->
            Component.literal(agentName + ": башня готова."), false);
        return 1;
    }

    private static void set(ServerLevel level, int x, int y, int z, net.minecraft.world.level.block.Block block) {
        level.setBlockAndUpdate(
            new net.minecraft.core.BlockPos(x, y, z),
            block.defaultBlockState()
        );
    }
}
