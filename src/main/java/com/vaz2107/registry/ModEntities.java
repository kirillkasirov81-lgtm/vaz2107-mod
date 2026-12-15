package com.vaz2107.registry;

import com.vaz2107.Vaz2107Mod;
import com.vaz2107.entity.Vaz2107Entity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Vaz2107Mod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<Vaz2107Entity>> VAZ_2107 =
            ENTITY_TYPES.register("vaz_2107", () -> EntityType.Builder
                    .of(Vaz2107Entity::new, MobCategory.MISC)
                    .sized(2.5f, 2.15f)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build("vaz_2107"));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
