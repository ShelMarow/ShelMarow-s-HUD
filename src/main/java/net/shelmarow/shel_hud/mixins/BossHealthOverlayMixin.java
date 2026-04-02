package net.shelmarow.shel_hud.mixins;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.shelmarow.shel_hud.client.BossBarHeightData;
import net.shelmarow.shel_hud.config.HUDConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;
import java.util.Map;
import java.util.UUID;

@Mixin(value = BossHealthOverlay.class, priority = 0)
public abstract class BossHealthOverlayMixin {


    @Shadow
    protected abstract void drawBar(GuiGraphics pGuiGraphics, int pX, int pY, BossEvent pBossEvent);

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    Map<UUID, LerpingBossEvent> events;

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;guiWidth()I"
            )
    )
    private void updateDataMap(GuiGraphics pGuiGraphics, CallbackInfo ci){
        if(HUDConfig.HUD_ENABLED.get()) {
            BossBarHeightData.updateMap(events.keySet());
        }
    }



    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/client/ForgeHooksClient;onCustomizeBossEventProgress(Lnet/minecraft/client/gui/GuiGraphics;Lcom/mojang/blaze3d/platform/Window;Lnet/minecraft/client/gui/components/LerpingBossEvent;III)Lnet/minecraftforge/client/event/CustomizeGuiOverlayEvent$BossEventProgress;"
            ),remap = false
    )
    private CustomizeGuiOverlayEvent.BossEventProgress tryChangeRenderY(GuiGraphics guiGraphics, Window window, LerpingBossEvent bossInfo, int x, int y, int increment){
        int yOffset = 0;
        if(HUDConfig.HUD_ENABLED.get()){
            if(BossBarHeightData.isRecorded(bossInfo.getId())){
                yOffset = HUDConfig.BOSS_BAR_Y_OFFSET.get();
                if (HUDConfig.BOSS_BAR_INVERT.get()) {
                    y = guiGraphics.guiHeight() - y;
                    yOffset += BossBarHeightData.getHeight(bossInfo.getId());
                    yOffset = -yOffset;
                }
            }
            else{
                yOffset = -5000;
            }
        }
        return ForgeHooksClient.onCustomizeBossEventProgress(guiGraphics,window,bossInfo,x,y + yOffset,increment);
    }


    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/client/event/CustomizeGuiOverlayEvent$BossEventProgress;getIncrement()I"
            ),
            remap = false
    )
    private int recordHeightData(CustomizeGuiOverlayEvent.BossEventProgress instance){
        if(HUDConfig.HUD_ENABLED.get()) {
            BossBarHeightData.recordHeight(instance.getBossEvent().getId(), instance.getIncrement());
        }
        return instance.getIncrement();
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/BossHealthOverlay;drawBar(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/BossEvent;)V"
            )
    )
    private void redirectDrawBar(BossHealthOverlay instance, GuiGraphics pGuiGraphics, int pX, int pY, BossEvent pBossEvent) {
        int yOffset = 0;
        if(HUDConfig.HUD_ENABLED.get()){
            if(BossBarHeightData.isRecorded(pBossEvent.getId())){
                yOffset = HUDConfig.BOSS_BAR_Y_OFFSET.get();
                if (HUDConfig.BOSS_BAR_INVERT.get()) {
                    pY = pGuiGraphics.guiHeight() - pY;
                    yOffset += BossBarHeightData.getHeight(pBossEvent.getId());
                    yOffset = -yOffset;
                }
            }
            else{
                yOffset = -5000;
            }
        }
        this.drawBar(pGuiGraphics,pX,pY + yOffset,pBossEvent);
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I"
            )
    )
    private int redirectDrawString(GuiGraphics instance, Font pFont, Component pText, int pX, int pY, int pColor) {
        int yOffset = 0;
        if(HUDConfig.HUD_ENABLED.get()){
            yOffset = HUDConfig.BOSS_BAR_Y_OFFSET.get();
            if (HUDConfig.BOSS_BAR_INVERT.get()) {
                pY = instance.guiHeight() - 9 - pY;
                yOffset += 19 + 9;
                yOffset = -yOffset;
            }
        }
        return instance.drawString(this.minecraft.font,pText,pX,pY + yOffset,pColor);
    }
}
