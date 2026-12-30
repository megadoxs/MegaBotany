package io.github.megadoxs.megabotany.common.mixin;

import com.google.common.collect.Iterables;
import io.github.megadoxs.megabotany.api.PurityItemHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import vazkii.botania.common.impl.mana.ManaItemHandlerImpl;
import vazkii.botania.xplat.XplatAbstractions;

import java.util.List;

@Mixin(ManaItemHandlerImpl.class)
public abstract class ManaItemHandlerImplMixin implements PurityItemHandler { //TODO linked to SpiritOrb

    @Shadow(remap = false)
    public abstract List<ItemStack> getManaItems(Player player);

    @Shadow(remap = false)
    public abstract List<ItemStack> getManaAccesories(Player player);

    @Override
    public float requestManaPurity(ItemStack stack, Player player, int manaToGet) {
        if (stack.isEmpty()) {
            return 0;
        }

        List<ItemStack> items = getManaItems(player); //item in normal inv
        List<ItemStack> acc = getManaAccesories(player); //baubles?
        int manaReceived = 0;
        float purity = 0;
        for (ItemStack stackInSlot : Iterables.concat(items, acc)) {
            if (stackInSlot == stack) {
                continue;
            }
            var manaItem = XplatAbstractions.INSTANCE.findManaItem(stackInSlot);
            if (manaItem.canExportManaToItem(stack) && manaItem.getMana() > 0) {
                var requestor = XplatAbstractions.INSTANCE.findManaItem(stack);
                if (requestor != null && !requestor.canReceiveManaFromItem(stackInSlot)) {
                    continue;
                }

                int mana = Math.min(manaToGet - manaReceived, manaItem.getMana());

                manaReceived += mana;

                if (manaReceived >= manaToGet) {
                    break;
                }
            }
        }

        return purity;
    }

    @Override
    public int requestManaWithPurity(ItemStack stack, Player player, int manaToGet) {
        return 0;
    }
}
