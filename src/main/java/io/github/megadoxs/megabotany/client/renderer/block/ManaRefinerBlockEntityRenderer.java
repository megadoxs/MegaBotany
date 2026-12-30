package io.github.megadoxs.megabotany.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.megadoxs.megabotany.client.model.ManaRefinerModel;
import io.github.megadoxs.megabotany.client.model.MegaBotanyModelLayer;
import io.github.megadoxs.megabotany.common.block.block_entity.ManaRefinerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class ManaRefinerBlockEntityRenderer implements BlockEntityRenderer<ManaRefinerBlockEntity> {
    private final ManaRefinerModel manaRefinerModel;

    public ManaRefinerBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        manaRefinerModel = new ManaRefinerModel(ctx.bakeLayer(MegaBotanyModelLayer.MANA_REFINER));
    }

    @Override
    public void render(ManaRefinerBlockEntity pBlockEntity, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay) {
        manaRefinerModel.render(pBlockEntity, pPartialTick, pPoseStack, pBuffer, pPackedLight, pPackedOverlay);
    }
}
