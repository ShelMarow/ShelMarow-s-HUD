package net.shelmarow.shel_hud.client.hud.element.elements;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.shelmarow.shel_hud.assets.HUDResourceLocation;
import net.shelmarow.shel_hud.client.hud.Anchor;
import net.shelmarow.shel_hud.client.hud.element.HUDElement;
import net.shelmarow.shel_hud.client.screen.PositionSettingScreen;
import net.shelmarow.shel_hud.config.HUDConfig;

public class WaterBreathBar extends HUDElement {

    private float airPercent = 1F;
    private float airTransition = 1F;

    public WaterBreathBar(){
        width = 122F;
        height = 8F;
    }

    public void setConfig(){
        HUDConfig.AIR_OFFSET_X.set((int) x);
        HUDConfig.AIR_OFFSET_Y.set((int) y);
        HUDConfig.AIR_SCALE.set((double) scale);
        HUDConfig.AIR_ANCHOR.set(anchor);
        HUDConfig.CLIENT_CONFIG.save();
    }

    public void resetConfig(){
        HUDConfig.AIR_OFFSET_X.set(HUDConfig.AIR_OFFSET_X.getDefault());
        HUDConfig.AIR_OFFSET_Y.set(HUDConfig.AIR_OFFSET_Y.getDefault());
        HUDConfig.AIR_SCALE.set(HUDConfig.AIR_SCALE.getDefault());
        HUDConfig.AIR_ANCHOR.set(HUDConfig.AIR_ANCHOR.getDefault());
        HUDConfig.CLIENT_CONFIG.save();

        x = HUDConfig.AIR_OFFSET_X.get();
        y = HUDConfig.AIR_OFFSET_Y.get();
        scale = HUDConfig.AIR_SCALE.get().floatValue();
        anchor = HUDConfig.AIR_ANCHOR.get();
    }

    @Override
    public void init() {
        x = HUDConfig.AIR_OFFSET_X.get();
        y = HUDConfig.AIR_OFFSET_Y.get();
        scale = HUDConfig.AIR_SCALE.get().floatValue();
        anchor = HUDConfig.AIR_ANCHOR.get();
    }

    @Override
    public void tick() {
        if (HUDConfig.ENABLE_AIR_BAR.get() && MC.player != null) {
            airTransition = airPercent;
            airPercent = (float) MC.player.getAirSupply() / MC.player.getMaxAirSupply();
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, float partialTick) {
        if(HUDConfig.ENABLE_AIR_BAR.get() && airPercent < 1F || MC.screen instanceof PositionSettingScreen){
            RenderSystem.enableBlend();
            PoseStack poseStack = guiGraphics.pose();
            poseStack.pushPose();
            poseStack.translate(getRenderX(), getRenderY(), 0);
            poseStack.scale(scale, scale, scale);

            int textureWidth = 256;
            int textureHeight = 256;
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE,0,0,0,164,122,8, textureWidth, textureHeight);

            float render = Mth.lerp(partialTick, airTransition, airPercent);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE,1,1,1,157,Math.round(120 * render),6, textureWidth, textureHeight);


            poseStack.popPose();
            RenderSystem.disableBlend();
        }
    }


    @Override
    public float getRenderX() {
        return x + getAnchorX();
    }

    @Override
    public float getRenderY() {
        return y + getAnchorY();
    }
}
