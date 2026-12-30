package io.github.megadoxs.megabotany.common.mixin;

import io.github.megadoxs.megabotany.api.PurityHolder;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import vazkii.botania.common.helper.ItemNBTHelper;
import vazkii.botania.common.item.equipment.bauble.BandOfManaItem;

@Mixin(BandOfManaItem.ManaItemImpl.class)
public abstract class ManaBandManaItemMixin implements PurityHolder {
    @Shadow(remap = false)
    @Final
    protected ItemStack stack;

    @Shadow(remap = false)
    public abstract int getMana();

    @Shadow(remap = false)
    public abstract void addMana(int mana);

    @Override
    public float getPurity() {
        return ItemNBTHelper.getFloat(stack, TAG_PURITY, 50);
    }

    @Override
    public void updatePurity(int mana, float purity) {
        ItemNBTHelper.setFloat(stack, TAG_PURITY, (getPurity() * getMana() + purity * mana) / (getMana() + mana));
    }

    @Override
    public void receiveManaWithPurity(int mana, float purity) {
        updatePurity(mana, purity);
        addMana(mana);
    }
}
