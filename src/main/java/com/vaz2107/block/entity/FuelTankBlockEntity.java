package com.vaz2107.block.entity;

import com.vaz2107.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FuelTankBlockEntity extends BlockEntity {
    public static final float MAX_FUEL = 200.0f;
    private float fuel = MAX_FUEL;

    public FuelTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FUEL_TANK.get(), pos, state);
    }

    public float getFuel() {
        return this.fuel;
    }

    public void setFuel(float amount) {
        this.fuel = Mth.clamp(amount, 0.0f, MAX_FUEL);
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("Fuel", this.fuel);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Fuel")) {
            this.fuel = Mth.clamp(tag.getFloat("Fuel"), 0.0f, MAX_FUEL);
        }
    }
}
