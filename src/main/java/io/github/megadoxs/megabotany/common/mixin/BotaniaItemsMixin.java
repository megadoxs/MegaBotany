package io.github.megadoxs.megabotany.common.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.megadoxs.megabotany.common.item.relic.*;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.botania.common.item.BotaniaItems;

@Mixin(BotaniaItems.class)
public abstract class BotaniaItemsMixin {
    @ModifyReturnValue(method = "isNoDespawn", at = @At("RETURN"), remap = false)
    private static boolean isNoDespawn(boolean original, Item item) {
        return original || item instanceof AchillesShield || item instanceof Excalibur || item instanceof Failnaught || item instanceof InfiniteBrew || item instanceof InfiniteSplashBrew;
    }
}
