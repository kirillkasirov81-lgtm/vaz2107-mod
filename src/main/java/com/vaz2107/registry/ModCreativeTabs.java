package com.vaz2107.registry;

import com.vaz2107.Vaz2107Mod;
import com.vaz2107.item.FuelCanisterItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Vaz2107Mod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> VAZ_TAB =
            CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.vaz2107.main"))
                    .icon(() -> new ItemStack(ModItems.VAZ_2107_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.VAZ_2107_ITEM.get());
                        output.accept(ModItems.VAZ_2107_AUTO_ITEM.get());
                        output.accept(ModItems.FUEL_TANK_ITEM.get());

                        // Empty 20L canister & full 20L canister
                        output.accept(ModItems.FUEL_CANISTER.get());
                        ItemStack fullCan = new ItemStack(ModItems.FUEL_CANISTER.get());
                        FuelCanisterItem.setFuel(fullCan, FuelCanisterItem.MAX_FUEL);
                        output.accept(fullCan);

                        // Repair & Jack Tools
                        output.accept(ModItems.WRENCH.get());
                        output.accept(ModItems.WELDING_TORCH.get());
                        output.accept(ModItems.CAR_JACK.get());
                        output.accept(ModItems.REPAIR_KIT.get());

                        // Summer Street Wheels
                        output.accept(ModItems.WHEEL_SUMMER_VOSSEN.get());
                        output.accept(ModItems.WHEEL_SUMMER_BBS_GOLD.get());
                        output.accept(ModItems.WHEEL_SUMMER_SSR_WHITE.get());
                        output.accept(ModItems.WHEEL_SUMMER_CHROME_DISH.get());

                        // Winter Street Wheels
                        output.accept(ModItems.WHEEL_WINTER_VOSSEN.get());
                        output.accept(ModItems.WHEEL_WINTER_BBS_GOLD.get());
                        output.accept(ModItems.WHEEL_WINTER_SSR_WHITE.get());
                        output.accept(ModItems.WHEEL_WINTER_CHROME_DISH.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
