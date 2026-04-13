package net.shelmarow.shel_hud.client.hud.element.elements;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.shelmarow.shel_hud.client.hud.Anchor;
import net.shelmarow.shel_hud.client.hud.element.HUDElement;
import net.shelmarow.shel_hud.client.screen.PositionSettingScreen;
import net.shelmarow.shel_hud.config.HUDConfig;

public class PlayerStatusInfo extends HUDElement {
    protected static final ResourceLocation EXPERIENCE_ORB_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/experience_orb.png");
    protected static final ResourceLocation GUI_ICONS_LOCATION = ResourceLocation.fromNamespaceAndPath("minecraft","textures/gui/icons.png");

    private int food = 20;
    private float foodN = 20;
    private int foodColor = 0XFFFFFF;

    private int armor = 20;
    private int armorToughness = 20;

    private int expLevel = 0;
    private int lastExpLevel = 0;
    private float expProgress = 0F;
    private float expTransition = 0F;
    private long lastExpSyncTime = 0;

    public PlayerStatusInfo() {
        width = 50;
        height = 36;
    }

    public void setConfig(){
        HUDConfig.INFO_OFFSET_X.set((int) x);
        HUDConfig.INFO_OFFSET_Y.set((int) y);
        HUDConfig.INFO_SCALE.set((double) scale);
        HUDConfig.INFO_ANCHOR.set(anchor);
        HUDConfig.CLIENT_CONFIG.save();
    }

    public void resetConfig(){
        HUDConfig.INFO_OFFSET_X.set(HUDConfig.INFO_OFFSET_X.getDefault());
        HUDConfig.INFO_OFFSET_Y.set(HUDConfig.INFO_OFFSET_Y.getDefault());
        HUDConfig.INFO_SCALE.set(HUDConfig.INFO_SCALE.getDefault());
        HUDConfig.INFO_ANCHOR.set(HUDConfig.INFO_ANCHOR.getDefault());
        HUDConfig.CLIENT_CONFIG.save();

        x = HUDConfig.INFO_OFFSET_X.get();
        y = HUDConfig.INFO_OFFSET_Y.get();
        scale = HUDConfig.INFO_SCALE.get().floatValue();
        anchor = HUDConfig.INFO_ANCHOR.get();
    }

    @Override
    public void init() {
        x = HUDConfig.INFO_OFFSET_X.get();
        y = HUDConfig.INFO_OFFSET_Y.get();
        scale = HUDConfig.INFO_SCALE.get().floatValue();
        anchor = HUDConfig.INFO_ANCHOR.get();
    }

    @Override
    public void tick() {
        if(!HUDConfig.ENABLE_STATUS_INFO.get()) return;
        LocalPlayer player = MC.player;
        if (player != null) {
            //经验条
            expLevel = player.experienceLevel;
            expProgress = player.experienceProgress;
            if(expLevel > lastExpLevel){
                expProgress += 1F;
            }
            else if(expLevel < lastExpLevel){
                expProgress -= 1F;
            }

            armor = player.getArmorValue();
            armorToughness = (int) player.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
            food = player.getFoodData().getFoodLevel();
            foodN = Math.round(player.getFoodData().getSaturationLevel());

            float foodPercent = food / 20F;
            if (foodPercent > 0.5F) {
                float t = (foodPercent - 0.5F) / 0.5F;
                int r = 255;
                int g = 255;
                int b = (int)(255 * t);
                foodColor = (r << 16) | (g << 8) | b;
            } else {
                // 黄 → 红
                float t = foodPercent / 0.5F;
                int r = 255;
                int g = (int)(255 * t);
                int b = 0;
                foodColor = (r << 16) | (g << 8) | b;
            }

        }
    }

    @Override
    public boolean shouldRender() {
        return !MC.options.renderDebug && MC.player != null && !MC.player.isSpectator() && HUDConfig.ENABLE_STATUS_INFO.get();
    }

    @Override
    public void render(GuiGraphics guiGraphics, float partialTick) {
        renderInfo(guiGraphics);
    }

    @Override
    public float getRenderX() {
        return x + getAnchorX();
    }

    @Override
    public float getRenderY() {
        return y + getAnchorY();
    }

    private void renderInfo(GuiGraphics guiGraphics) {

        RenderSystem.enableBlend();
        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(getRenderX(), getRenderY(), 0);
        poseStack.scale(scale, scale, scale);

        long currentTime = System.currentTimeMillis();
        //经验进度、护甲、饱食度
        int infoTextOffsetY = 0;

        RenderSystem.setShaderColor(0,1,0,1);
        guiGraphics.blit(EXPERIENCE_ORB_TEXTURE,-1, infoTextOffsetY - 4,0,0,16,16,64,64);
        RenderSystem.setShaderColor(1,1,1,1);
        //经验条
        expTransition = Mth.approach(expTransition, expProgress, Math.max(
                Math.abs(expProgress - expTransition) * 2F * (currentTime - lastExpSyncTime) / 1000L,
                0.05F * (currentTime - lastExpSyncTime) / 1000L
        ));
        if(expTransition > 1F){
            expTransition = 0F;
            expProgress -= 1F;
            lastExpLevel = expLevel;
        }
        else if(expTransition < 0F){
            expTransition = 1F;
            expProgress += 1F;
            lastExpLevel = expLevel;
        }
        lastExpSyncTime = currentTime;
        float progress = expTransition;
        guiGraphics.drawString(
                MC.font, String.format("%.1f", progress * 100) + "%",
                3 + 12, infoTextOffsetY,
                0xFFFFFF, true
        );
        infoTextOffsetY += 12;

        if(armor > 0 || armorToughness > 0){
            guiGraphics.blit(GUI_ICONS_LOCATION, 3, infoTextOffsetY, 34, 9, 9, 9);
            guiGraphics.drawString(
                    MC.font, armor + (armorToughness > 0 ? "/" + armorToughness : ""),
                    3 + 12, infoTextOffsetY,
                    0xFFFFFF, true
            );
            infoTextOffsetY += 12;
        }

        guiGraphics.blit(GUI_ICONS_LOCATION, 3, infoTextOffsetY, 16, 27, 9, 9);
        guiGraphics.blit(GUI_ICONS_LOCATION, 3, infoTextOffsetY, 16 + 36, 27, 9, 9);

        guiGraphics.drawString(MC.font, food + (foodN > 0 ? "/" + String.format("%.0f", foodN) : ""), 3 + 12, infoTextOffsetY, foodColor, true);


        poseStack.popPose();
        RenderSystem.disableBlend();
    }
}
