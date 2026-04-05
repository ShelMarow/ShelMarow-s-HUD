package net.shelmarow.shel_hud.client.hud;

import net.minecraft.network.chat.Component;

public enum FoodBarType{
    FOOD(Component.translatable("shelmarow_hud.config.food_bar_type.food")),
    EPIC_FIGHT_STAMINA(Component.translatable("shelmarow_hud.config.food_bar_type.epicfight_stamina")),
    PARCOOL(Component.translatable("shelmarow_hud.config.food_bar_type.parcool")),
    ;

    private final Component name;

    FoodBarType(Component name) {
        this.name = name;
    }

    public Component getName() {
        return name;
    }
}
