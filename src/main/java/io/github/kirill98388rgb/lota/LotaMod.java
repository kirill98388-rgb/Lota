package io.github.kirill98388rgb.lota;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Главный класс мода: регистрирует крылатый череп и команду /cherep. */
@Mod(LotaMod.MOD_ID)
public class LotaMod {
    public static final String MOD_ID = "lota";

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);

    public static final RegistryObject<EntityType<CherepEntity>> CHEREP = ENTITIES.register("cherep",
            () -> EntityType.Builder.of(CherepEntity::new, MobCategory.MISC)
                    .sized(0.7F, 0.8F)
                    .clientTrackingRange(10)
                    .build(MOD_ID + ":cherep"));

    public LotaMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(modBus);
        modBus.addListener(this::registerAttributes);
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(CHEREP.get(), CherepEntity.createAttributes().build());
    }

    private void registerCommands(RegisterCommandsEvent event) {
        CherepCommand.register(event.getDispatcher());
    }
}
