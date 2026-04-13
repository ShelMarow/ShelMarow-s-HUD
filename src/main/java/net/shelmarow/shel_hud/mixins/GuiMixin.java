package net.shelmarow.shel_hud.mixins;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.shelmarow.shel_hud.config.HUDConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Inject(
            method = "renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;I)V",
            at = @At(value = "HEAD"),
            cancellable = true,
            remap = false
    )
    public void renderSelectedItemName(GuiGraphics guiGraphics, int yShift, CallbackInfo ci) {
        if(HUDConfig.HUD_ENABLED.get() && HUDConfig.BOSS_BAR_INVERT.get()){
            ci.cancel();
        }
    }
}
