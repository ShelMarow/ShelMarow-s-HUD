package net.shelmarow.shel_hud.client.hud.element.elements;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.shelmarow.shel_hud.assets.HUDResourceLocation;
import net.shelmarow.shel_hud.client.hud.Anchor;
import net.shelmarow.shel_hud.client.hud.element.HUDElement;
import net.shelmarow.shel_hud.client.screen.PositionSettingScreen;
import net.shelmarow.shel_hud.config.HUDConfig;

public class MountHealthBar extends HUDElement {

    private float health = 20F;
    private float maxHealth = 20F;
    private float healthPercent = 1F;
    private float healthTransition = 1F;
    private long lastHealthSyncTime = 0L;


    public MountHealthBar() {
        width = 109F;
        height = 7F;
    }

    @Override
    public void setConfig() {
        HUDConfig.MOUNT_OFFSET_X.set((int) x);
        HUDConfig.MOUNT_OFFSET_Y.set((int) y);
        HUDConfig.MOUNT_SCALE.set((double) scale);
        HUDConfig.MOUNT_ANCHOR.set(anchor);
        HUDConfig.CLIENT_CONFIG.save();
    }

    @Override
    public void resetConfig() {
        HUDConfig.MOUNT_OFFSET_X.set(HUDConfig.MOUNT_OFFSET_X.getDefault());
        HUDConfig.MOUNT_OFFSET_Y.set(HUDConfig.MOUNT_OFFSET_Y.getDefault());
        HUDConfig.MOUNT_SCALE.set(HUDConfig.MOUNT_SCALE.getDefault());
        HUDConfig.MOUNT_ANCHOR.set(HUDConfig.MOUNT_ANCHOR.getDefault());
        HUDConfig.CLIENT_CONFIG.save();

        x = HUDConfig.MOUNT_OFFSET_X.get();
        y = HUDConfig.MOUNT_OFFSET_Y.get();
        scale = HUDConfig.MOUNT_SCALE.get().floatValue();
        anchor = HUDConfig.MOUNT_ANCHOR.get();
    }

    @Override
    public void init() {
        x = HUDConfig.MOUNT_OFFSET_X.get();
        y = HUDConfig.MOUNT_OFFSET_Y.get();
        scale = HUDConfig.MOUNT_SCALE.get().floatValue();
        anchor = HUDConfig.MOUNT_ANCHOR.get();
    }

    @Override
    public void tick() {
        if(!HUDConfig.ENABLE_MOUNT_BAR.get()) return;
        if(MC.player != null && MC.player.getVehicle() instanceof LivingEntity livingEntity) {
            health = livingEntity.getHealth();
            maxHealth = livingEntity.getMaxHealth();
            healthPercent = Mth.clamp(livingEntity.getHealth() / livingEntity.getMaxHealth(),0,1);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, float partialTick) {
        if(HUDConfig.ENABLE_MOUNT_BAR.get() && MC.player != null && MC.player.getVehicle() instanceof LivingEntity || MC.screen instanceof PositionSettingScreen) {
            RenderSystem.enableBlend();
            PoseStack poseStack = guiGraphics.pose();
            poseStack.pushPose();
            poseStack.translate(getRenderX(), getRenderY(), 0);
            poseStack.scale(scale, scale, scale);

            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 0, 0,0,149, 109,7,256,256);

            long currentTime = System.currentTimeMillis();
            float healthSpeed = healthPercent < healthTransition ? 2 : 4;
            healthTransition = Mth.approach(
                    healthTransition, healthPercent,
                    Math.max(
                            Math.abs(healthPercent - healthTransition) * healthSpeed * (currentTime - lastHealthSyncTime) / 1000L,
                            0.1F * (currentTime - lastHealthSyncTime) / 1000L
                    )
            );
            lastHealthSyncTime = currentTime;
            //过渡
            if(healthTransition > healthPercent){
                guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 1, 2,1,141, Math.round(100 * healthTransition),3,256,256);
                guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 1, 2,1,145, Math.round(100 * healthPercent),3,256,256);
            }
            else if(healthTransition <= healthPercent){

                float alpha = 1F;
                if(healthTransition < healthPercent){
                    alpha = 0.25F;
                }
                RenderSystem.setShaderColor(1,1,1, alpha);
                guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 1, 2,1,145, Math.round(100 * healthPercent),3,256,256);
                RenderSystem.setShaderColor(1,1,1,1);

                if(healthTransition < healthPercent){
                    guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 1, 2,1,145, Math.round(100 * healthTransition),3,256,256);
                }
            }

            //名称和血量
            Component name = Component.translatable("entity.minecraft.horse");
            if(MC.player != null && MC.player.getVehicle() instanceof LivingEntity livingEntity) {
                name = livingEntity.getDisplayName();
            }
            guiGraphics.drawString(MC.font, name,2,-MC.font.lineHeight - 1,0xFFFFFF, true);

            String healthText = "[" + String.format("%.0f", health) + "/" + String.format("%.0f", maxHealth) + "]";
            guiGraphics.drawString(MC.font, healthText,109 - MC.font.width(healthText),-MC.font.lineHeight - 1,0xFFFFFF, true);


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
