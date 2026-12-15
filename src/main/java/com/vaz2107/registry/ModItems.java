package com.vaz2107.registry;

import com.vaz2107.Vaz2107Mod;
import com.vaz2107.item.FuelCanisterItem;
import com.vaz2107.item.MechanicToolItem;
import com.vaz2107.item.Vaz2107Item;
import com.vaz2107.item.WheelItem;
import com.vaz2107.wheel.RimStyle;
import com.vaz2107.wheel.TireType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Vaz2107Mod.MOD_ID);

    // Two Variations of VAZ-2107: Manual 5-Speed (МКПП) & Automatic (АКПП)
    public static final DeferredItem<Item> VAZ_2107_ITEM = ITEMS.register("vaz_2107_item",
            () -> new Vaz2107Item(new Item.Properties().stacksTo(1), true));

    public static final DeferredItem<Item> VAZ_2107_AUTO_ITEM = ITEMS.register("vaz_2107_auto_item",
            () -> new Vaz2107Item(new Item.Properties().stacksTo(1), false));

    // Fuel Tank Block & 20L Fuel Canister
    public static final DeferredItem<BlockItem> FUEL_TANK_ITEM = ITEMS.registerSimpleBlockItem(
            "fuel_tank", ModBlocks.FUEL_TANK);

    public static final DeferredItem<Item> FUEL_CANISTER = ITEMS.register("fuel_canister",
            () -> new FuelCanisterItem(new Item.Properties().stacksTo(1)));

    // Garage Tools
    public static final DeferredItem<Item> WRENCH = ITEMS.register("wrench",
            () -> new MechanicToolItem(new Item.Properties().durability(96), "tooltip.vaz2107.wrench"));

    public static final DeferredItem<Item> WELDING_TORCH = ITEMS.register("welding_torch",
            () -> new MechanicToolItem(new Item.Properties().durability(48), "tooltip.vaz2107.welding_torch"));

    public static final DeferredItem<Item> CAR_JACK = ITEMS.register("car_jack",
            () -> new MechanicToolItem(new Item.Properties().durability(48), "tooltip.vaz2107.car_jack"));

    public static final DeferredItem<Item> REPAIR_KIT = ITEMS.register("repair_kit",
            () -> new MechanicToolItem(new Item.Properties().stacksTo(16), "tooltip.vaz2107.repair_kit"));

    // Summer Tires with 4 Street Racing Rim Variations
    public static final DeferredItem<WheelItem> WHEEL_SUMMER_VOSSEN = ITEMS.register("wheel_summer_vossen",
            () -> new WheelItem(new Item.Properties().stacksTo(4), TireType.SUMMER, RimStyle.VOSSEN));
    public static final DeferredItem<WheelItem> WHEEL_SUMMER_BBS_GOLD = ITEMS.register("wheel_summer_bbs_gold",
            () -> new WheelItem(new Item.Properties().stacksTo(4), TireType.SUMMER, RimStyle.BBS_GOLD));
    public static final DeferredItem<WheelItem> WHEEL_SUMMER_SSR_WHITE = ITEMS.register("wheel_summer_ssr_white",
            () -> new WheelItem(new Item.Properties().stacksTo(4), TireType.SUMMER, RimStyle.SSR_WHITE));
    public static final DeferredItem<WheelItem> WHEEL_SUMMER_CHROME_DISH = ITEMS.register("wheel_summer_chrome_dish",
            () -> new WheelItem(new Item.Properties().stacksTo(4), TireType.SUMMER, RimStyle.CHROME_DISH));

    // Winter Studded Tires with 4 Street Racing Rim Variations
    public static final DeferredItem<WheelItem> WHEEL_WINTER_VOSSEN = ITEMS.register("wheel_winter_vossen",
            () -> new WheelItem(new Item.Properties().stacksTo(4), TireType.WINTER, RimStyle.VOSSEN));
    public static final DeferredItem<WheelItem> WHEEL_WINTER_BBS_GOLD = ITEMS.register("wheel_winter_bbs_gold",
            () -> new WheelItem(new Item.Properties().stacksTo(4), TireType.WINTER, RimStyle.BBS_GOLD));
    public static final DeferredItem<WheelItem> WHEEL_WINTER_SSR_WHITE = ITEMS.register("wheel_winter_ssr_white",
            () -> new WheelItem(new Item.Properties().stacksTo(4), TireType.WINTER, RimStyle.SSR_WHITE));
    public static final DeferredItem<WheelItem> WHEEL_WINTER_CHROME_DISH = ITEMS.register("wheel_winter_chrome_dish",
            () -> new WheelItem(new Item.Properties().stacksTo(4), TireType.WINTER, RimStyle.CHROME_DISH));

    public static WheelItem getWheelItemByCode(int code) {
        return switch (code) {
            case 1 -> WHEEL_SUMMER_VOSSEN.get();
            case 2 -> WHEEL_SUMMER_BBS_GOLD.get();
            case 3 -> WHEEL_SUMMER_SSR_WHITE.get();
            case 4 -> WHEEL_SUMMER_CHROME_DISH.get();
            case 5 -> WHEEL_WINTER_VOSSEN.get();
            case 6 -> WHEEL_WINTER_BBS_GOLD.get();
            case 7 -> WHEEL_WINTER_SSR_WHITE.get();
            case 8 -> WHEEL_WINTER_CHROME_DISH.get();
            default -> null;
        };
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
