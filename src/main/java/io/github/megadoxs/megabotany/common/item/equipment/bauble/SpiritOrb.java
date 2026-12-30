package io.github.megadoxs.megabotany.common.item.equipment.bauble;

import io.github.megadoxs.megabotany.api.PurityItemHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import vazkii.botania.api.mana.ManaItemHandler;
import vazkii.botania.common.item.CustomCreativeTabContents;
import vazkii.botania.common.item.equipment.bauble.BaubleItem;

import java.util.List;

//I am thinking of allowing this item to be combined with botania potions to either apply on self when pure or apply on target when impure
public class SpiritOrb extends BaubleItem implements CustomCreativeTabContents {

    public SpiritOrb(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public void onWornTick(ItemStack stack, LivingEntity entity) {
        super.onWornTick(stack, entity);
        if (entity instanceof Player player) {
            var manaItemHandler = ManaItemHandler.instance();
            if (!(manaItemHandler instanceof PurityItemHandler purityItemHandler))
                return;

            float purity = purityItemHandler.requestManaPurity(stack, player, 0);
            //calculate every tick to show on the orb display what type it currently is, only take mana from player on hit, needs cooldown
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Level world, List<Component> tooltip, TooltipFlag flags) {
        super.appendHoverText(stack, world, tooltip, flags);
    }

    @Override
    public void addToCreativeTab(Item item, CreativeModeTab.Output output) {
    }
}
