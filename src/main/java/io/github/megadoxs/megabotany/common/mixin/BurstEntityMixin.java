package io.github.megadoxs.megabotany.common.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.megadoxs.megabotany.api.PurityHolder;
import io.github.megadoxs.megabotany.common.block.MegaBotanyFlowerBlocks;
import io.github.megadoxs.megabotany.common.block.flower.functional.ManalinkiumBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.botania.api.internal.VanillaPacketDispatcher;
import vazkii.botania.api.mana.ManaCollisionGhost;
import vazkii.botania.api.mana.ManaReceiver;
import vazkii.botania.common.block.block_entity.mana.ThrottledPacket;
import vazkii.botania.common.entity.ManaBurstEntity;
import vazkii.botania.xplat.XplatAbstractions;

@Mixin(ManaBurstEntity.class)
public abstract class BurstEntityMixin implements PurityHolder {
    @Unique
    private static final EntityDataAccessor<Float> PURITY = SynchedEntityData.defineId(ManaBurstEntity.class, EntityDataSerializers.FLOAT);

    @Shadow
    protected abstract void onHit(HitResult hitResult);

    @Shadow(remap = false)
    protected abstract boolean onReceiverImpact(ManaReceiver receiver);

    @Shadow(remap = false)
    private BlockPos lastCollision;

    @Shadow(remap = false)
    private ManaReceiver collidedTile;

    @Shadow(remap = false)
    private boolean noParticles;

    @Shadow(remap = false)
    @Final
    private static EntityDataAccessor<Integer> MANA;

    //this system allows mana burst to hit special Flowers
    @Inject(method = "tick", at = @At("HEAD"))
    private void tick(CallbackInfo ci) {
        ManaBurstEntity self = (ManaBurstEntity) (Object) this;

        Vec3 currentPosition = self.position();
        BlockPos blockPos = self.blockPosition();

        BlockState blockState = self.level().getBlockState(blockPos);
        VoxelShape voxelShape = blockState.getShape(self.level(), blockPos);


        if (!voxelShape.isEmpty() && voxelShape.bounds().move(blockPos).contains(currentPosition) && self.level().getBlockEntity(blockPos) instanceof ManalinkiumBlockEntity manalinkium && manalinkium.isValid()) {
            HitResult hitResult = new BlockHitResult(currentPosition, self.getDirection(), blockPos, false);
            onHit(hitResult);
        }
    }

    //TODO this can probably be simplified
    @Inject(method = "onHitBlock", at = @At("HEAD"), cancellable = true)
    private void onHitBlock(BlockHitResult hit, CallbackInfo ci) {
        ManaBurstEntity self = (ManaBurstEntity) (Object) this;

        BlockPos collidePos = hit.getBlockPos();
        if (collidePos.equals(lastCollision)) {
            return;
        }

        BlockEntity tile = self.level().getBlockEntity(collidePos);
        BlockState state = self.level().getBlockState(collidePos);

        var ghost = XplatAbstractions.INSTANCE.findManaGhost(self.level(), collidePos, state, tile);
        var ghostBehaviour = ghost != null ? ghost.getGhostBehaviour() : ManaCollisionGhost.Behaviour.RUN_ALL;

        if (ghostBehaviour == ManaCollisionGhost.Behaviour.SKIP_ALL || !state.is(MegaBotanyFlowerBlocks.manalinkium)) {
            return;
        }

        BlockPos sourcePos = self.getBurstSourceBlockPos();
        if (!self.hasLeftSource() && collidePos.equals(sourcePos)) {
            return;
        }

        var receiver = XplatAbstractions.INSTANCE.findManaReceiver(self.level(), collidePos, state, tile, hit.getDirection());
        collidedTile = receiver;

        self.setCollidedAt(collidePos);
        ci.cancel();

        if (!self.isFake() && !noParticles && !self.level().isClientSide) {
            if (receiver != null && receiver.canReceiveManaFromBursts() && onReceiverImpact(receiver)) {
                if (tile instanceof ThrottledPacket throttledPacket) {
                    throttledPacket.markDispatchable();
                } else if (tile != null) {
                    VanillaPacketDispatcher.dispatchTEToNearbyPlayers(tile);
                }
            }
        }

        self.discard();
    }

    //this system allows the mana burst to transfer purity
    @Unique
    public float getPurity() {
        Entity entity = (Entity) (Object) this;
        return entity.getEntityData().get(PURITY);
    }

    @Unique
    public void updatePurity(int mana, float purity) {
        Entity entity = (Entity) (Object) this;
        entity.getEntityData().set(PURITY, purity);
    }

    @Unique
    public void receiveManaWithPurity(int mana, float purity) {
        Entity entity = (Entity) (Object) this;
        updatePurity(mana, purity);
        entity.getEntityData().set(MANA, mana);
    }

    @Inject(method = "defineSynchedData", at = @At("HEAD"), remap = false)
    private void defineSynchedData(CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        entity.getEntityData().define(PURITY, 0F);
    }

    @WrapOperation(method = "onReceiverImpact", at = @At(value = "INVOKE", target = "Lvazkii/botania/api/mana/ManaReceiver;receiveMana(I)V"), remap = false)
    private void onReceiverImpact(ManaReceiver instance, int i, Operation<Void> original) {
        if (instance instanceof PurityHolder purityHandler)
            purityHandler.updatePurity(i, getPurity());
        original.call(instance, i);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"), remap = false)
    private void addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        tag.putFloat(TAG_PURITY, getPurity());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"), remap = false)
    private void readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        updatePurity(0, tag.getFloat(TAG_PURITY));
    }
}
