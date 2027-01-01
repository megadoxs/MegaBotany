package io.github.megadoxs.megabotany.client.integration.jei;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.megadoxs.megabotany.api.PurityHolder;
import io.github.megadoxs.megabotany.common.MegaBotany;
import io.github.megadoxs.megabotany.common.block.MegaBotanyBlocks;
import io.github.megadoxs.megabotany.common.crafting.recipe.SpiritTradeRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.List;

public class SpiritTradeRecipeCategory implements IRecipeCategory<SpiritTradeRecipe> {

    public static final RecipeType<SpiritTradeRecipe> TYPE = RecipeType.create(MegaBotany.MOD_ID, "day_spirit_trade", SpiritTradeRecipe.class);

    protected IDrawable icon;
    protected IDrawable background;
    protected IDrawable overlay;
    protected ResourceLocation sprite;

    public SpiritTradeRecipeCategory(IGuiHelper guiHelper) {
        icon = guiHelper.createDrawableItemStack(new ItemStack(MegaBotanyBlocks.SPIRIT_PORTAL.get()));
        background = guiHelper.createBlankDrawable(145, 135);
        overlay = guiHelper.createDrawable(new ResourceLocation(MegaBotany.MOD_ID, "textures/gui/spirit_trade_overlay.png"), 0, 15, 140, 130);
        sprite = new ResourceLocation(MegaBotany.MOD_ID, "block/spirit_portal_swirl");
    }

    @NotNull
    @Override
    public RecipeType<SpiritTradeRecipe> getRecipeType() {
        return TYPE;
    }

    @NotNull
    @Override
    public Component getTitle() {
        return Component.translatable("megabotany.jei.spirit_trade");
    }

    @NotNull
    @Override
    public IDrawable getBackground() {
        return background;
    }

    @NotNull
    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void draw(@NotNull SpiritTradeRecipe recipe, @NotNull IRecipeSlotsView slotsView, @NotNull GuiGraphics gui, double mouseX, double mouseY) {
        PoseStack matrices = gui.pose();
        RenderSystem.enableBlend();
        overlay.draw(gui, 26, 12);
        RenderSystem.disableBlend();

        int purity = (int) Math.round(50 + 50 * Math.sin(Util.getMillis() / 1000D));
        int color = PurityHolder.getPurityColor(purity);

        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(this.sprite);
        MultiBufferSource.BufferSource immediate = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer v = immediate.getBuffer(RenderType.solid());
        int startX = 48;
        int startY = 33;
        int stopX = 96;
        int stopY = 81;
        Matrix4f mat = matrices.last().pose();
        Matrix3f n = matrices.last().normal();
        v.vertex(mat, startX, startY, 0).color(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, 255).uv(sprite.getU0(), sprite.getV0()).uv2(0xF000F0).normal(n, 1, 0, 0).endVertex();
        v.vertex(mat, startX, stopY, 0).color(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, 255).uv(sprite.getU0(), sprite.getV1()).uv2(0xF000F0).normal(n, 1, 0, 0).endVertex();
        v.vertex(mat, stopX, stopY, 0).color(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, 255).uv(sprite.getU1(), sprite.getV1()).uv2(0xF000F0).normal(n, 1, 0, 0).endVertex();
        v.vertex(mat, stopX, startY, 0).color(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, 255).uv(sprite.getU1(), sprite.getV0()).uv2(0xF000F0).normal(n, 1, 0, 0).endVertex();
        immediate.endBatch();

        int arrowX = 47 + Math.round(purity * 0.49F);
        for (int i = 0; i < 3; i++) {
            gui.fill(arrowX - i, 109 + i, arrowX + i + 1, 110 + i, 0xFF404040);
        }

        gui.drawString(Minecraft.getInstance().font, (100 - purity) + "%", 24 - Minecraft.getInstance().font.width((100 - purity) + "%") / 2, 118, 0xFF404040, false);
        gui.drawString(Minecraft.getInstance().font, purity + "%", 120 - Minecraft.getInstance().font.width(purity + "%") / 2, 118, 0xFF404040, false);
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull SpiritTradeRecipe recipe, @NotNull IFocusGroup focusGroup) {
        if (recipe.getOutputs().stream().anyMatch(ItemStack::isEmpty))
            return;

        int count = 0;
        for (var stack : recipe.getOutputs(100F)) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 102 + count % 2 * 20, 98).addItemStack(stack);
            count++;
        }

        count = 0;
        for (var stack : recipe.getOutputs(0)) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 26 - count % 2 * 20, 98).addItemStack(stack);
            count++;
        }

        int posX = 68;
        for (var ingr : recipe.getIngredients()) {
            builder.addSlot(RecipeIngredientRole.INPUT, posX, 8)
                    .addIngredients(ingr);
            posX += 18;
        }
    }
}