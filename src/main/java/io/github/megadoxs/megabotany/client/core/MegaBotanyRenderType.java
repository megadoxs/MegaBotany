package io.github.megadoxs.megabotany.client.core;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import vazkii.botania.mixin.client.RenderTypeAccessor;

public class MegaBotanyRenderType extends RenderType {
    public static final RenderType MANA_POOL_WATER;
    public static final RenderType CORE_GLOW;

    public MegaBotanyRenderType(String pName, VertexFormat pFormat, VertexFormat.Mode pMode, int pBufferSize, boolean pAffectsCrumbling, boolean pSortOnUpload, Runnable pSetupState, Runnable pClearState) {
        super(pName, pFormat, pMode, pBufferSize, pAffectsCrumbling, pSortOnUpload, pSetupState, pClearState);
    }


    static {
        RenderType.CompositeState glState = RenderType.CompositeState.builder().setTextureState(BLOCK_SHEET_MIPPED)
                .setShaderState(new RenderStateShard.ShaderStateShard(MegaBotanyShaders::manaPool))
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                .setOutputState(ITEM_ENTITY_TARGET)
                .setLightmapState(LIGHTMAP).createCompositeState(false);
        MANA_POOL_WATER = makeLayer("megabotany:mana_pool_water", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS, 128, glState);

        RenderType.CompositeState coreState = RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(MegaBotanyShaders::coreGlow))
                .setTextureState(new RenderStateShard.TextureStateShard(
                        new ResourceLocation("megabotany", "textures/block/twilight_prism.png"), false, false))
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                .setCullState(NO_CULL)
                .createCompositeState(false);
        CORE_GLOW = makeLayer("megabotany:core_glow", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, true, coreState);
    }

    private static RenderType makeLayer(String name, VertexFormat format, VertexFormat.Mode mode, int bufSize, boolean hasCrumbling, boolean sortOnUpload, CompositeState glState) {
        return RenderTypeAccessor.create(name, format, mode, bufSize, hasCrumbling, sortOnUpload, glState);
    }

    private static RenderType makeLayer(String name, VertexFormat format, VertexFormat.Mode mode, int bufSize, CompositeState glState) {
        return makeLayer(name, format, mode, bufSize, false, false, glState);
    }
}
