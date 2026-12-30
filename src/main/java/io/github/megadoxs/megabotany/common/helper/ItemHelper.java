package io.github.megadoxs.megabotany.common.helper;

import com.google.common.base.Preconditions;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

public class ItemHelper {
    public static void loadToInv(CompoundTag cmp, Container dest) {
        NonNullList<ItemStack> tmp = NonNullList.withSize(dest.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(cmp, tmp);
        Preconditions.checkArgument(tmp.size() == dest.getContainerSize());
        for (int i = 0; i < tmp.size(); i++) {
            dest.setItem(i, tmp.get(i));
        }
    }

    public static void saveFromInv(CompoundTag cmp, Container inv) {
        NonNullList<ItemStack> ret = NonNullList.withSize(inv.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ret.set(i, inv.getItem(i));
        }
        ContainerHelper.saveAllItems(cmp, ret);
    }
}
