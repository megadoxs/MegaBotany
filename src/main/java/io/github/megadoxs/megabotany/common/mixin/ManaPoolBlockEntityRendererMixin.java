package io.github.megadoxs.megabotany.common.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.megadoxs.megabotany.api.PurityHolder;
import io.github.megadoxs.megabotany.client.core.MegaBotanyRenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.botania.client.render.block_entity.ManaPoolBlockEntityRenderer;
import vazkii.botania.common.block.block_entity.mana.ManaPoolBlockEntity;

@Mixin(ManaPoolBlockEntityRenderer.class)
public abstract class ManaPoolBlockEntityRendererMixin {
    @WrapOperation(method = "render(Lvazkii/botania/common/block/block_entity/mana/ManaPoolBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At(value = "INVOKE", target = "Lvazkii/botania/client/core/helper/RenderHelper;renderIconCropped(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;IFI)V", ordinal = 1), remap = false)
    private void renderManaPurity(PoseStack ms, VertexConsumer buffer, int uvStartX, int uvStartY, int uvEndX, int uvEndY, TextureAtlasSprite icon, int color, float alpha, int light, Operation<Void> original, ManaPoolBlockEntity pool, float partialTicks, PoseStack e, MultiBufferSource buffers) {
        if (pool instanceof PurityHolder purityHandler) {
            float ratio = Mth.clamp(purityHandler.getPurity() / 100f, 0f, 1f);
            int shade = (int) (255 * ratio);
            int newColor = (0xFF << 24) | (shade << 16) | (shade << 8) | shade;

            buffer = buffers.getBuffer(MegaBotanyRenderType.MANA_POOL_WATER);

            original.call(ms, buffer, uvStartX, uvStartY, uvEndX, uvEndY, icon, newColor, 1f, light);
        } else
            original.call(ms, buffer, uvStartX, uvStartY, uvEndX, uvEndY, icon, 0xFFFFFFFF, 1f, light);
    }
}
