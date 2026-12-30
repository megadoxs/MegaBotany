package io.github.megadoxs.megabotany.common.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.megadoxs.megabotany.api.PurityHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.botania.api.block_entity.GeneratingFlowerBlockEntity;
import vazkii.botania.api.mana.ManaCollector;

@Mixin(GeneratingFlowerBlockEntity.class)
public abstract class GeneratingFlowerBlockEntityMixin {
    @WrapOperation(method = "emptyManaIntoCollector", at = @At(value = "INVOKE", target = "Lvazkii/botania/api/mana/ManaCollector;receiveMana(I)V"), remap = false)
    public void emptyManaIntoCollector(ManaCollector instance, int i, Operation<Void> original) {
        if (instance instanceof PurityHolder purityHandler)
            purityHandler.updatePurity(i, 50);
        original.call(instance, i);
    }
}
