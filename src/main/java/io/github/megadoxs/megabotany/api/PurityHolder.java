package io.github.megadoxs.megabotany.api;

public interface PurityHolder {
    String TAG_PURITY = "purity";

    float getPurity();

    void updatePurity(int mana, float purity);

    void receiveManaWithPurity(int mana, float purity);
}
