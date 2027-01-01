package io.github.megadoxs.megabotany.client.integration.patchouli;

import io.github.megadoxs.megabotany.api.PurityHolder;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import vazkii.patchouli.api.IComponentRenderContext;
import vazkii.patchouli.api.ICustomComponent;
import vazkii.patchouli.api.IVariable;

import java.util.function.UnaryOperator;

public class PurityComponent implements ICustomComponent {
    private int barX, barY;
    private float scale = 1F;
    private transient int x, y;

    @Override
    public void build(int componentX, int componentY, int pageNum) {
        x = componentX;
        y = componentY;
    }

    @Override
    public void render(GuiGraphics gui, IComponentRenderContext context, float pticks, int mouseX, int mouseY) {
        int purity = (int) Math.round(50 + 50 * Math.sin(Util.getMillis() / 1000D));
        int color = PurityHolder.getPurityColor(purity);

        gui.setColor((color >> 16 & 0xFF) / 255F, (color >> 8 & 0xFF) / 255F, (color & 0xFF) / 255F, 1F);
        gui.pose().pushPose();
        gui.pose().translate(x, y, 0);
        gui.pose().scale(scale, scale, scale);
        gui.blit(3, 18, 0, 48, 48, Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(new ResourceLocation("megabotany", "block/spirit_portal_swirl")));
        gui.pose().popPose();
        gui.setColor(1F, 1F, 1F, 1F);

        int arrowX = barX + Math.round((1 + purity * 0.49F) * scale);
        for (int i = 0; i < 3; i++) {
            gui.fill(arrowX - i, barY + 4 + i, arrowX + i + 1, barY + 5 + i, 0xFF404040);
        }

        gui.drawString(Minecraft.getInstance().font, (100 - purity) + "%", barX - 19 - Minecraft.getInstance().font.width((100 - purity) + "%") / 2, barY + 11, 0x404040, false);
        gui.drawString(Minecraft.getInstance().font, purity + "%", barX + Math.round(52 * scale) + 19 - Minecraft.getInstance().font.width(purity + "%") / 2, barY + 11, 0x404040, false);
    }

    @Override
    public void onVariablesAvailable(UnaryOperator<IVariable> lookup) {
    }
}