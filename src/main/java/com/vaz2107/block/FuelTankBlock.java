package com.vaz2107.block;

import com.mojang.serialization.MapCodec;
import com.vaz2107.block.entity.FuelTankBlockEntity;
import com.vaz2107.item.FuelCanisterItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public class FuelTankBlock extends BaseEntityBlock {
    public static final MapCodec<FuelTankBlock> CODEC = simpleCodec(FuelTankBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public FuelTankBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FuelTankBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof FuelTankBlockEntity tank)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (stack.getItem() instanceof FuelCanisterItem) {
            if (!level.isClientSide) {
                float canisterFuel = FuelCanisterItem.getFuel(stack);
                float tankFuel = tank.getFuel();

                if (player.isShiftKeyDown()) {
                    if (canisterFuel <= 0.01f) {
                        player.displayClientMessage(
                                Component.translatable("message.vaz2107.canister_empty").withStyle(ChatFormatting.YELLOW),
                                true
                        );
                        return ItemInteractionResult.SUCCESS;
                    }
                    float space = FuelTankBlockEntity.MAX_FUEL - tankFuel;
                    if (space <= 0.01f) {
                        player.displayClientMessage(
                                Component.translatable("message.vaz2107.tank_full").withStyle(ChatFormatting.YELLOW),
                                true
                        );
                        return ItemInteractionResult.SUCCESS;
                    }
                    float transferred = Math.min(canisterFuel, space);
                    FuelCanisterItem.setFuel(stack, canisterFuel - transferred);
                    tank.setFuel(tankFuel + transferred);
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8f, 1.0f);
                    player.displayClientMessage(
                            Component.translatable("message.vaz2107.tank_status",
                                    String.format(Locale.ROOT, "%.1f", tank.getFuel()),
                                    String.format(Locale.ROOT, "%.0f", FuelTankBlockEntity.MAX_FUEL),
                                    String.format(Locale.ROOT, "%.1f", FuelCanisterItem.getFuel(stack)))
                                    .withStyle(ChatFormatting.GREEN),
                            true
                    );
                    return ItemInteractionResult.SUCCESS;
                }

                if (canisterFuel >= FuelCanisterItem.MAX_FUEL - 0.01f) {
                    player.displayClientMessage(
                            Component.translatable("message.vaz2107.canister_full").withStyle(ChatFormatting.YELLOW),
                            true
                    );
                    return ItemInteractionResult.SUCCESS;
                }
                if (tankFuel <= 0.01f) {
                    player.displayClientMessage(
                            Component.translatable("message.vaz2107.tank_empty").withStyle(ChatFormatting.RED),
                            true
                    );
                    return ItemInteractionResult.SUCCESS;
                }

                float needed = FuelCanisterItem.MAX_FUEL - canisterFuel;
                float taken = Math.min(needed, tankFuel);
                FuelCanisterItem.setFuel(stack, canisterFuel + taken);
                tank.setFuel(tankFuel - taken);

                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.85f, 0.95f);
                player.displayClientMessage(
                        Component.translatable("message.vaz2107.canister_filled",
                                String.format(Locale.ROOT, "%.1f", FuelCanisterItem.getFuel(stack)),
                                String.format(Locale.ROOT, "%.1f", tank.getFuel()))
                                .withStyle(ChatFormatting.GREEN),
                        true
                );
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!level.isClientSide) {
            player.displayClientMessage(
                    Component.translatable("message.vaz2107.tank_inspect",
                            String.format(Locale.ROOT, "%.1f", tank.getFuel()),
                            String.format(Locale.ROOT, "%.0f", FuelTankBlockEntity.MAX_FUEL))
                            .withStyle(ChatFormatting.AQUA),
                    true
            );
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}
