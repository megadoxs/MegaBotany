package io.github.megadoxs.megabotany.common.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.megadoxs.megabotany.api.PurityHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.botania.api.mana.ManaReceiver;
import vazkii.botania.common.entity.ManaSparkEntity;

@Mixin(ManaSparkEntity.class)
public abstract class ManaSparkEntityMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lvazkii/botania/api/mana/ManaReceiver;receiveMana(I)V", ordinal = 1), remap = false)
    private void tick(ManaReceiver instance, int i, Operation<Void> original, @Local(ordinal = 0) ManaReceiver receiver) {
        if (instance instanceof PurityHolder purityHandler && receiver instanceof PurityHolder purity)
            purityHandler.updatePurity(i, purity.getPurity());
        original.call(instance, i);
    }
}
