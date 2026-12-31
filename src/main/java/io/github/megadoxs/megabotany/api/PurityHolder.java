package io.github.megadoxs.megabotany.api;

import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

import static vazkii.botania.common.block.block_entity.mana.ManaPoolBlockEntity.PARTICLE_COLOR;

public interface PurityHolder {
    String TAG_PURITY = "purity";

    float getPurity();

    void updatePurity(int mana, float purity);

    void receiveManaWithPurity(int mana, float purity);

    default int getPurityColor(){
        return getPurityColor(getPurity());
    }

    static int getPurityColor(float purity){
        float ratio = Mth.clamp(purity / 100f, 0f, 1f) * 2;

        float r = (PARTICLE_COLOR >> 16 & 0xFF) / 255F;
        float g = (PARTICLE_COLOR >> 8 & 0xFF) / 255F;
        float b = (PARTICLE_COLOR & 0xFF) / 255F;

        if (ratio < 1F){
            return FastColor.ARGB32.color(0, (int) Mth.lerp(ratio, 0x2A, r * 255F), (int) Mth.lerp(ratio, 0x0A, g * 255F), (int) Mth.lerp(ratio, 0x3D, b * 255F));
        }

        return FastColor.ARGB32.color(0, (int) Mth.lerp(ratio - 1F, r * 255F, 255F), (int) Mth.lerp(ratio - 1F, g * 255F, 255F), (int) Mth.lerp(ratio - 1F, b * 255F, 255F));
    }
}
