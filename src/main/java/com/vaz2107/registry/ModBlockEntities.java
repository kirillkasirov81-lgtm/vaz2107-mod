package com.vaz2107.registry;

import com.vaz2107.Vaz2107Mod;
import com.vaz2107.block.entity.FuelTankBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Vaz2107Mod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuelTankBlockEntity>> FUEL_TANK =
            BLOCK_ENTITY_TYPES.register("fuel_tank", () ->
                    BlockEntityType.Builder.of(FuelTankBlockEntity::new, ModBlocks.FUEL_TANK.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITY_TYPES.register(eventBus);
    }
}
