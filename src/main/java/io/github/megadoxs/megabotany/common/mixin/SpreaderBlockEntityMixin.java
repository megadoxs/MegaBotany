package io.github.megadoxs.megabotany.common.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.megadoxs.megabotany.api.PurityHolder;
import io.github.megadoxs.megabotany.api.RedstoneSpreader;
import io.github.megadoxs.megabotany.common.block.flower.functional.ManalinkiumBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.botania.api.mana.BurstProperties;
import vazkii.botania.api.mana.ManaPool;
import vazkii.botania.common.block.block_entity.mana.ManaSpreaderBlockEntity;
import vazkii.botania.common.entity.ManaBurstEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Debug(export = true)
@Mixin(ManaSpreaderBlockEntity.class)
public abstract class SpreaderBlockEntityMixin implements PurityHolder {
    @Unique
    private final Map<BlockPos, Boolean> manalinkiums = new HashMap<>();

    @Unique
    private float purity;

    @Shadow(remap = false)
    private List<ManaBurstEntity.PositionProperties> lastTentativeBurst;

    @Shadow(remap = false)
    private boolean invalidTentativeBurst;

    @Shadow(remap = false)
    public abstract int getCurrentMana();

    @Shadow(remap = false)
    public abstract void receiveMana(int mana);

    @Inject(method = "needsNewBurstSimulation", at = @At(value = "RETURN", ordinal = 3), cancellable = true, remap = false)
    private void needsNewBurstSimulation(CallbackInfoReturnable<Boolean> cir) {
        ManaSpreaderBlockEntity self = (ManaSpreaderBlockEntity) (Object) this;

        for (ManaBurstEntity.PositionProperties props : lastTentativeBurst) {
            if (self.getLevel().getBlockEntity(props.coords()) instanceof ManalinkiumBlockEntity manalinkium) {
                Boolean state = manalinkiums.get(props.coords());
                boolean newState = manalinkium.isValid();
                manalinkiums.put(props.coords(), newState);
                if (state != null && state != newState) {
                    invalidTentativeBurst = false;
                    cir.setReturnValue(true);
                    return;
                }
            }
        }
    }

    @ModifyVariable(method = "tryShootBurst", at = @At(value = "STORE", ordinal = 0), remap = false)
    private boolean tryShootBurst(boolean redstone) {
        ManaSpreaderBlockEntity self = (ManaSpreaderBlockEntity) (Object) this;
        return redstone || (self.getBlockState().getBlock() instanceof RedstoneSpreader redstoneSpreader && redstoneSpreader.isRedstone());
    }

    @Definition(id = "getVariant", method = "Lvazkii/botania/common/block/block_entity/mana/ManaSpreaderBlockEntity;getVariant()Lvazkii/botania/common/block/mana/ManaSpreaderBlock$Variant;")
    @Definition(id = "REDSTONE", field = "Lvazkii/botania/common/block/mana/ManaSpreaderBlock$Variant;REDSTONE:Lvazkii/botania/common/block/mana/ManaSpreaderBlock$Variant;")
    @Definition(id = "self", local = @Local(type = ManaSpreaderBlockEntity.class, argsOnly = true))
    @Expression("self.getVariant() == REDSTONE")
    @ModifyExpressionValue(method = "commonTick", at = @At("MIXINEXTRAS:EXPRESSION"), remap = false)
    private static boolean commonTick(boolean original, Level level, BlockPos worldPosition, BlockState state, ManaSpreaderBlockEntity self) { //does it for both time it is called in commonTick
        return original || (self.getBlockState().getBlock() instanceof RedstoneSpreader redstoneSpreader && redstoneSpreader.isRedstone());
    }

    @ModifyVariable(method = "getBurst", name = "props", at = @At(value = "STORE", ordinal = 0), remap = false)
    private BurstProperties redstoneBurst(BurstProperties value) {
        ManaSpreaderBlockEntity self = (ManaSpreaderBlockEntity) (Object) this;
        if (self.getBlockState().getBlock() instanceof RedstoneSpreader redstoneSpreader && redstoneSpreader.isRedstone())
            value.color = 0xFF0000;
        return value;
    }

    @Unique
    public void updatePurity(int mana, float purity) {
        this.purity = (this.purity * getCurrentMana() + purity * mana) / (getCurrentMana() + mana);
    }

    @Unique
    public float getPurity() {
        return purity;
    }

    @Unique
    public void receiveManaWithPurity(int mana, float purity) {
        updatePurity(mana, purity);
        receiveMana(mana);
    }

    @WrapOperation(method = "commonTick", at = @At(value = "INVOKE", target = "Lvazkii/botania/api/mana/ManaPool;receiveMana(I)V"), remap = false)
    private static void updateSpreaderPurity(ManaPool instance, int i, Operation<Void> original, Level level, BlockPos worldPosition, BlockState state, ManaSpreaderBlockEntity self) {
        original.call(instance, i);
        if (self instanceof PurityHolder spreader && instance instanceof PurityHolder purityPool)
            spreader.updatePurity(i, purityPool.getPurity());
    }

    @Inject(method = "getBurst", at = @At(value = "RETURN", ordinal = 0), remap = false)
    private void getBurst(boolean fake, CallbackInfoReturnable<ManaBurstEntity> cir) {
        if (cir.getReturnValue() instanceof PurityHolder purityHandler) {
            purityHandler.updatePurity(0, purity);
        }
    }

    @Inject(method = "writePacketNBT", at = @At("HEAD"), remap = false)
    public void writePacketNBT(CompoundTag cmp, CallbackInfo ci) {
        cmp.putFloat(TAG_PURITY, purity);
    }

    @Inject(method = "readPacketNBT", at = @At("HEAD"), remap = false)
    public void readPacketNBT(CompoundTag cmp, CallbackInfo ci) {
        purity = cmp.getFloat(TAG_PURITY);
    }
}
