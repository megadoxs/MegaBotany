package io.github.megadoxs.megabotany.client.core;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import vazkii.botania.network.TriConsumer;
import vazkii.botania.xplat.BotaniaConfig;

import java.util.function.Consumer;

public class MegaBotanyShaders {
    private static ShaderInstance coloredManaPool;
    private static ShaderInstance coreGlow;

    public static void init(TriConsumer<ResourceLocation, VertexFormat, Consumer<ShaderInstance>> registrations) {
        registrations.accept(
                new ResourceLocation("megabotany", "colored_mana_pool"),
                DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
                inst -> coloredManaPool = inst
        );
        registrations.accept(
                new ResourceLocation("megabotany", "glow_core"),
                DefaultVertexFormat.NEW_ENTITY,
                inst -> coreGlow = inst
        );
    }

    public static ShaderInstance manaPool() {
        if (BotaniaConfig.client().useShaders()) {
            return coloredManaPool;
        } else {
            return GameRenderer.getPositionColorTexLightmapShader();
        }
    }

    public static ShaderInstance coreGlow() {
        if (BotaniaConfig.client().useShaders()) {
            return coreGlow;
        } else {
            return GameRenderer.getRendertypeEyesShader();
        }
    }
}
