package io.github.kirill98388rgb.lota;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** /cherep призывает череп, /cherep remove убирает своего. Доступно всем, читы не нужны. */
final class CherepCommand {
    private CherepCommand() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cherep")
                .executes(context -> summon(context.getSource()))
                .then(Commands.literal("remove")
                        .executes(context -> remove(context.getSource()))));
    }

    private static int summon(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = player.serverLevel();
        CherepEntity cherep = LotaMod.CHEREP.get().create(level);
        if (cherep == null) {
            return 0;
        }
        dismiss(source.getServer(), player.getUUID()); // прежний череп этого игрока улетает

        // в 1 блоке по взгляду и чуть правее центра экрана
        double yaw = Math.toRadians(player.getYRot());
        Vec3 right = new Vec3(-Math.cos(yaw), 0.0D, -Math.sin(yaw));
        Vec3 spot = player.getEyePosition()
                .add(player.getLookAngle())
                .add(right.scale(0.45D))
                .add(0.0D, -0.05D - cherep.getBbHeight() / 2.0D, 0.0D);
        cherep.moveTo(spot.x, spot.y, spot.z, 0.0F, 0.0F);
        // не даём появиться внутри блока, например если игрок смотрит в пол
        for (int step = 1; step <= 6 && !level.noCollision(cherep); step++) {
            cherep.setPos(spot.x, spot.y + 0.25D * step, spot.z);
        }
        cherep.facePoint(player.getX(), player.getZ());
        cherep.setSummonerId(player.getUUID());
        cherep.setState(CherepEntity.SPAWNING);
        level.addFreshEntity(cherep);
        source.sendSuccess(() -> Component.translatable("commands.lota.cherep.summoned"), false);
        return 1;
    }

    private static int remove(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        int count = dismiss(source.getServer(), player.getUUID());
        if (count == 0) {
            source.sendFailure(Component.translatable("commands.lota.cherep.none"));
        } else {
            source.sendSuccess(() -> Component.translatable("commands.lota.cherep.removed"), false);
        }
        return count;
    }

    private static int dismiss(MinecraftServer server, UUID summonerId) {
        int count = 0;
        for (ServerLevel level : server.getAllLevels()) {
            for (CherepEntity cherep : level.getEntities(LotaMod.CHEREP.get(),
                    entity -> summonerId.equals(entity.getSummonerId()) && entity.getState() != CherepEntity.LEAVING)) {
                cherep.setState(CherepEntity.LEAVING);
                count++;
            }
        }
        return count;
    }
}
