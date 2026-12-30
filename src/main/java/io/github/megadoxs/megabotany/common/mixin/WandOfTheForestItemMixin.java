package io.github.megadoxs.megabotany.common.mixin;

import io.github.megadoxs.megabotany.api.block_entity.DimensionalFlowerWandBindable;
import io.github.megadoxs.megabotany.common.MegaBotany;
import io.github.megadoxs.megabotany.common.block.MegaBotanyBlocks;
import io.github.megadoxs.megabotany.common.block.block_entity.ManaRefinerBlockEntity;
import io.github.megadoxs.megabotany.common.sound.MegaBotanySounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.botania.api.block.Bound;
import vazkii.botania.common.block.BotaniaBlocks;
import vazkii.botania.common.helper.ItemNBTHelper;
import vazkii.botania.common.helper.PlayerHelper;
import vazkii.botania.common.item.WandOfTheForestItem;

@Mixin(WandOfTheForestItem.class)
public abstract class WandOfTheForestItemMixin {
    @Unique
    private static final String TAG_DIMENSION_ID = "dimensionId";

    @Inject(method = "tryCompleteBinding", at = @At("HEAD"), cancellable = true, remap = false)
    private static void completeBinding(BlockPos src, ItemStack stack, UseOnContext ctx, CallbackInfoReturnable<Boolean> cir) {
        String dimensionId = ItemNBTHelper.getString(stack, TAG_DIMENSION_ID, "");
        Level level = ctx.getLevel();
        BlockPos dest = ctx.getClickedPos();
        String currentId = level.dimension().location().toString();
        if (dimensionId.isEmpty() || dimensionId.equals(currentId) && dest.equals(src))
            return;

        cir.setReturnValue(true);
        if (level.isClientSide)
            return;

        Level srcLevel = level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(dimensionId)));
        if (srcLevel == null || !(srcLevel.getBlockEntity(src) instanceof DimensionalFlowerWandBindable)) {
            WandOfTheForestItem.setBindingAttempt(stack, Bound.UNBOUND_POS);
        }
        else if (level.getBlockEntity(dest) instanceof DimensionalFlowerWandBindable bindable) {
            bindable.bindTo(ctx.getPlayer(), stack, src, dimensionId, ctx.getClickedFace());
            WandOfTheForestItem.setBindingAttempt(stack, Bound.UNBOUND_POS);
        }
    }

    @Inject(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"), cancellable = true)
    private void useOn(UseOnContext ctx, CallbackInfoReturnable<InteractionResult> cir) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);
        ItemStack stack = ctx.getItemInHand();

        if (state.is(BotaniaBlocks.prism) && ManaRefinerBlockEntity.canManaRefinerExist(level, pos)) {
            if (!level.isClientSide) {
                level.setBlockAndUpdate(pos, MegaBotanyBlocks.TWILIGHT_PRISM.get().defaultBlockState());
                level.playSound(null, pos, MegaBotanySounds.MANA_REFINER_FORMS.get(), SoundSource.BLOCKS, 1F, 1F);
                PlayerHelper.grantCriterion((ServerPlayer) ctx.getPlayer(), new ResourceLocation(MegaBotany.MOD_ID, "alchemist"), "code_triggered");
            }
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
        else if (WandOfTheForestItem.getBindMode(stack) && ctx.getPlayer().isShiftKeyDown() && level.getBlockEntity(pos) instanceof DimensionalFlowerWandBindable) {
            String currentId = level.dimension().location().toString();
            boolean selected = WandOfTheForestItem.getBindingAttempt(stack).filter(pos::equals).isPresent() && currentId.equals(ItemNBTHelper.getString(stack, TAG_DIMENSION_ID, ""));

            WandOfTheForestItem.setBindingAttempt(stack, selected ? Bound.UNBOUND_POS : pos);
            if (!selected) ItemNBTHelper.setString(stack, TAG_DIMENSION_ID, currentId);
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @Inject(method = "setBindingAttempt", at = @At("HEAD"), remap = false)
    private static void setBindingAttempt(ItemStack stack, BlockPos pos, CallbackInfo ci) {
        ItemNBTHelper.setString(stack, TAG_DIMENSION_ID, "");
    }

    @Inject(method = "inventoryTick", at = @At("HEAD"), cancellable = true)
    private void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected, CallbackInfo ci) {
        if (!ItemNBTHelper.getString(stack, TAG_DIMENSION_ID, "").isEmpty())
            ci.cancel();
    }
}