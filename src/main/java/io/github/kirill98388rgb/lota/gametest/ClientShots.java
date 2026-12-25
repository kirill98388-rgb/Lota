package io.github.kirill98388rgb.lota.gametest;

import io.github.kirill98388rgb.lota.CherepEntity;
import io.github.kirill98388rgb.lota.LotaMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Только для проверки на CI: открывает плоский мир, призывает череп и делает скриншоты. */
@Mod.EventBusSubscriber(modid = LotaMod.MOD_ID, value = Dist.CLIENT)
public final class ClientShots {
    private static final boolean ENABLED = Boolean.getBoolean("lota.screenshots");
    private static String lastScreen = "";
    private static boolean worldRequested;
    private static int tick;

    private ClientShots() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        String screen = mc.screen == null ? "-" : mc.screen.getClass().getSimpleName();
        if (!screen.equals(lastScreen)) {
            lastScreen = screen;
            System.out.println("shots: screen " + screen);
        }
        if (mc.level == null || mc.player == null) {
            if (!worldRequested && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
                worldRequested = true;
                createWorld(mc);
            }
            return;
        }
        tick++;
        if (tick == 40) command(mc, "time set noon");
        if (tick == 45) command(mc, "kill @e[type=!player]");
        if (tick == 100) {
            mc.player.setYRot(0.0F);
            mc.player.setXRot(8.0F);
        }
        if (tick == 200) command(mc, "cherep");
        if (tick == 214) shot(mc, "1-spawn");
        if (tick == 224) shot(mc, "2-spawn");
        if (tick == 232) shot(mc, "3-spawn");
        if (tick == 300) {
            report(mc);
            shot(mc, "4-in-game");
        }
        if (tick == 303) mc.options.hideGui = true;
        if (tick == 320) shot(mc, "5-clean");
        if (tick == 325) command(mc, "cherep remove");
        if (tick == 380) {
            report(mc);
            System.out.println("shots: done");
            mc.stop();
        }
    }

    private static void createWorld(Minecraft mc) {
        LevelSettings settings = new LevelSettings("shots", GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
                new GameRules(), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("shots", settings, new WorldOptions(1L, false, false),
                access -> access.registryOrThrow(Registries.WORLD_PRESET)
                        .getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
    }

    private static void command(Minecraft mc, String command) {
        System.out.println("shots: /" + command);
        mc.player.connection.sendCommand(command);
    }

    private static void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(),
                message -> System.out.println("shots: saved " + name));
    }

    private static void report(Minecraft mc) {
        int found = 0;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof CherepEntity cherep) {
                found++;
                System.out.println("shots: cherep at " + cherep.position() + " state " + cherep.getState()
                        + " eye " + mc.player.getEyePosition() + " fps " + mc.getFps());
            }
        }
        System.out.println("shots: cherep count " + found);
    }
}
