package com.vaz2107.entity;

import com.vaz2107.item.FuelCanisterItem;
import com.vaz2107.item.WheelItem;
import com.vaz2107.network.CarLightPayload;
import com.vaz2107.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public class Vaz2107Entity extends Entity {
    public static final float MAX_HEALTH = 100.0f;
    public static final float MAX_FUEL = 60.0f;
    public static final float FUEL_LITERS_PER_BLOCK = 0.0045f;
    public static final int MAX_PASSENGERS = 4;
    public static final double MAX_LIFT_HEIGHT = 0.75;
    private static final float LIFT_STEP = 0.10f;

    // Default wheels: all 4 Summer tires on Vossen street rims (code 1)
    private static final int DEFAULT_WHEELS_PACKED = (1) | (1 << 8) | (1 << 16) | (1 << 24);

    // Gear constants for Manual Transmission: -1 = R, 0 = N, 1..5 = 1st..5th
    public static final int GEAR_REVERSE = -1;
    public static final int GEAR_NEUTRAL = 0;

    // Wiper modes: 0 = Off, 1 = Manual, 2 = Auto (rain sensor)
    public static final int WIPER_OFF = 0;
    public static final int WIPER_MANUAL = 1;
    public static final int WIPER_AUTO = 2;

    private static final EntityDataAccessor<Float> ENGINE_HEALTH =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BODY_HEALTH =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> FUEL =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> CURRENT_SPEED =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> STEER_ANGLE =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> IS_LIFTED =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> LIFT_PROGRESS =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> WHEEL_CONFIG =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIGHT_STATE =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.INT);

    // New v1.3 synced states: Transmission, Ignition, Gears, Clutch, Wipers & Windshield Rain
    private static final EntityDataAccessor<Boolean> IS_MANUAL =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ENGINE_RUNNING =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CURRENT_GEAR =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CLUTCH_PRESSED =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> GAS_PRESSED =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> WIPER_MODE =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> WIPER_ANGLE =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> GLASS_WETNESS =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> ENGINE_RPM =
            SynchedEntityData.defineId(Vaz2107Entity.class, EntityDataSerializers.INT);

    private float inputForward = 0.0f;
    private float inputSideways = 0.0f;
    private boolean inputBrake = false;
    private boolean inputClutch = false;

    private float speed = 0.0f;
    private float steerAngle = 0.0f;
    private float wheelRotation = 0.0f;
    private int warnCooldown = 0;
    private int stallTicks = 0;
    private double distanceTraveled = 0.0;

    // Wiper sweep animation phase
    private float wiperPhase = 0.0f;
    private boolean wiperActive = false;

    // Jack suspension state
    private double jackBaseY = 0.0;
    private double liftedHoldY = 0.0;
    private boolean hasJackAnchor = false;

    // Client interpolation fields
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYRot;
    private double lerpXRot;

    public Vaz2107Entity(EntityType<? extends Vaz2107Entity> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ENGINE_HEALTH, MAX_HEALTH);
        builder.define(BODY_HEALTH, MAX_HEALTH);
        builder.define(FUEL, MAX_FUEL);
        builder.define(CURRENT_SPEED, 0.0f);
        builder.define(STEER_ANGLE, 0.0f);
        builder.define(IS_LIFTED, false);
        builder.define(LIFT_PROGRESS, 0.0f);
        builder.define(WHEEL_CONFIG, DEFAULT_WHEELS_PACKED);
        builder.define(LIGHT_STATE, 0);

        builder.define(IS_MANUAL, true);
        builder.define(ENGINE_RUNNING, false);
        builder.define(CURRENT_GEAR, GEAR_NEUTRAL);
        builder.define(CLUTCH_PRESSED, false);
        builder.define(GAS_PRESSED, false);
        builder.define(WIPER_MODE, WIPER_AUTO);
        builder.define(WIPER_ANGLE, 0.0f);
        builder.define(GLASS_WETNESS, 0.0f);
        builder.define(ENGINE_RPM, 0);
    }

    @Override
    public float maxUpStep() {
        return getInstalledWheelCount() == 4 ? 1.0f : 0.25f;
    }

    // --- Health, Fuel & Speed Getters/Setters ---
    public float getEngineHealth() {
        return this.entityData.get(ENGINE_HEALTH);
    }

    public void setEngineHealth(float health) {
        this.entityData.set(ENGINE_HEALTH, Mth.clamp(health, 0.0f, MAX_HEALTH));
    }

    public float getBodyHealth() {
        return this.entityData.get(BODY_HEALTH);
    }

    public void setBodyHealth(float health) {
        this.entityData.set(BODY_HEALTH, Mth.clamp(health, 0.0f, MAX_HEALTH));
    }

    public float getFuel() {
        return this.entityData.get(FUEL);
    }

    public void setFuel(float fuel) {
        this.entityData.set(FUEL, Mth.clamp(fuel, 0.0f, MAX_FUEL));
    }

    public float getCurrentSpeed() {
        return this.entityData.get(CURRENT_SPEED);
    }

    public float getSteerAngle() {
        return this.entityData.get(STEER_ANGLE);
    }

    public boolean isLifted() {
        return this.entityData.get(IS_LIFTED);
    }

    public void setLifted(boolean lifted) {
        this.entityData.set(IS_LIFTED, lifted);
    }

    public float getLiftProgress() {
        return this.entityData.get(LIFT_PROGRESS);
    }

    public void setLiftProgress(float progress) {
        this.entityData.set(LIFT_PROGRESS, Mth.clamp(progress, 0.0f, 1.0f));
    }

    public float getWheelRotation() {
        return this.wheelRotation;
    }

    // --- Transmission, Ignition & Wipers Getters/Setters ---
    public boolean isManualTransmission() {
        return this.entityData.get(IS_MANUAL);
    }

    public void setManualTransmission(boolean manual) {
        this.entityData.set(IS_MANUAL, manual);
    }

    public boolean isEngineRunning() {
        return this.entityData.get(ENGINE_RUNNING);
    }

    public void setEngineRunning(boolean running) {
        this.entityData.set(ENGINE_RUNNING, running);
    }

    public int getCurrentGear() {
        return this.entityData.get(CURRENT_GEAR);
    }

    public void setCurrentGear(int gear) {
        this.entityData.set(CURRENT_GEAR, Mth.clamp(gear, -1, 5));
    }

    public boolean isClutchPressed() {
        return this.entityData.get(CLUTCH_PRESSED);
    }

    public boolean isGasPressed() {
        return this.entityData.get(GAS_PRESSED);
    }

    public int getWiperMode() {
        return this.entityData.get(WIPER_MODE);
    }

    public void setWiperMode(int mode) {
        this.entityData.set(WIPER_MODE, Mth.clamp(mode, 0, 2));
    }

    public float getWiperAngle() {
        return this.entityData.get(WIPER_ANGLE);
    }

    public float getGlassWetness() {
        return this.entityData.get(GLASS_WETNESS);
    }

    public void setGlassWetness(float wetness) {
        this.entityData.set(GLASS_WETNESS, Mth.clamp(wetness, 0.0f, 1.0f));
    }

    public int getEngineRpm() {
        return this.entityData.get(ENGINE_RPM);
    }

    public static String formatGearLabel(int gear) {
        return switch (gear) {
            case -1 -> "R";
            case 0 -> "N";
            default -> String.valueOf(gear);
        };
    }

    // --- 4-Wheel Slot System (0=FL, 1=FR, 2=RL, 3=RR) ---
    public int getWheelCode(int slot) {
        int packed = this.entityData.get(WHEEL_CONFIG);
        return (packed >> (slot * 8)) & 0xFF;
    }

    public void setWheelCode(int slot, int code) {
        int packed = this.entityData.get(WHEEL_CONFIG);
        int mask = ~(0xFF << (slot * 8));
        packed = (packed & mask) | ((code & 0xFF) << (slot * 8));
        this.entityData.set(WHEEL_CONFIG, packed);
    }

    public int getInstalledWheelCount() {
        int count = 0;
        for (int i = 0; i < 4; i++) {
            if (getWheelCode(i) > 0) count++;
        }
        return count;
    }

    public int getWinterWheelCount() {
        int count = 0;
        for (int i = 0; i < 4; i++) {
            int code = getWheelCode(i);
            if (code >= 5 && code <= 8) count++;
        }
        return count;
    }

    // --- Lighting System ---
    public int getHeadlightMode() {
        return this.entityData.get(LIGHT_STATE) & 0x03;
    }

    public void setHeadlightMode(int mode) {
        int state = this.entityData.get(LIGHT_STATE);
        state = (state & ~0x03) | (mode & 0x03);
        this.entityData.set(LIGHT_STATE, state);
    }

    public boolean isFogLightsOn() {
        return ((this.entityData.get(LIGHT_STATE) >> 2) & 0x01) == 1;
    }

    public void setFogLightsOn(boolean on) {
        int state = this.entityData.get(LIGHT_STATE);
        state = on ? (state | (1 << 2)) : (state & ~(1 << 2));
        this.entityData.set(LIGHT_STATE, state);
    }

    public int getTurnSignalMode() {
        return (this.entityData.get(LIGHT_STATE) >> 3) & 0x03;
    }

    public void setTurnSignalMode(int mode) {
        int state = this.entityData.get(LIGHT_STATE);
        state = (state & ~(0x03 << 3)) | ((mode & 0x03) << 3);
        this.entityData.set(LIGHT_STATE, state);
    }

    public boolean isBraking() {
        return ((this.entityData.get(LIGHT_STATE) >> 5) & 0x01) == 1;
    }

    private void setBraking(boolean braking) {
        int state = this.entityData.get(LIGHT_STATE);
        state = braking ? (state | (1 << 5)) : (state & ~(1 << 5));
        this.entityData.set(LIGHT_STATE, state);
    }

    // --- Actions: Lights, Ignition, Wipers & Manual Gear Shift ---
    public void handleAction(Player player, byte action) {
        switch (action) {
            case CarLightPayload.ACTION_CYCLE_HEADLIGHTS -> {
                int next = (getHeadlightMode() + 1) % 3;
                setHeadlightMode(next);
                String key = switch (next) {
                    case 1 -> "message.vaz2107.lights_low";
                    case 2 -> "message.vaz2107.lights_high";
                    default -> "message.vaz2107.lights_off";
                };
                this.level().playSound(null, getX(), getY(), getZ(),
                        SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5f, 1.3f);
                player.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.YELLOW), true);
            }
            case CarLightPayload.ACTION_TOGGLE_FOG_LIGHTS -> {
                boolean next = !isFogLightsOn();
                setFogLightsOn(next);
                this.level().playSound(null, getX(), getY(), getZ(),
                        SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5f, 1.2f);
                player.displayClientMessage(
                        Component.translatable(next ? "message.vaz2107.fog_on" : "message.vaz2107.fog_off")
                                .withStyle(ChatFormatting.AQUA),
                        true
                );
            }
            case CarLightPayload.ACTION_TOGGLE_LEFT_SIGNAL -> {
                int next = (getTurnSignalMode() == 1) ? 0 : 1;
                setTurnSignalMode(next);
                player.displayClientMessage(
                        Component.translatable(next == 1 ? "message.vaz2107.signal_left" : "message.vaz2107.signal_off")
                                .withStyle(ChatFormatting.GOLD),
                        true
                );
            }
            case CarLightPayload.ACTION_TOGGLE_RIGHT_SIGNAL -> {
                int next = (getTurnSignalMode() == 2) ? 0 : 2;
                setTurnSignalMode(next);
                player.displayClientMessage(
                        Component.translatable(next == 2 ? "message.vaz2107.signal_right" : "message.vaz2107.signal_off")
                                .withStyle(ChatFormatting.GOLD),
                        true
                );
            }
            case CarLightPayload.ACTION_TOGGLE_HAZARD -> {
                int next = (getTurnSignalMode() == 3) ? 0 : 3;
                setTurnSignalMode(next);
                player.displayClientMessage(
                        Component.translatable(next == 3 ? "message.vaz2107.signal_hazard" : "message.vaz2107.signal_off")
                                .withStyle(ChatFormatting.RED),
                        true
                );
            }
            case CarLightPayload.ACTION_TOGGLE_IGNITION -> toggleIgnition(player);
            case CarLightPayload.ACTION_CYCLE_WIPERS -> {
                int next = (getWiperMode() + 1) % 3;
                setWiperMode(next);
                String key = switch (next) {
                    case WIPER_MANUAL -> "message.vaz2107.wipers_manual";
                    case WIPER_AUTO -> "message.vaz2107.wipers_auto";
                    default -> "message.vaz2107.wipers_off";
                };
                this.level().playSound(null, getX(), getY(), getZ(),
                        SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.55f, 1.4f);
                player.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.AQUA), true);
            }
        }
    }

    private void toggleIgnition(Player player) {
        if (isEngineRunning()) {
            setEngineRunning(false);
            this.level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL, 0.45f, 0.6f);
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.engine_stopped").withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        if (isManualTransmission() && !this.inputClutch) {
            this.level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.DISPENSER_FAIL, SoundSource.NEUTRAL, 0.75f, 0.85f);
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.clutch_required_start").withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        if (getEngineHealth() <= 0.0f) {
            this.level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.DISPENSER_FAIL, SoundSource.NEUTRAL, 0.75f, 0.7f);
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.stalled").withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        if (getFuel() <= 0.0f) {
            this.level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.DISPENSER_FAIL, SoundSource.NEUTRAL, 0.75f, 0.65f);
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.out_of_fuel").withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        // Start engine
        setEngineRunning(true);
        this.stallTicks = 0;
        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.PISTON_EXTEND, SoundSource.NEUTRAL, 0.65f, 1.15f);
        spawnExhaustBurst();
        String msgKey = isManualTransmission() ? "message.vaz2107.engine_started_manual" : "message.vaz2107.engine_started_auto";
        player.displayClientMessage(Component.translatable(msgKey).withStyle(ChatFormatting.GREEN), true);
    }

    private void spawnExhaustBurst() {
        if (this.level() instanceof ServerLevel serverLevel) {
            double rad = Math.toRadians(this.getYRot());
            double sin = Math.sin(rad);
            double cos = Math.cos(rad);
            double exhaustX = this.getX() + sin * 2.45 - cos * 0.65;
            double exhaustY = this.getY() + 0.42;
            double exhaustZ = this.getZ() - cos * 2.45 - sin * 0.65;
            serverLevel.sendParticles(ParticleTypes.SMOKE, exhaustX, exhaustY, exhaustZ, 6, 0.08, 0.05, 0.08, 0.02);
        }
    }

    public void requestGearShift(Player player, int targetGear) {
        if (!isManualTransmission()) {
            return;
        }
        int clamped = Mth.clamp(targetGear, -1, 5);
        int current = getCurrentGear();
        if (clamped == current) {
            return;
        }

        // All shifts on the Manual gearbox (1..5, R, and N) require holding Clutch [C]
        if (!this.inputClutch) {
            this.level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.45f, 1.75f);
            setEngineHealth(getEngineHealth() - 0.5f);
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.clutch_required").withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        setCurrentGear(clamped);
        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.5f, 1.45f);
        player.displayClientMessage(
                Component.translatable("message.vaz2107.gear_shifted", formatGearLabel(clamped))
                        .withStyle(ChatFormatting.GREEN),
                true
        );
    }

    public void setInputs(float forward, float sideways, boolean brake, boolean clutch) {
        this.inputForward = Mth.clamp(forward, -1.0f, 1.0f);
        this.inputSideways = Mth.clamp(sideways, -1.0f, 1.0f);
        this.inputBrake = brake;
        this.inputClutch = clutch;
    }

    public void setClientInputs(float forward, float sideways, boolean brake, boolean clutch) {
        this.inputForward = Mth.clamp(forward, -1.0f, 1.0f);
        this.inputSideways = Mth.clamp(sideways, -1.0f, 1.0f);
        this.inputBrake = brake;
        this.inputClutch = clutch;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return (other.canBeCollidedWith() || other.isPushable()) && !this.isPassengerOfSameVehicle(other);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < MAX_PASSENGERS;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        return first instanceof LivingEntity living ? living : null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        int seatIndex = this.getPassengers().indexOf(passenger);

        double sideOffset;
        double forwardOffset;
        switch (seatIndex) {
            case 0 -> {
                sideOffset = 0.58;
                forwardOffset = 0.22;
            }
            case 1 -> {
                sideOffset = -0.58;
                forwardOffset = 0.22;
            }
            case 2 -> {
                sideOffset = 0.58;
                forwardOffset = -0.82;
            }
            default -> {
                sideOffset = -0.58;
                forwardOffset = -0.82;
            }
        }

        double rad = Math.toRadians(this.getYRot());
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);

        double offsetX = (-sin * forwardOffset) + (cos * sideOffset);
        double offsetZ = (cos * forwardOffset) + (sin * sideOffset);

        // Seat players deep inside the cabin so eyes are right behind the steering wheel & windshield
        callback.accept(passenger,
                this.getX() + offsetX,
                this.getY() - 0.25,
                this.getZ() + offsetZ);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        int seatIndex = this.getPassengers().indexOf(passenger);
        double primarySide = (seatIndex == 0 || seatIndex == 2) ? 1.75 : -1.75;
        double forwardOffset = (seatIndex == 0 || seatIndex == 1) ? 0.35 : -0.75;
        double rad = Math.toRadians(this.getYRot());
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);

        for (double side : new double[]{primarySide, -primarySide}) {
            double tx = this.getX() + (-sin * forwardOffset) + (cos * side);
            double ty = this.getY() + 0.1;
            double tz = this.getZ() + (cos * forwardOffset) + (sin * side);
            Vec3 candidate = new Vec3(tx, ty, tz);
            if (this.level().noCollision(passenger, passenger.getBoundingBox()
                    .move(tx - passenger.getX(), ty - passenger.getY(), tz - passenger.getZ()))) {
                return candidate;
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    private int resolveClickedWheelSlot(Vec3 localHitOffset) {
        double rad = Math.toRadians(this.getYRot());
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);

        double localForward = -localHitOffset.x * sin + localHitOffset.z * cos;
        double localLeft = localHitOffset.x * cos + localHitOffset.z * sin;

        if (localForward >= 0.0) {
            return localLeft >= 0.0 ? 0 : 1;
        } else {
            return localLeft >= 0.0 ? 2 : 3;
        }
    }

    @Override
    public InteractionResult interactAt(Player player, Vec3 vec, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // 1. Fuel Canister (20L)
        if (stack.getItem() instanceof FuelCanisterItem) {
            if (!this.level().isClientSide) {
                refuelFromCanister(player, stack);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // 2. Wheel Item
        if (stack.getItem() instanceof WheelItem wheelItem) {
            if (!this.level().isClientSide) {
                installWheel(player, stack, wheelItem, resolveClickedWheelSlot(vec));
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // 3. Wrench
        if (stack.is(ModItems.WRENCH.get())) {
            if (!this.level().isClientSide) {
                if (player.isShiftKeyDown()) {
                    if (isLifted()) {
                        removeWheel(player, hand, stack, resolveClickedWheelSlot(vec));
                    } else {
                        sendDiagnostics(player);
                    }
                } else {
                    float amount = isLifted() ? 30.0f : 20.0f;
                    repairEngine(player, hand, stack, amount);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // 4. Welding Torch
        if (stack.is(ModItems.WELDING_TORCH.get())) {
            if (!this.level().isClientSide) {
                float amount = isLifted() ? 35.0f : 25.0f;
                repairBody(player, hand, stack, amount);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // 5. Car Jack
        if (stack.is(ModItems.CAR_JACK.get())) {
            if (!this.level().isClientSide) {
                toggleCarJack(player, hand, stack);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // 6. Repair Kit
        if (stack.is(ModItems.REPAIR_KIT.get())) {
            if (!this.level().isClientSide) {
                useRepairKit(player, stack);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // 7. Default interaction: enter vehicle (up to 4 players)
        if (!player.isSecondaryUseActive()) {
            if (!this.level().isClientSide) {
                if (this.getPassengers().size() >= MAX_PASSENGERS) {
                    player.displayClientMessage(
                            Component.translatable("message.vaz2107.full_seats", MAX_PASSENGERS)
                                    .withStyle(ChatFormatting.YELLOW),
                            true
                    );
                    return InteractionResult.CONSUME;
                }
                boolean entered = player.startRiding(this);
                if (entered && this.getControllingPassenger() == player && !isEngineRunning()) {
                    String hintKey = isManualTransmission()
                            ? "message.vaz2107.hint_ignition_manual"
                            : "message.vaz2107.hint_ignition_auto";
                    player.displayClientMessage(
                            Component.translatable(hintKey).withStyle(ChatFormatting.AQUA),
                            true
                    );
                }
                return entered ? InteractionResult.CONSUME : InteractionResult.PASS;
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        return interactAt(player, Vec3.ZERO, hand);
    }

    private void refuelFromCanister(Player player, ItemStack canister) {
        float canisterFuel = FuelCanisterItem.getFuel(canister);
        if (canisterFuel <= 0.01f) {
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.canister_empty").withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }
        float currentFuel = getFuel();
        float needed = MAX_FUEL - currentFuel;
        if (needed <= 0.01f) {
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.car_fuel_full").withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        float poured = Math.min(canisterFuel, needed);
        setFuel(currentFuel + poured);
        FuelCanisterItem.setFuel(canister, canisterFuel - poured);

        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.85f, 1.05f);
        spawnRepairParticles(ParticleTypes.SPLASH, 10);
        player.displayClientMessage(
                Component.translatable("message.vaz2107.refueled",
                        String.format(Locale.ROOT, "%.1f", getFuel()),
                        String.format(Locale.ROOT, "%.0f", MAX_FUEL),
                        String.format(Locale.ROOT, "%.1f", FuelCanisterItem.getFuel(canister)))
                        .withStyle(ChatFormatting.GREEN),
                true
        );
    }

    private void removeWheel(Player player, InteractionHand hand, ItemStack wrench, int preferredSlot) {
        int targetSlot = -1;
        if (getWheelCode(preferredSlot) > 0) {
            targetSlot = preferredSlot;
        } else {
            for (int i = 0; i < 4; i++) {
                if (getWheelCode(i) > 0) {
                    targetSlot = i;
                    break;
                }
            }
        }

        if (targetSlot == -1) {
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.no_wheels_left").withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        int code = getWheelCode(targetSlot);
        setWheelCode(targetSlot, 0);
        wrench.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));

        WheelItem wheelItem = ModItems.getWheelItemByCode(code);
        if (wheelItem != null) {
            ItemStack wheelStack = new ItemStack(wheelItem);
            if (!player.getInventory().add(wheelStack)) {
                this.spawnAtLocation(wheelStack);
            }
        }

        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.6f, 1.6f);
        player.displayClientMessage(
                Component.translatable("message.vaz2107.wheel_removed",
                        getWheelSlotName(targetSlot), getInstalledWheelCount())
                        .withStyle(ChatFormatting.GOLD),
                true
        );
    }

    private void installWheel(Player player, ItemStack stack, WheelItem wheelItem, int preferredSlot) {
        int targetSlot = -1;
        if (getWheelCode(preferredSlot) == 0) {
            targetSlot = preferredSlot;
        } else {
            for (int i = 0; i < 4; i++) {
                if (getWheelCode(i) == 0) {
                    targetSlot = i;
                    break;
                }
            }
        }

        if (targetSlot == -1) {
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.all_wheels_installed").withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        setWheelCode(targetSlot, wheelItem.getEncodedId());
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.6f, 1.25f);
        spawnRepairParticles(ParticleTypes.HAPPY_VILLAGER, 6);
        player.displayClientMessage(
                Component.translatable("message.vaz2107.wheel_installed",
                        getWheelSlotName(targetSlot), getInstalledWheelCount())
                        .withStyle(ChatFormatting.GREEN),
                true
        );
    }

    private Component getWheelSlotName(int slot) {
        return Component.translatable("wheel_slot.vaz2107." + slot);
    }

    private void sendDiagnostics(Player player) {
        int eng = Math.round(getEngineHealth());
        int body = Math.round(getBodyHealth());
        String fuelStr = String.format(Locale.ROOT, "%.1f", getFuel());
        String boxLabel = isManualTransmission() ? "МКПП" : "АКПП";
        player.displayClientMessage(
                Component.translatable("message.vaz2107.diagnostics",
                        boxLabel, fuelStr, eng, body, getInstalledWheelCount(), getWinterWheelCount())
                        .withStyle(ChatFormatting.AQUA),
                true
        );
    }

    private void repairEngine(Player player, InteractionHand hand, ItemStack stack, float amount) {
        if (getEngineHealth() >= MAX_HEALTH) {
            player.displayClientMessage(Component.translatable("message.vaz2107.engine_full").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        setEngineHealth(getEngineHealth() + amount);
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.5f, 1.4f);
        spawnRepairParticles(ParticleTypes.HAPPY_VILLAGER, 8);
        String msgKey = isLifted() ? "message.vaz2107.repaired_engine_jack" : "message.vaz2107.repaired_engine";
        player.displayClientMessage(
                Component.translatable(msgKey, Math.round(getEngineHealth())).withStyle(ChatFormatting.GREEN),
                true
        );
    }

    private void repairBody(Player player, InteractionHand hand, ItemStack stack, float amount) {
        if (getBodyHealth() >= MAX_HEALTH) {
            player.displayClientMessage(Component.translatable("message.vaz2107.body_full").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        setBodyHealth(getBodyHealth() + amount);
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.9f, 1.2f);
        spawnRepairParticles(ParticleTypes.FLAME, 12);
        spawnRepairParticles(ParticleTypes.LAVA, 5);
        String msgKey = isLifted() ? "message.vaz2107.repaired_body_jack" : "message.vaz2107.repaired_body";
        player.displayClientMessage(
                Component.translatable(msgKey, Math.round(getBodyHealth())).withStyle(ChatFormatting.GREEN),
                true
        );
    }

    private void toggleCarJack(Player player, InteractionHand hand, ItemStack stack) {
        if (!isLifted()) {
            if (Math.abs(this.speed) > 0.08f) {
                player.displayClientMessage(
                        Component.translatable("message.vaz2107.jack_stop_first").withStyle(ChatFormatting.RED),
                        true
                );
                return;
            }

            if (player.isShiftKeyDown()) {
                this.setPos(this.getX(), this.getY() + 0.35, this.getZ());
            }

            this.speed = 0.0f;
            this.setDeltaMovement(Vec3.ZERO);
            this.jackBaseY = this.getY();
            this.liftedHoldY = this.getY();
            this.hasJackAnchor = true;
            setLifted(true);
            this.setNoGravity(true);

            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            this.level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.8f, 0.85f);
            spawnRepairParticles(ParticleTypes.CLOUD, 8);
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.jack_raised").withStyle(ChatFormatting.GREEN),
                    true
            );
        } else {
            setLifted(false);
            this.level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 0.8f, 0.85f);
            spawnRepairParticles(ParticleTypes.CLOUD, 6);
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.jack_lowered").withStyle(ChatFormatting.AQUA),
                    true
            );
        }
    }

    private void useRepairKit(Player player, ItemStack stack) {
        if (getEngineHealth() >= MAX_HEALTH && getBodyHealth() >= MAX_HEALTH) {
            player.displayClientMessage(Component.translatable("message.vaz2107.already_perfect").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        float amount = isLifted() ? 100.0f : 60.0f;
        setEngineHealth(getEngineHealth() + amount);
        setBodyHealth(getBodyHealth() + amount);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.2f);
        spawnRepairParticles(ParticleTypes.HAPPY_VILLAGER, 16);
        player.displayClientMessage(
                Component.translatable("message.vaz2107.kit_used",
                        Math.round(getEngineHealth()), Math.round(getBodyHealth())).withStyle(ChatFormatting.GREEN),
                true
        );
    }

    private void spawnRepairParticles(SimpleParticleType particle, int count) {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(particle,
                    this.getX(), this.getY() + 1.1, this.getZ(),
                    count, 0.9, 0.5, 0.9, 0.05);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide || this.isRemoved()) {
            return true;
        }
        if (this.isInvulnerableTo(source)) {
            return false;
        }

        Entity attacker = source.getEntity();
        if (attacker instanceof Player player && player.isShiftKeyDown()) {
            if (player.getAbilities().instabuild) {
                this.discard();
                return true;
            }
            ItemStack drop = new ItemStack(isManualTransmission()
                    ? ModItems.VAZ_2107_ITEM.get()
                    : ModItems.VAZ_2107_AUTO_ITEM.get());
            this.spawnAtLocation(drop);
            this.level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.ITEM_BREAK, SoundSource.NEUTRAL, 0.8f, 0.9f);
            this.discard();
            return true;
        }

        float bodyDmg = amount * 3.5f;
        float engDmg = amount * 2.0f;
        setBodyHealth(getBodyHealth() - bodyDmg);
        setEngineHealth(getEngineHealth() - engDmg);
        if (getEngineHealth() <= 0.0f) {
            setEngineRunning(false);
        }
        this.level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.IRON_GOLEM_DAMAGE, SoundSource.NEUTRAL, 0.7f, 1.1f);
        this.markHurt();
        return true;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide) {
            tickClient();
        } else {
            tickServer();
        }
    }

    private void tickClient() {
        if (this.isControlledByLocalInstance()) {
            this.lerpSteps = 0;
            this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());

            // Drive locally on the controlling client so ServerboundMoveVehiclePacket sends the NEW position!
            float currentSpeed = getCurrentSpeed();
            if (!isLifted() && getLiftProgress() <= 0.0f) {
                if (Math.abs(currentSpeed) > 0.01f && Math.abs(this.inputSideways) > 0.05f) {
                    float dirSign = currentSpeed >= 0.0f ? 1.0f : -1.0f;
                    float turnRate = 3.2f * Math.min(1.0f, Math.abs(currentSpeed) * 4.0f);
                    this.setYRot(this.getYRot() - this.inputSideways * turnRate * dirSign);
                    this.yRotO = this.getYRot();
                }

                double rad = Math.toRadians(this.getYRot());
                double vx = -Math.sin(rad) * currentSpeed;
                double vz = Math.cos(rad) * currentSpeed;
                double vy = this.onGround() ? -0.04 : Math.max(this.getDeltaMovement().y - 0.08, -1.2);
                this.setDeltaMovement(vx, vy, vz);
                this.move(MoverType.SELF, this.getDeltaMovement());
            }

            this.wheelRotation += currentSpeed * 2.0f;
            spawnClientEffects(currentSpeed);
            return;
        }

        if (this.lerpSteps > 0) {
            double x = this.getX() + (this.lerpX - this.getX()) / (double) this.lerpSteps;
            double y = this.getY() + (this.lerpY - this.getY()) / (double) this.lerpSteps;
            double z = this.getZ() + (this.lerpZ - this.getZ()) / (double) this.lerpSteps;
            double yawDiff = Mth.wrapDegrees(this.lerpYRot - (double) this.getYRot());
            this.setYRot(this.getYRot() + (float) yawDiff / (float) this.lerpSteps);
            this.setXRot(this.getXRot() + (float) (this.lerpXRot - (double) this.getXRot()) / (float) this.lerpSteps);
            --this.lerpSteps;
            this.setPos(x, y, z);
            this.setRot(this.getYRot(), this.getXRot());
        }

        float currentSpeed = getCurrentSpeed();
        this.wheelRotation += currentSpeed * 2.0f;

        spawnClientEffects(currentSpeed);
    }

    private void spawnClientEffects(float currentSpeed) {
        double rad = Math.toRadians(this.getYRot());
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);

        double hoodX = this.getX() - sin * 1.85;
        double hoodY = this.getY() + 1.30;
        double hoodZ = this.getZ() + cos * 1.85;

        float engineHp = getEngineHealth();
        if (engineHp < 50.0f && this.tickCount % 5 == 0) {
            this.level().addParticle(ParticleTypes.SMOKE,
                    hoodX + (this.random.nextDouble() - 0.5) * 0.5,
                    hoodY,
                    hoodZ + (this.random.nextDouble() - 0.5) * 0.5,
                    0.0, 0.05, 0.0);
        }
        if (engineHp < 20.0f && this.tickCount % 4 == 0) {
            this.level().addParticle(ParticleTypes.LARGE_SMOKE,
                    hoodX, hoodY + 0.1, hoodZ, 0.0, 0.08, 0.0);
            if (this.random.nextFloat() < 0.25f) {
                this.level().addParticle(ParticleTypes.FLAME,
                        hoodX + (this.random.nextDouble() - 0.5) * 0.4,
                        hoodY,
                        hoodZ + (this.random.nextDouble() - 0.5) * 0.4,
                        0.0, 0.03, 0.0);
            }
        }

        // Exhaust smoke at rear bumper whenever engine is running (even at idle!)
        if (isEngineRunning()) {
            int interval = Math.abs(currentSpeed) > 0.05f ? 3 : 10;
            if (this.tickCount % interval == 0) {
                double exhaustX = this.getX() + sin * 2.45 - cos * 0.65;
                double exhaustY = this.getY() + 0.42;
                double exhaustZ = this.getZ() - cos * 2.45 - sin * 0.65;
                this.level().addParticle(ParticleTypes.SMOKE,
                        exhaustX, exhaustY, exhaustZ, 0.0, 0.02, 0.0);
            }
        }
    }

    private boolean isColdOrSlipperySurface() {
        BlockPos below = BlockPos.containing(this.getX(), this.getY() - 0.2, this.getZ());
        BlockState state = this.level().getBlockState(below);
        BlockState atFeet = this.level().getBlockState(this.blockPosition());
        return state.is(BlockTags.ICE)
                || state.is(BlockTags.SNOW)
                || atFeet.is(Blocks.SNOW)
                || this.level().isRainingAt(this.blockPosition());
    }

    private void updateRainAndWipers() {
        float wetness = getGlassWetness();
        BlockPos windshieldPos = BlockPos.containing(this.getX(), this.getY() + 1.4, this.getZ());
        boolean inRain = this.level().isRainingAt(windshieldPos);
        boolean splashingWater = this.isInWater() && Math.abs(this.speed) > 0.12f;

        if (inRain) {
            wetness = Math.min(1.0f, wetness + 0.0085f);
        } else if (splashingWater) {
            wetness = Math.min(1.0f, wetness + 0.015f);
        } else {
            // Natural slow drying when rain stops
            wetness = Math.max(0.0f, wetness - 0.0008f);
        }

        int mode = getWiperMode();
        if (mode == WIPER_MANUAL) {
            this.wiperActive = true;
        } else if (mode == WIPER_AUTO) {
            if (wetness > 0.08f) {
                this.wiperActive = true;
            } else if (wetness <= 0.01f && this.wiperPhase < 0.08f) {
                this.wiperActive = false;
            }
        } else {
            // WIPER_OFF: finish returning smoothly to parked position
            if (this.wiperPhase < 0.08f) {
                this.wiperActive = false;
            }
        }

        if (this.wiperActive) {
            this.wiperPhase += 0.14f;
            if (this.wiperPhase >= (float) (Math.PI * 2.0)) {
                this.wiperPhase -= (float) (Math.PI * 2.0);
                // Soft rubber wiper swish sound at end of sweep
                if (wetness > 0.02f) {
                    this.level().playSound(null, getX(), getY() + 1.2, getZ(),
                            SoundEvents.WOOL_STEP, SoundSource.NEUTRAL, 0.25f, 1.6f);
                }
            }
            float angle = (float) ((1.0 - Math.cos(this.wiperPhase)) * 0.5);
            this.entityData.set(WIPER_ANGLE, angle);

            // Wiper blades physically clear raindrops across their sweep!
            if (angle > 0.15f) {
                wetness = Math.max(0.0f, wetness - 0.045f);
            }
        } else {
            this.wiperPhase = 0.0f;
            this.entityData.set(WIPER_ANGLE, 0.0f);
        }

        setGlassWetness(wetness);
    }

    private void tickServer() {
        LivingEntity driver = getControllingPassenger();
        if (driver == null) {
            this.inputForward = 0.0f;
            this.inputSideways = 0.0f;
            this.inputBrake = false;
            this.inputClutch = false;
        }

        this.entityData.set(CLUTCH_PRESSED, this.inputClutch);
        this.entityData.set(GAS_PRESSED, this.inputForward > 0.05f);

        if (this.warnCooldown > 0) {
            this.warnCooldown--;
        }

        // Rain accumulation & Windshield Wipers (Manual / Auto)
        updateRainAndWipers();

        // Turn signal relay click sound every 16 ticks while blinking
        int signalMode = getTurnSignalMode();
        if (signalMode > 0 && this.tickCount % 16 == 0) {
            float pitch = (this.tickCount % 32 == 0) ? 1.55f : 1.25f;
            this.level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.NEUTRAL, 0.14f, pitch);
        }

        // Brake lights state
        boolean brakingNow = this.inputBrake || (this.inputForward < -0.05f && (isManualTransmission() || this.speed > 0.04f));
        setBraking(brakingNow);

        // Visual front wheel steering angle
        float targetSteer = -this.inputSideways * 0.45f;
        this.steerAngle = Mth.lerp(0.25f, this.steerAngle, targetSteer);

        // Auto-shutoff engine if out of fuel or engine broken
        if (isEngineRunning() && (getFuel() <= 0.0f || getEngineHealth() <= 0.0f)) {
            setEngineRunning(false);
        }

        // Handle Car Jack lift / hold / lower states
        float progress = getLiftProgress();
        if (isLifted()) {
            this.setNoGravity(true);
            this.resetFallDistance();
            this.speed = 0.0f;

            if (!this.hasJackAnchor) {
                this.jackBaseY = this.getY() - (progress * MAX_LIFT_HEIGHT);
                this.liftedHoldY = this.getY();
                this.hasJackAnchor = true;
            }

            if (progress < 1.0f) {
                float nextProgress = Math.min(1.0f, progress + LIFT_STEP);
                double targetY = this.jackBaseY + nextProgress * MAX_LIFT_HEIGHT;
                double dy = targetY - this.getY();
                this.setDeltaMovement(0.0, dy, 0.0);
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.liftedHoldY = this.getY();
                float actualProgress = (float) Mth.clamp((this.getY() - this.jackBaseY) / MAX_LIFT_HEIGHT, 0.0, 1.0);
                if (this.verticalCollision) {
                    setLiftProgress(Math.max(actualProgress, 0.25f));
                } else {
                    setLiftProgress(nextProgress);
                }
            } else {
                this.setPos(this.getX(), this.liftedHoldY, this.getZ());
                this.setDeltaMovement(Vec3.ZERO);
            }

            float wheelSpinSpeed = 0.0f;
            if (isEngineRunning() && getFuel() > 0.0f && Math.abs(this.inputForward) > 0.1f && !this.inputBrake) {
                boolean engaged = !isManualTransmission() || (getCurrentGear() != GEAR_NEUTRAL && !this.inputClutch);
                if (engaged) {
                    float dir = (isManualTransmission() && getCurrentGear() == GEAR_REVERSE) ? -1.0f : 1.0f;
                    wheelSpinSpeed = Math.max(0.0f, this.inputForward) * 0.28f * dir;
                    setFuel(getFuel() - 0.002f);
                }
                if (driver instanceof Player player && this.warnCooldown == 0) {
                    player.displayClientMessage(
                            Component.translatable("message.vaz2107.on_jack_cant_drive").withStyle(ChatFormatting.YELLOW),
                            true
                    );
                    this.warnCooldown = 40;
                }
            }

            this.entityData.set(CURRENT_SPEED, wheelSpinSpeed);
            this.entityData.set(STEER_ANGLE, this.steerAngle);
            this.entityData.set(ENGINE_RPM, isEngineRunning() ? (this.inputForward > 0.1f ? 3800 : 900) : 0);
            return;
        } else if (progress > 0.0f) {
            this.setNoGravity(true);
            this.resetFallDistance();
            this.speed = 0.0f;

            float nextProgress = Math.max(0.0f, progress - LIFT_STEP);
            double dy = -(progress - nextProgress) * MAX_LIFT_HEIGHT;
            this.setDeltaMovement(0.0, dy, 0.0);
            this.move(MoverType.SELF, this.getDeltaMovement());

            if (this.onGround() || nextProgress <= 0.001f) {
                setLiftProgress(0.0f);
                this.hasJackAnchor = false;
                this.setNoGravity(false);
                this.level().playSound(null, getX(), getY(), getZ(),
                        SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.35f, 1.1f);
            } else {
                setLiftProgress(nextProgress);
            }

            this.entityData.set(CURRENT_SPEED, 0.0f);
            this.entityData.set(STEER_ANGLE, this.steerAngle);
            return;
        }

        // Normal grounded driving state
        this.setNoGravity(false);
        this.hasJackAnchor = false;

        float engineHp = getEngineHealth();
        float bodyHp = getBodyHealth();
        float fuel = getFuel();
        int installedWheels = getInstalledWheelCount();
        boolean engineWorking = engineHp > 0.0f;
        boolean hasFuel = fuel > 0.0f;
        boolean running = isEngineRunning() && engineWorking && hasFuel;

        // Tire grip & speed modifier
        int winterCount = getWinterWheelCount();
        float winterRatio = winterCount / 4.0f;
        boolean slippery = isColdOrSlipperySurface();
        float tireGripMultiplier = slippery
                ? (0.62f + 0.38f * winterRatio)
                : (1.12f - 0.14f * winterRatio);

        int computedRpm = 0;

        if (installedWheels < 4) {
            this.speed *= 0.85f;
            if (running && Math.abs(this.inputForward) > 0.1f && installedWheels > 0) {
                this.speed = Mth.clamp(this.speed + this.inputForward * 0.008f, -0.06f, 0.08f);
            }
            if (driver instanceof Player player && Math.abs(this.inputForward) > 0.1f && this.warnCooldown == 0) {
                player.displayClientMessage(
                        Component.translatable("message.vaz2107.missing_wheels", installedWheels)
                                .withStyle(ChatFormatting.RED),
                        true
                );
                this.warnCooldown = 40;
            }
        } else if (!running) {
            // Engine is switched off, broken, or out of fuel -> coast to a halt
            if (this.inputBrake || (isManualTransmission() && this.inputForward < -0.05f)) {
                this.speed *= 0.80f;
            } else {
                this.speed *= 0.94f;
            }
            if (Math.abs(this.speed) < 0.004f) {
                this.speed = 0.0f;
            }

            if (driver instanceof Player player && Math.abs(this.inputForward) > 0.1f && this.warnCooldown == 0) {
                if (!engineWorking) {
                    player.displayClientMessage(Component.translatable("message.vaz2107.stalled").withStyle(ChatFormatting.RED), true);
                } else if (!hasFuel) {
                    player.displayClientMessage(Component.translatable("message.vaz2107.out_of_fuel").withStyle(ChatFormatting.RED), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.vaz2107.engine_off_warning").withStyle(ChatFormatting.YELLOW), true);
                }
                this.warnCooldown = 40;
            }
        } else {
            // Engine IS running! Consume subtle idle fuel
            setFuel(fuel - 0.00015f);

            float perfFactor = (0.45f + 0.40f * (engineHp / MAX_HEALTH) + 0.15f * (bodyHp / MAX_HEALTH)) * tireGripMultiplier;

            if (isManualTransmission()) {
                // === 5-SPEED + R MANUAL TRANSMISSION WITH CLUTCH [C] & 3 PEDALS ===
                int gear = getCurrentGear();
                boolean brakePedal = this.inputBrake || this.inputForward < -0.05f;
                float gasPedal = Math.max(0.0f, this.inputForward);

                if (brakePedal) {
                    this.speed *= (slippery && winterRatio < 0.5f) ? 0.88f : 0.78f;
                }

                if (this.inputClutch || gear == GEAR_NEUTRAL) {
                    // Clutch depressed OR Neutral gear: engine disconnected from wheels, car coasts!
                    if (!brakePedal) {
                        this.speed *= 0.965f;
                    }
                    computedRpm = gasPedal > 0.05f ? (int) (900 + gasPedal * 4600) : 900;
                    this.stallTicks = 0;
                } else {
                    // Gear is engaged (1..5 or R) and Clutch is released!
                    float gearTopSpeed;
                    float gearAccel;
                    switch (gear) {
                        case GEAR_REVERSE -> {
                            gearTopSpeed = -0.25f * perfFactor;
                            gearAccel = 0.044f * perfFactor;
                        }
                        case 1 -> {
                            gearTopSpeed = 0.22f * perfFactor;
                            gearAccel = 0.050f * perfFactor;
                        }
                        case 2 -> {
                            gearTopSpeed = 0.41f * perfFactor;
                            gearAccel = 0.040f * perfFactor;
                        }
                        case 3 -> {
                            gearTopSpeed = 0.62f * perfFactor;
                            gearAccel = 0.032f * perfFactor;
                        }
                        case 4 -> {
                            gearTopSpeed = 0.84f * perfFactor;
                            gearAccel = 0.025f * perfFactor;
                        }
                        default -> { // 5th gear
                            gearTopSpeed = 1.06f * perfFactor;
                            gearAccel = 0.019f * perfFactor;
                        }
                    }

                    float absSpeed = Math.abs(this.speed);
                    float absTop = Math.abs(gearTopSpeed);
                    float speedRatio = absTop > 0.01f ? (absSpeed / absTop) : 0.0f;
                    computedRpm = (int) Mth.clamp(850 + speedRatio * 4800, 800, 6200);

                    // Stall check: only stall if trying to launch from standstill in a high gear (3..5)
                    boolean tooHighGearFromStop = gear >= 3 && absSpeed < 0.08f && gasPedal > 0.05f;

                    if (tooHighGearFromStop) {
                        this.stallTicks++;
                        if (this.stallTicks > 30) {
                            setEngineRunning(false);
                            this.speed = 0.0f;
                            this.stallTicks = 0;
                            this.level().playSound(null, getX(), getY(), getZ(),
                                    SoundEvents.DISPENSER_FAIL, SoundSource.NEUTRAL, 0.8f, 0.55f);
                            if (driver instanceof Player player) {
                                player.displayClientMessage(
                                        Component.translatable("message.vaz2107.manual_stalled").withStyle(ChatFormatting.RED),
                                        true
                                );
                            }
                        }
                    } else {
                        this.stallTicks = 0;
                        if (gear == GEAR_REVERSE) {
                            if (gasPedal > 0.05f) {
                                // Pressing W (Gas) in R gear moves backward!
                                if (this.speed > 0.03f) {
                                    this.speed *= 0.82f;
                                } else {
                                    this.speed = Math.max(gearTopSpeed, this.speed - gearAccel * gasPedal);
                                }
                            } else if (!brakePedal) {
                                // Gentle idle creep in reverse or rolling drag
                                this.speed *= 0.95f;
                            }
                        } else {
                            // Forward gears 1..5
                            if (gasPedal > 0.05f) {
                                if (this.speed < -0.03f) {
                                    this.speed *= 0.82f;
                                } else if (this.speed <= gearTopSpeed) {
                                    this.speed = Math.min(gearTopSpeed, this.speed + gearAccel * gasPedal);
                                } else {
                                    // Engine braking if downshifted above gear's max speed
                                    this.speed *= 0.93f;
                                }
                            } else if (!brakePedal) {
                                // Engine braking + rolling drag when off gas
                                this.speed *= 0.955f;
                            }
                        }
                    }
                }
            } else {
                // === AUTOMATIC TRANSMISSION (АКПП) ===
                float maxForward = 0.72f * perfFactor;
                float maxReverse = -0.28f * perfFactor;
                float accel = 0.038f * perfFactor;

                if (this.inputBrake) {
                    this.speed *= (slippery && winterRatio < 0.5f) ? 0.88f : 0.78f;
                } else if (this.inputForward > 0.05f) {
                    this.speed = Math.min(maxForward, this.speed + accel * this.inputForward);
                } else if (this.inputForward < -0.05f) {
                    if (this.speed > 0.05f) {
                        this.speed = Math.max(0.0f, this.speed - 0.06f);
                    } else {
                        this.speed = Math.max(maxReverse, this.speed + accel * 0.75f * this.inputForward);
                    }
                } else {
                    this.speed *= 0.94f;
                }

                float ratio = Math.abs(this.speed) / Math.max(0.1f, maxForward);
                computedRpm = (int) Mth.clamp(900 + ratio * 4200, 850, 5600);
            }

            if (this.isInWater()) {
                this.speed *= 0.80f;
            }

            if (Math.abs(this.speed) < 0.004f) {
                this.speed = 0.0f;
            }

            // Steering while moving
            if (Math.abs(this.speed) > 0.015f && Math.abs(this.inputSideways) > 0.05f) {
                float direction = this.speed >= 0.0f ? 1.0f : -1.0f;
                float speedScale = Mth.clamp(Math.abs(this.speed) / 0.18f, 0.35f, 1.0f);
                float gripTurn = slippery ? (0.75f + 0.25f * winterRatio) : 1.0f;
                float turnDelta = -this.inputSideways * 4.2f * direction * speedScale * gripTurn;
                this.setYRot(this.getYRot() + turnDelta);
                for (Entity passenger : this.getPassengers()) {
                    passenger.setYRot(passenger.getYRot() + turnDelta);
                    if (passenger instanceof LivingEntity living) {
                        living.setYHeadRot(living.getYHeadRot() + turnDelta);
                    }
                }
            }

            if (Math.abs(this.speed) > 0.32f && this.tickCount % 200 == 0) {
                setEngineHealth(engineHp - 0.5f);
            }

            // Engine audio scaled by RPM
            if (this.tickCount % 12 == 0) {
                float pitch = 0.55f + (computedRpm / 5500.0f) * 0.85f;
                float vol = Math.abs(this.speed) > 0.05f ? 0.09f : 0.04f;
                this.level().playSound(null, getX(), getY(), getZ(),
                        SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL, vol, pitch);
            }
        }

        // Convert speed + yaw into world velocity and measure distance for fuel consumption
        double prevX = this.getX();
        double prevZ = this.getZ();

        double rad = Math.toRadians(this.getYRot());
        double vx = -Math.sin(rad) * this.speed;
        double vz = Math.cos(rad) * this.speed;
        double vy = this.onGround() ? -0.04 : Math.max(this.getDeltaMovement().y - 0.08, -1.2);

        float preMoveSpeed = Math.abs(this.speed);
        this.setDeltaMovement(vx, vy, vz);
        this.move(MoverType.SELF, this.getDeltaMovement());

        double movedDist = Math.hypot(this.getX() - prevX, this.getZ() - prevZ);
        if (movedDist > 0.001 && getFuel() > 0.0f) {
            this.distanceTraveled += movedDist;
            float burned = (float) (movedDist * FUEL_LITERS_PER_BLOCK);
            setFuel(getFuel() - burned);
        }

        // Crash damage
        if (this.horizontalCollision && preMoveSpeed > 0.34f) {
            float impact = (preMoveSpeed - 0.30f) * 45.0f;
            setBodyHealth(getBodyHealth() - impact);
            setEngineHealth(getEngineHealth() - impact * 0.65f);
            this.speed = 0.0f;
            if (getEngineHealth() <= 0.0f) {
                setEngineRunning(false);
            }
            this.level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.7f, 0.85f);
            if (driver instanceof Player player) {
                player.displayClientMessage(
                        Component.translatable("message.vaz2107.crash",
                                Math.round(getEngineHealth()), Math.round(getBodyHealth()))
                                .withStyle(ChatFormatting.RED),
                        true
                );
            }
        }

        this.entityData.set(CURRENT_SPEED, this.speed);
        this.entityData.set(STEER_ANGLE, this.steerAngle);
        this.entityData.set(ENGINE_RPM, computedRpm);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYRot = yRot;
        this.lerpXRot = xRot;
        this.lerpSteps = 4;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.contains("EngineHealth")) setEngineHealth(compound.getFloat("EngineHealth"));
        if (compound.contains("BodyHealth")) setBodyHealth(compound.getFloat("BodyHealth"));
        if (compound.contains("Fuel")) setFuel(compound.getFloat("Fuel"));
        if (compound.contains("DistanceTraveled")) this.distanceTraveled = compound.getDouble("DistanceTraveled");
        if (compound.contains("WheelConfig")) this.entityData.set(WHEEL_CONFIG, compound.getInt("WheelConfig"));
        if (compound.contains("LightState")) this.entityData.set(LIGHT_STATE, compound.getInt("LightState"));
        if (compound.contains("IsManual")) setManualTransmission(compound.getBoolean("IsManual"));
        if (compound.contains("EngineRunning")) setEngineRunning(compound.getBoolean("EngineRunning"));
        if (compound.contains("CurrentGear")) setCurrentGear(compound.getInt("CurrentGear"));
        if (compound.contains("WiperMode")) setWiperMode(compound.getInt("WiperMode"));
        if (compound.contains("GlassWetness")) setGlassWetness(compound.getFloat("GlassWetness"));
        if (compound.contains("IsLifted")) setLifted(compound.getBoolean("IsLifted"));
        if (compound.contains("LiftProgress")) setLiftProgress(compound.getFloat("LiftProgress"));
        if (compound.contains("JackBaseY")) {
            this.jackBaseY = compound.getDouble("JackBaseY");
            this.hasJackAnchor = true;
        }
        if (compound.contains("LiftedHoldY")) {
            this.liftedHoldY = compound.getDouble("LiftedHoldY");
        }
        if (isLifted() || getLiftProgress() > 0.0f) {
            this.setNoGravity(true);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putFloat("EngineHealth", getEngineHealth());
        compound.putFloat("BodyHealth", getBodyHealth());
        compound.putFloat("Fuel", getFuel());
        compound.putDouble("DistanceTraveled", this.distanceTraveled);
        compound.putInt("WheelConfig", this.entityData.get(WHEEL_CONFIG));
        compound.putInt("LightState", this.entityData.get(LIGHT_STATE));
        compound.putBoolean("IsManual", isManualTransmission());
        compound.putBoolean("EngineRunning", isEngineRunning());
        compound.putInt("CurrentGear", getCurrentGear());
        compound.putInt("WiperMode", getWiperMode());
        compound.putFloat("GlassWetness", getGlassWetness());
        compound.putBoolean("IsLifted", isLifted());
        compound.putFloat("LiftProgress", getLiftProgress());
        if (this.hasJackAnchor) {
            compound.putDouble("JackBaseY", this.jackBaseY);
            compound.putDouble("LiftedHoldY", this.liftedHoldY);
        }
    }
}
