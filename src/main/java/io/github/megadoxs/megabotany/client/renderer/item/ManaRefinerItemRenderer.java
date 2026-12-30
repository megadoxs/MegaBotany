package io.github.megadoxs.megabotany.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.megadoxs.megabotany.common.block.MegaBotanyBlocks;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import vazkii.botania.client.render.block_entity.TEISR;

public class ManaRefinerItemRenderer extends BlockEntityWithoutLevelRenderer {
    private TEISR teisr;

    public ManaRefinerItemRenderer() {
        super(null, null);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (teisr == null) teisr = new TEISR(MegaBotanyBlocks.TWILIGHT_PRISM.get());
        teisr.render(stack, context, ms, buffer, light, overlay);
    }
}
