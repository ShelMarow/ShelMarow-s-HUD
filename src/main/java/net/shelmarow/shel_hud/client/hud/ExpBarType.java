package net.shelmarow.shel_hud.client.hud;

import net.minecraft.network.chat.Component;

public enum ExpBarType{
    EXP(Component.translatable("shelmarow_hud.config.exp_bar_type.exp")),
    LOW_CORE(Component.translatable("shelmarow_hud.config.exp_bar_type.low_core")),
    IRON_SPELL_MANA(Component.translatable("shelmarow_hud.config.exp_bar_type.iron_spell_mana")),
    GOETY_MANA(Component.translatable("shelmarow_hud.config.exp_bar_type.goety_mana")),
    ;

    private final Component name;

    ExpBarType(Component name) {
        this.name = name;
    }

    public Component getName() {
        return name;
    }
}
