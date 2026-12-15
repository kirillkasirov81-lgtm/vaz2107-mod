package com.vaz2107.item;

import com.vaz2107.wheel.RimStyle;
import com.vaz2107.wheel.TireType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class WheelItem extends Item {
    private final TireType tireType;
    private final RimStyle rimStyle;

    public WheelItem(Properties properties, TireType tireType, RimStyle rimStyle) {
        super(properties);
        this.tireType = tireType;
        this.rimStyle = rimStyle;
    }

    public TireType getTireType() {
        return tireType;
    }

    public RimStyle getRimStyle() {
        return rimStyle;
    }

    public int getEncodedId() {
        return this.tireType.ordinal() * 4 + this.rimStyle.ordinal() + 1;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable(this.tireType.getTranslationKey())
                .withStyle(this.tireType == TireType.WINTER ? ChatFormatting.AQUA : ChatFormatting.GOLD));
        tooltipComponents.add(Component.translatable(this.rimStyle.getTranslationKey())
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltipComponents.add(Component.translatable("tooltip.vaz2107.wheel_install")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
