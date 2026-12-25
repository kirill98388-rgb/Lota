package io.github.kirill98388rgb.lota.gametest;

import io.github.kirill98388rgb.lota.CherepEntity;
import io.github.kirill98388rgb.lota.LotaMod;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Проверка на настоящем сервере: призыв в нужном месте, анимация, урон, замена и удаление. */
@GameTestHolder(LotaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public class CherepTests {
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void summonAndRemove(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        BlockPos start = helper.absolutePos(new BlockPos(3, 1, 2));
        player.moveTo(start.getX() + 0.5D, start.getY(), start.getZ() + 0.5D, 0.0F, 0.0F); // смотрит на юг (+z)
        Vec3 eye = player.getEyePosition();
        run(player, "cherep");

        CherepEntity[] first = new CherepEntity[1];
        helper.startSequence()
                .thenIdle(2)
                .thenExecute(() -> {
                    first[0] = only(helper, player);
                    Vec3 center = first[0].position().add(0.0D, first[0].getBbHeight() / 2.0D, 0.0D);
                    double forward = center.z - eye.z;
                    double right = eye.x - center.x; // смотрим на юг, значит вправо это -x
                    System.out.println("cherep: forward=" + forward + " right=" + right + " up=" + (center.y - eye.y));
                    if (Math.abs(forward - 1.0D) > 0.05D || Math.abs(right - 0.45D) > 0.05D) {
                        helper.fail("wrong place: forward " + forward + ", right " + right);
                    }
                    if (first[0].getState() != CherepEntity.SPAWNING) {
                        helper.fail("no spawn animation");
                    }
                })
                .thenIdle(45)
                .thenExecute(() -> {
                    if (first[0].getState() != CherepEntity.IDLE) {
                        helper.fail("spawn animation did not finish");
                    }
                    first[0].hurt(level.damageSources().generic(), 4.0F);
                    if (first[0].getHealth() != 16.0F) {
                        helper.fail("damage did not apply, health " + first[0].getHealth());
                    }
                    run(player, "cherep"); // повторный призыв заменяет прежний череп
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    if (!first[0].isRemoved()) {
                        helper.fail("old cherep is still there");
                    }
                    only(helper, player);
                    run(player, "cherep remove");
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    if (!owned(level, player).isEmpty()) {
                        helper.fail("cherep was not removed");
                    }
                })
                .thenSucceed();
    }

    private static void run(FakePlayer player, String command) {
        player.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack(), command);
    }

    private static List<? extends CherepEntity> owned(ServerLevel level, FakePlayer player) {
        return level.getEntities(LotaMod.CHEREP.get(), entity -> player.getUUID().equals(entity.getSummonerId()));
    }

    private static CherepEntity only(GameTestHelper helper, FakePlayer player) {
        List<? extends CherepEntity> found = owned(helper.getLevel(), player);
        if (found.size() != 1) {
            helper.fail("expected one cherep, found " + found.size());
        }
        return found.get(0);
    }
}
