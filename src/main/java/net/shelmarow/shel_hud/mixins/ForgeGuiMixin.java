package net.shelmarow.shel_hud.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.shelmarow.shel_hud.config.HUDConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ForgeGui.class)
public class ForgeGuiMixin {

    @Redirect(
            method = "renderRecordOverlay",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V"
            )

    )
    private void render(PoseStack instance, double x, double y, double z) {
        if(HUDConfig.HUD_ENABLED.get() && HUDConfig.BOSS_BAR_INVERT.get()){
            instance.translate(x, y + 24, z);
        }
        else {
            instance.translate(x, y, z);
        }
    }
}
