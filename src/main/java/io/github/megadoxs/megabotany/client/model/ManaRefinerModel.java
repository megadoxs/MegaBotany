package io.github.megadoxs.megabotany.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.megadoxs.megabotany.client.core.MegaBotanyRenderType;
import io.github.megadoxs.megabotany.common.MegaBotany;
import io.github.megadoxs.megabotany.common.block.block_entity.ManaRefinerBlockEntity;
import io.github.megadoxs.megabotany.common.block.block_entity.ManaRefinerBlockEntity.Mode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

public class ManaRefinerModel {
    private static final float SIN_45 = (float) Math.sin((Math.PI / 4D));
    private static final ResourceLocation TEXTURE = new ResourceLocation(MegaBotany.MOD_ID, "textures/block/twilight_prism.png");
    private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(TEXTURE);
    private static final RenderType CORE_TYPE = MegaBotanyRenderType.CORE_GLOW;
    private final ModelPart plate;
    private final ModelPart core;

    private static final RenderType PIP_TYPE = RenderType.textBackground();

    private static final float PIP_Z = 0.51F / 16F;

    private static final float[][] PIPS = {
            {0.5F, 2.75F}, {2.75F, 0.5F}, {2.75F, -0.5F}, {0.5F, -2.75F},
            {-0.5F, -2.75F}, {-2.75F, -0.5F}, {-2.75F, 0.5F}, {-0.5F, 2.75F}
    };

    public ManaRefinerModel(ModelPart modelPart) {
        plate = modelPart.getChild("plate");
        core = modelPart.getChild("core");
    }

    public static MeshDefinition createMesh() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("plate", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -3F, -1F, 6, 6, 2), PartPose.ZERO);
        root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 8).addBox(-4F, -4F, 0F, 8, 8, 0), PartPose.ZERO);
        return mesh;
    }

    public void render(ManaRefinerBlockEntity entity, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        Mode mode = entity == null ? Mode.NONE : entity.mode;

        float r = 1F, g = 1F, b = 1F;
        if (mode == ManaRefinerBlockEntity.Mode.PURIFY) {
            g = 0.85F;
            b = 0.1F;
        } else if (mode == ManaRefinerBlockEntity.Mode.CORRUPT) {
            r = g = b = 0.05F;
        }

        renderFace(entity, partialTicks, ms, buffer, light, overlay, 0, 0, 0);   // front
        renderFace(entity, partialTicks, ms, buffer, light, overlay, 1, 0, 90);  // right
        renderFace(entity, partialTicks, ms, buffer, light, overlay, 2, 0, 180); // back
        renderFace(entity, partialTicks, ms, buffer, light, overlay, 3, 0, 270); // left
        renderFace(entity, partialTicks, ms, buffer, light, overlay, 4, 90, 0);  // top
        renderFace(entity, partialTicks, ms, buffer, light, overlay, 5, -90, 0);  // bottom

        ms.pushPose();
        ms.translate(0.5F, 0.5F, 0.5F);
        ms.scale(0.5F, 0.5F, 0.5F);
        if (entity != null) {
            float core = (entity.getLevel().getGameTime() % 240 + partialTicks) * 1.5F + entity.getSpin(partialTicks) * 0.5F;
            ms.mulPose(Axis.YP.rotationDegrees(core));
        }

        renderCore(ms, buffer.getBuffer(CORE_TYPE), overlay, r, g, b, 1F);
        ms.popPose();
    }

    private void renderCore(PoseStack ms, VertexConsumer consumer, int overlay, float r, float g, float b, float a) {
        float[][] faces = {{0, 0}, {0, 90}, {0, 180}, {0, 270}, {90, 0}, {-90, 0}};
        for (float[] face : faces) {
            ms.pushPose();
            ms.mulPose(Axis.XP.rotationDegrees(face[0]));
            ms.mulPose(Axis.YP.rotationDegrees(face[1]));
            ms.translate(0F, 0F, -4F / 16F);
            core.render(ms, consumer, LightTexture.FULL_BRIGHT, overlay, r, g, b, a);
            ms.popPose();
        }
    }

    private void renderFace(ManaRefinerBlockEntity entity, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay, int slot, float xRotDeg, float yRotDeg) {
        ms.pushPose();
        ms.translate(0.5F, 0.5F, 0.5F);

        if (entity != null) {
            float angle = (float) Math.toRadians(entity.getSpin(partialTicks));
            float tilt = (float) Math.PI / 3F;

            ms.mulPose(new Quaternionf()
                    .rotateZ((float) Math.toRadians(54.7356F))
                    .rotateY((float) Math.PI / 4F)
                    .slerp(new Quaternionf()
                            .rotateY(angle)
                            .rotateAxis(tilt, SIN_45, 0F, SIN_45)
                            .rotateAxis(tilt, SIN_45, 0F, SIN_45)
                            .rotateY(angle)
                            .rotateAxis(tilt, SIN_45, 0F, SIN_45)
                            .rotateY(angle), entity.getActivation(partialTicks)));
        } else {
            ms.mulPose(new Quaternionf().rotateAxis((float) Math.PI / 3F, 1F, 1F, -1F));
        }

        if (xRotDeg != 0) ms.mulPose(Axis.XP.rotationDegrees(xRotDeg));
        if (yRotDeg != 0) ms.mulPose(Axis.YP.rotationDegrees(yRotDeg));

        ms.translate(0F, 0F, 5F / 16F);
        ms.pushPose();
        ms.scale(1F, 1F, 0.5F);
        plate.render(ms, buffer.getBuffer(RENDER_TYPE), light, overlay);
        ms.popPose();

        ItemStack stack = entity == null ? ItemStack.EMPTY : entity.getUpgrades().getItem(slot);
        if (!stack.isEmpty()) {
            renderPips(ms, buffer, stack.getCount());
            ms.translate(0F, 0F, 0.04F);
            ms.scale(0.35F, 0.35F, 0.35F);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, ms, buffer, entity.getLevel(), slot);
        }
        ms.popPose();
    }

    private void renderPips(PoseStack ms, MultiBufferSource buffer, int count) {
        VertexConsumer vc = buffer.getBuffer(PIP_TYPE);
        for (int i = 0; i < PIPS.length; i++) {
            float x = PIPS[i][0] / 16F, y = PIPS[i][1] / 16F;

            square(vc, ms, x, y, 0.5F / 16F, PIP_Z, 0x4A0A2C);
            if (i < count) {
                square(vc, ms, x, y, 0.3F / 16F, PIP_Z + 0.002F, 0xB84D86);
            }
        }
    }

    private void square(VertexConsumer vc, PoseStack ms, float x, float y, float size, float z, int rgb) {
        float h = size / 2F;
        vertex(vc, ms, x - h, y - h, z, rgb);
        vertex(vc, ms, x + h, y - h, z, rgb);
        vertex(vc, ms, x + h, y + h, z, rgb);
        vertex(vc, ms, x - h, y + h, z, rgb);
    }

    private void vertex(VertexConsumer vc, PoseStack ms, float x, float y, float z, int rgb) {
        vc.vertex(ms.last().pose(), x, y, z)
                .color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, 255)
                .uv2(LightTexture.FULL_BRIGHT)
                .endVertex();
    }
}