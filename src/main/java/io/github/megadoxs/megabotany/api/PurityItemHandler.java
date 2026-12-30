package io.github.megadoxs.megabotany.api;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface PurityItemHandler {
    float requestManaPurity(ItemStack stack, Player player, int manaToGet); //gets purity for given amount of requested mana

    int requestManaWithPurity(ItemStack stack, Player player, int manaToGet); //only gets mana from item that are PurityHolder

    boolean requestManaWithPurityExact(ItemStack stack, Player player, int manaToGet, boolean remove); //only gets mana from item that are PurityHolder
}
