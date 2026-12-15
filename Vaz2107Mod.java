package com.vaz2107;

import com.mojang.logging.LogUtils;
import com.vaz2107.network.ModNetworking;
import com.vaz2107.registry.ModBlockEntities;
import com.vaz2107.registry.ModBlocks;
import com.vaz2107.registry.ModCreativeTabs;
import com.vaz2107.registry.ModEntities;
import com.vaz2107.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(Vaz2107Mod.MOD_ID)
public class Vaz2107Mod {
    public static final String MOD_ID = "vaz2107";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Vaz2107Mod(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        modEventBus.addListener(ModNetworking::registerPayloads);
        LOGGER.info("VAZ-2107 NeoForge Mod v1.3.0 initialized!");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
