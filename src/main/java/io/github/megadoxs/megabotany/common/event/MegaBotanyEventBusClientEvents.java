package io.github.megadoxs.megabotany.common.event;

import io.github.megadoxs.megabotany.client.renderer.block.ManaRefinerBlockEntityRenderer;
import io.github.megadoxs.megabotany.client.renderer.block.PedestalBlockEntityRenderer;
import io.github.megadoxs.megabotany.client.renderer.block.SpiritPortalBlockEntityRenderer;
import io.github.megadoxs.megabotany.common.MegaBotany;
import io.github.megadoxs.megabotany.common.block.MegaBotanyBlockEntities;
import io.github.megadoxs.megabotany.common.block.MegaBotanyFlowerBlocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MegaBotany.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class MegaBotanyEventBusClientEvents {

    @SubscribeEvent
    public static void registerBlockEntityRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MegaBotanyBlockEntities.SPIRIT_PORTAL.get(), SpiritPortalBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(MegaBotanyBlockEntities.PEDESTAL.get(), PedestalBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(MegaBotanyBlockEntities.TWILIGHT_PRISM.get(), ManaRefinerBlockEntityRenderer::new);
        MegaBotanyFlowerBlocks.registerBlockEntityRenderer(event);
    }
}
