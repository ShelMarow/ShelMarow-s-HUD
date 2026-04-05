package net.shelmarow.shel_hud.client.hud;

import net.minecraft.network.chat.Component;

public enum Anchor {
    TOP_LEFT(Component.translatable("shelmarow_hud.anchor.top_left")),
    TOP_CENTER(Component.translatable("shelmarow_hud.anchor.top_center")),
    TOP_RIGHT(Component.translatable("shelmarow_hud.anchor.top_right")),
    CENTER_LEFT(Component.translatable("shelmarow_hud.anchor.center_left")),
    CENTER(Component.translatable("shelmarow_hud.anchor.center")),
    CENTER_RIGHT(Component.translatable("shelmarow_hud.anchor.center_right")),
    BOTTOM_LEFT(Component.translatable("shelmarow_hud.anchor.bottom_left")),
    BOTTOM_CENTER(Component.translatable("shelmarow_hud.anchor.bottom_center")),
    BOTTOM_RIGHT(Component.translatable("shelmarow_hud.anchor.bottom_right"));
    ;

    private final Component name;


    Anchor(Component name) {
        this.name = name;
    }

    public Component getName() {
        return name;
    }

    public Anchor next() {
        return values()[(this.ordinal() + 1) % values().length];
    }
}
