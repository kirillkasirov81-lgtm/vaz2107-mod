package com.vaz2107.item;

import com.vaz2107.entity.Vaz2107Entity;
import com.vaz2107.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class Vaz2107Item extends Item {
    private final boolean manualTransmission;

    public Vaz2107Item(Properties properties, boolean manualTransmission) {
        super(properties);
        this.manualTransmission = manualTransmission;
    }

    public boolean isManualTransmission() {
        return manualTransmission;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            Vec3 hitPos = context.getClickLocation();
            Vaz2107Entity car = new Vaz2107Entity(ModEntities.VAZ_2107.get(), level);
            car.setManualTransmission(this.manualTransmission);
            car.moveTo(
                    hitPos.x,
                    hitPos.y + 0.05,
                    hitPos.z,
                    context.getHorizontalDirection().toYRot(),
                    0.0f
            );
            level.addFreshEntity(car);
            level.playSound(null, hitPos.x, hitPos.y, hitPos.z,
                    SoundEvents.ANVIL_PLACE, SoundSource.NEUTRAL, 0.7f, 1.1f);

            if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        String key = this.manualTransmission ? "tooltip.vaz2107.car_item_manual" : "tooltip.vaz2107.car_item_auto";
        tooltipComponents.add(Component.translatable(key)
                .withStyle(this.manualTransmission ? ChatFormatting.GOLD : ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
