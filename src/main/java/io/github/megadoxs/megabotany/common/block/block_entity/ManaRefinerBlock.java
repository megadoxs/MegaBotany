package io.github.megadoxs.megabotany.common.block.block_entity;

import io.github.megadoxs.megabotany.common.block.MegaBotanyBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vazkii.botania.api.internal.VanillaPacketDispatcher;
import vazkii.botania.common.block.BotaniaWaterloggedBlock;
import vazkii.botania.common.helper.InventoryHelper;

public class ManaRefinerBlock extends BotaniaWaterloggedBlock implements EntityBlock {
    public ManaRefinerBlock(Properties builder) {
        super(builder);
    }

    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof ManaRefinerBlockEntity manaRefiner)) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        boolean mainHandEmpty = player.getMainHandItem().isEmpty();

        if (!manaRefiner.isEmpty() && mainHandEmpty) {
            InventoryHelper.withdrawFromInventory(manaRefiner, player);
            VanillaPacketDispatcher.dispatchTEToNearbyPlayers(manaRefiner);
            return InteractionResult.sidedSuccess(world.isClientSide());
        } else if (!stack.isEmpty()) {
            boolean result = manaRefiner.addItem(player, stack);
            VanillaPacketDispatcher.dispatchTEToNearbyPlayers(manaRefiner);
            if (result) {
                return InteractionResult.sidedSuccess(world.isClientSide());
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!newState.is(state.getBlock())) {
            BlockEntity be = world.getBlockEntity(pos);
            if (be instanceof ManaRefinerBlockEntity manaRefiner) {
                Containers.dropContents(world, pos, manaRefiner.getItemHandler());
                Containers.dropContents(world, pos, manaRefiner.getUpgrades());
            }
            super.onRemove(state, world, pos, newState, isMoving);
        }
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return box(1.6, 1.6, 1.6, 14.4, 14.4, 14.4);
    }

    @NotNull
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new ManaRefinerBlockEntity(pPos, pState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
        return createTickerHelper(pBlockEntityType, MegaBotanyBlockEntities.TWILIGHT_PRISM.get(), ManaRefinerBlockEntity::commonTick);
    }
}
