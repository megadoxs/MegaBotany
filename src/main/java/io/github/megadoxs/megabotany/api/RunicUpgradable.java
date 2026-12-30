package io.github.megadoxs.megabotany.api;

import io.github.megadoxs.megabotany.common.helper.ItemHelper;
import io.github.megadoxs.megabotany.common.sound.MegaBotanySounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import vazkii.botania.common.item.BotaniaItems;

import java.util.List;

public interface RunicUpgradable {
    String TAG_UPGRADES = "upgrades";

    SimpleContainer getUpgrades();

    /**
     * Items that can be inserted into this block as upgrades.
     */
    default List<Item> getValidUpgrades() {
        return List.of(
                BotaniaItems.runePride,
                BotaniaItems.runeEnvy,
                BotaniaItems.runeGluttony,
                BotaniaItems.runeGreed,
                BotaniaItems.runeLust,
                BotaniaItems.runeSloth,
                BotaniaItems.runeWrath
        );
    }

    ;

    /**
     * Validates that the item provided can be inserted as an upgrade
     */
    default boolean canAddUpgrade(ItemStack stack) {
        Item item = stack.getItem();
        if (!getValidUpgrades().contains(item))
            return false;

        if (getUpgrades().countItem(item) == 0)
            return getEmptySlot() >= 0;
        else if (getUpgrades().countItem(item) < 16)
            return true;
        else //already 16 of that rune in one slot
            return false;
    }

    /**
     * Adds the upgrade and makes a sound only the player can hear
     */
    default void addUpgrade(ItemStack stack, Player player) {
        if (!canAddUpgrade(stack)) {
            return;
        }

        int slot = -1;
        SimpleContainer container = getUpgrades();
        if (container.countItem(stack.getItem()) == 0)
            slot = getEmptySlot();
        else {
            for (int i = 0; i < container.getContainerSize(); i++) {
                if (container.getItem(i).is(stack.getItem())) {
                    slot = i;
                    break;
                }
            }
        }

        if (slot == -1) //impossible to get -1
            return;

        int max = Math.min(container.getMaxStackSize(), stack.getMaxStackSize());
        int count = Math.min(stack.getCount(), max - container.getItem(slot).getCount());
        if (count <= 0) {
            return;
        }

        container.setItem(slot, stack.copyWithCount(container.getItem(slot).getCount() + count));

        if (player != null) {
            if (container.getItem(slot).getCount() == max)
                player.playNotifySound(MegaBotanySounds.RUNIC_UPGRADE_MAXED.get(), SoundSource.BLOCKS, 1F, 1.5F);
            else
                player.playNotifySound(MegaBotanySounds.RUNIC_UPGRADE_ADDED.get(), SoundSource.BLOCKS, 1F, 0.5F + 1.5F * container.getItem(slot).getCount() / max);
        }

        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(count);
        }
    }

    /**
     * Returns the first empty slot in the upgrade inventory
     */
    default int getEmptySlot() {
        SimpleContainer container = getUpgrades();
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (container.getItem(i).isEmpty())
                return i;
        }
        return -1;
    }

    /**
     * Return the number of time the upgrade is present
     */
    default int getUpgrade(Item item) {
        return getUpgrades().countItem(item);
    }

    /**
     * Save Upgrade to nbt
     */
    default void saveUpgrades(CompoundTag cmp) {
        CompoundTag tag = new CompoundTag();
        ItemHelper.saveFromInv(tag, getUpgrades());
        cmp.put(TAG_UPGRADES, tag);
    }

    /**
     * Loads Upgrade from nbt
     */
    default void loadUpgrades(CompoundTag cmp) {
        ItemHelper.loadToInv(cmp.getCompound(TAG_UPGRADES), getUpgrades());
    }
}
