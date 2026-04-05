package net.shelmarow.shel_hud.compat.mixins;

import net.shelmarow.shel_hud.client.hud.FoodBarType;
import net.shelmarow.shel_hud.config.HUDConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.client.gui.BattleModeGui;

@Mixin(BattleModeGui.class)
public class BattleModeGuiMixin {
    @Inject(
            method = "renderStaminaBar",
            at = @At("HEAD"),
            remap = false,
            cancellable = true
    )
    private void renderStaminaBar(CallbackInfo ci) {
        if(HUDConfig.HUD_ENABLED.get() && HUDConfig.ENABLE_STATUS_BAR.get() && HUDConfig.FOOD_BAR_TYPE.get() == FoodBarType.EPIC_FIGHT_STAMINA){
            ci.cancel();
        }
    }
}
