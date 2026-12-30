package io.github.megadoxs.megabotany.common.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.megadoxs.megabotany.api.PurityHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.botania.api.mana.ManaItem;
import vazkii.botania.client.fx.WispParticleData;
import vazkii.botania.common.block.block_entity.mana.ManaPoolBlockEntity;

@Mixin(ManaPoolBlockEntity.class)//TODO a way for the player with redstone to tell the % of purity
public abstract class ManaPoolBlockEntityMixin implements PurityHolder {
    @Unique
    private float purity = 50;

    @Shadow(remap = false)
    public abstract int getCurrentMana();

    @Shadow(remap = false)
    public abstract void receiveMana(int mana);

    @Override
    public float getPurity() {
        return purity;
    }

    @Override
    public void updatePurity(int mana, float purity) {
        this.purity = (this.purity * getCurrentMana() + purity * mana) / (getCurrentMana() + mana);
    }

    @Override
    public void receiveManaWithPurity(int mana, float purity) {
        updatePurity(mana, purity);
        receiveMana(mana);
    }

    @WrapOperation(method = "clientTick", at = @At(value = "INVOKE", target = "Lvazkii/botania/client/fx/WispParticleData;wisp(FFFFF)Lvazkii/botania/client/fx/WispParticleData;"), remap = false)
    private static WispParticleData purityParticles(float size, float r, float g, float b, float maxAgeMul, Operation<WispParticleData> original, Level level, BlockPos worldPosition, BlockState state, ManaPoolBlockEntity self) {
        if (self instanceof PurityHolder purityHandler) {
            float ratio = Mth.clamp(purityHandler.getPurity() / 100f, 0f, 1f);

            if (ratio < 0.5f) {
                float t = ratio * 2f;
                r = Mth.lerp(t, 0x2A / 255f, r);
                g = Mth.lerp(t, 0x0A / 255f, g);
                b = Mth.lerp(t, 0x3D / 255f, b);
            } else {
                float t = (ratio - 0.5f) * 2f;
                r = Mth.lerp(t, r, 1f);
                g = Mth.lerp(t, g, 1f);
                b = Mth.lerp(t, b, 1f);
            }
        }

        return original.call(size, r, g, b, maxAgeMul);
    }

    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE", target = "Lvazkii/botania/api/mana/ManaItem;addMana(I)V", ordinal = 0), remap = false)
    private static void sendManaToItem(ManaItem instance, int i, Operation<Void> original, Level level, BlockPos worldPosition, BlockState state, ManaPoolBlockEntity self) {
        if (self instanceof PurityHolder pool && instance instanceof PurityHolder manaItem)
            manaItem.updatePurity(i, pool.getPurity());
        original.call(instance, i);
    }

    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE", target = "Lvazkii/botania/api/mana/ManaItem;addMana(I)V", ordinal = 1), remap = false)
    private static void receiveManaFromItem(ManaItem instance, int i, Operation<Void> original, Level level, BlockPos worldPosition, BlockState state, ManaPoolBlockEntity self) {
        original.call(instance, i);
        if (self instanceof PurityHolder pool && instance instanceof PurityHolder manaItem)
            pool.updatePurity(i, manaItem.getPurity());
    }

    @Inject(method = "writePacketNBT", at = @At("HEAD"), remap = false)
    private void writePacketNBT(CompoundTag cmp, CallbackInfo ci) {
        cmp.putFloat(TAG_PURITY, getPurity());
    }

    @Inject(method = "readPacketNBT", at = @At("HEAD"), remap = false)
    private void readPacketNBT(CompoundTag cmp, CallbackInfo ci) {
        if (cmp.contains(TAG_PURITY, 99)) {
            purity = cmp.getFloat(TAG_PURITY);
        } else {
            purity = 50;
        }
    }
}
