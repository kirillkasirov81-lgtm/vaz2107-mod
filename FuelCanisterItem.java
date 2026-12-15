package com.vaz2107.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

import java.util.List;
import java.util.Locale;

public class FuelCanisterItem extends Item {
    public static final float MAX_FUEL = 20.0f;

    public FuelCanisterItem(Properties properties) {
        super(properties);
    }

    public static float getFuel(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = data.copyTag();
        return Mth.clamp(tag.getFloat("Fuel"), 0.0f, MAX_FUEL);
    }

    public static void setFuel(ItemStack stack, float fuel) {
        float clamped = Mth.clamp(fuel, 0.0f, MAX_FUEL);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putFloat("Fuel", clamped));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * (getFuel(stack) / MAX_FUEL));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float ratio = getFuel(stack) / MAX_FUEL;
        return ratio > 0.25f ? 0xF59E0B : 0xEF4444;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        float fuel = getFuel(stack);
        tooltipComponents.add(Component.translatable(
                "tooltip.vaz2107.canister_fuel",
                String.format(Locale.ROOT, "%.1f", fuel),
                String.format(Locale.ROOT, "%.0f", MAX_FUEL)
        ).withStyle(fuel > 0.0f ? ChatFormatting.GOLD : ChatFormatting.RED));
        tooltipComponents.add(Component.translatable("tooltip.vaz2107.canister_hint").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
