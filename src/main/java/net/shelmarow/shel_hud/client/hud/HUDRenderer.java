package net.shelmarow.shel_hud.client.hud;

import com.google.common.collect.Ordering;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.shelmarow.shel_hud.ShelMarowHUD;
import net.shelmarow.shel_hud.config.HUDConfig;
import net.shelmarow.shel_hud.utils.CustomFontRenderer;
import yesman.epicfight.client.ClientEngine;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.main.EpicFightMod;

import java.util.Collection;
import java.util.List;

@Mod.EventBusSubscriber(modid = ShelMarowHUD.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE,value = Dist.CLIENT)
public class HUDRenderer {
    private static final ResourceLocation HOT_BAR = ResourceLocation.fromNamespaceAndPath(ShelMarowHUD.MOD_ID, "textures/hud/hot_bar/hot_bar.png");
    private static final ResourceLocation PROGRESS_BAR = ResourceLocation.fromNamespaceAndPath(ShelMarowHUD.MOD_ID, "textures/hud/simple/hud_bar.png");

    private static final Minecraft mc = Minecraft.getInstance();


    private static boolean isMana = false;
    private static boolean isStamina = false;

    //填充的血量百分比
    private static float fillHealthPercent = 1;
    //伤害条百分比
    private static float damagePercent = 1;
    //伤害条同步速度
    private static final float damageSyncSpeed = 1F;
    //回复条同步速度
    private static final float healSyncSpeed = 2F;
    //时间戳
    private static long lastDamageTime = -1;
    private static long lastDamageSyncTime = 0;
    private static long lastHealthSyncTime = 0;



    @SubscribeEvent
    public static void onRenderGui(RenderGuiOverlayEvent.Pre event) {
        if(mc.player == null) return;
        if(HUDConfig.HUD_ENABLED.get() && HUDConfig.ENABLE_STATUS_BAR.get()) {
            // 取消默认的 HUD 渲染
            if (event.getOverlay() == VanillaGuiOverlay.PLAYER_HEALTH.type()) event.setCanceled(true);
            if(!isMana && event.getOverlay() == VanillaGuiOverlay.EXPERIENCE_BAR.type()) {
                event.setCanceled(true);
            }
            if(!isStamina && event.getOverlay() == VanillaGuiOverlay.FOOD_LEVEL.type()) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void commonRender(RenderGuiEvent.Pre event) {
        if(HUDConfig.HUD_ENABLED.get() && mc.player != null && !mc.player.isSpectator()) {
            if(HUDConfig.ENABLE_STATUS_BAR.get()) {
                if (HUDConfig.STATUS_BAR_TYPE.get() == HUDConfig.StatusBarType.SOUL_LIKE) {
                    renderSoulLikeType(event);
                } else if (HUDConfig.STATUS_BAR_TYPE.get() == HUDConfig.StatusBarType.SIMPLE) {
                    renderSimpleType(event);
                }
            }
            if(HUDConfig.ENABLE_HOTBAR.get()) {
                renderHotBar(event);
            }
        }
    }

    public static void renderSoulLikeType(RenderGuiEvent.Pre event) {
        if(mc.player == null || mc.screen instanceof ChatScreen && !HUDConfig.HUD_POSITION.get().isRightAligned() && HUDConfig.HUD_POSITION.get().isBottom()) return;

        GuiGraphics guiGraphics = event.getGuiGraphics();
        CustomFontRenderer cfr = new CustomFontRenderer(mc.font);

        float scale = HUDConfig.BAR_SCALE.get().floatValue();

        //渲染位置设置
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();

        int x = HUDConfig.BAR_OFFSET_X.get();
        int y = HUDConfig.BAR_OFFSET_Y.get();


        HUDConfig.HUDPosition position = HUDConfig.HUD_POSITION.get();
        if(position.isRightAligned()){
            x = screenWidth - x;
        }
        if(position.isBottom()){
            y = screenHeight - 64 - y;
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        PoseStack pose = event.getGuiGraphics().pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(scale, scale, 1F);


        if(position.isRightAligned()) {
            //反转
            pose.scale(-1,1,1);
        }

        /*
        * 绘制逻辑
        * 先根据总血量决定要绘制的像素长度，最低不超过尾段像素（例如生命值1，每点生命值为2px时，会绘制完整尾段，然后进行百分比填充）
        *
        *
        * */


        /*---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/

        //绘制耐力|饱食度
        //开始位置 x = 47, 中段结束位置 x = 112, 尾段 9px

        float staminaRatio = 0;
        int totalMaxStaminaPix = 0;

        int staminaMidPix = 65;
        int staminaTailPix = 5;

        if(ModList.get().isLoaded(EpicFightMod.MODID)){
            LocalPlayerPatch playerPatch = ClientEngine.getInstance().getPlayerPatch();
            if(playerPatch != null){
                staminaRatio = Mth.clamp(playerPatch.getStamina() / playerPatch.getMaxStamina(),0,1);
                totalMaxStaminaPix = Math.round(playerPatch.getMaxStamina() * HUDConfig.PIX_PER_STAMINA.get().floatValue());
                isStamina = true;
            }
        }
        else{
            totalMaxStaminaPix = Math.round(20 * HUDConfig.PIX_PER_STAMINA.get().floatValue());
            staminaRatio = mc.player.getFoodData().getFoodLevel() / 20F;
            isStamina = false;
        }

        totalMaxStaminaPix = Mth.clamp(totalMaxStaminaPix, staminaTailPix, HUDConfig.MAX_STAMINA_WIDTH.get());

        //背景
        int staminaParts = (totalMaxStaminaPix - staminaTailPix) / staminaMidPix;
        int staminaRest = (totalMaxStaminaPix - staminaTailPix) % staminaMidPix;
        //绘制中段
        for(int i = 0; i < staminaParts; i++){
            //绘制完整条
            guiGraphics.blit(SoulLikeRL.STAMINA_BG_FULL,47 + i * staminaMidPix,0,47,0,staminaMidPix + 1,64,192,64);
        }
        //绘制剩余的部分
        guiGraphics.blit(SoulLikeRL.STAMINA_BG_FULL,47 + staminaParts * staminaMidPix,0,47,0,staminaRest,64,192,64);
        //绘制尾段
        guiGraphics.blit(SoulLikeRL.STAMINA_BG_FULL,47 + staminaParts * staminaMidPix + staminaRest,0,112,0,9,64,192,64);

        //耐力条
        //绘制中段
        int staminaRenderPix = Math.round(staminaRatio * totalMaxStaminaPix);

        int staminaMidWidth = Mth.clamp(staminaRenderPix,0,totalMaxStaminaPix - staminaTailPix);
        staminaParts = staminaMidWidth / staminaMidPix;
        staminaRest = staminaMidWidth % staminaMidPix;

        for(int i = 0; i < staminaParts; i++){
            guiGraphics.blit(SoulLikeRL.STAMINA_BAR,47 + i * staminaMidPix,0,47,0,staminaMidPix + 1,64,192,64);
        }
        guiGraphics.blit(SoulLikeRL.STAMINA_BAR,47 + staminaParts * staminaMidPix,0,47,0,staminaRest,64,192,64);
        //绘制尾段
        if(staminaRenderPix > totalMaxStaminaPix - staminaTailPix){
            int tailWidth = Mth.clamp(staminaRenderPix - staminaMidWidth,0,staminaTailPix);
            guiGraphics.blit(SoulLikeRL.STAMINA_BAR,47 + staminaParts * staminaMidPix + staminaRest,0,112,0, tailWidth,64,192,64);

        }

        /*---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/

        //绘制魔力|经验值
        //起始位置 x = 50, 中段结束位置 x = 99, 尾段长度 14px

        float manaRatio;
        int totalMaxManaPix;

        int maxMana;
        int mana;

        int manaMidPix = 49;
        int manaTailPix = 6;


        if(ModList.get().isLoaded(IronsSpellbooks.MODID)){
            mana = ClientMagicData.getPlayerMana();
            maxMana = (int)mc.player.getAttributeValue(AttributeRegistry.MAX_MANA.get());
            manaRatio = Mth.clamp((float) mana / maxMana,0F,1F);
            totalMaxManaPix = Math.round(HUDConfig.PIX_PER_MANA.get().floatValue() * maxMana);
            isMana = true;
        }
        else{
            maxMana = mc.player.totalExperience;
            manaRatio = mc.player.experienceProgress;
            totalMaxManaPix = Math.round(HUDConfig.PIX_PER_MANA.get().floatValue() * (mc.player.experienceLevel * 8));
            isMana = false;
        }

        totalMaxManaPix = Mth.clamp(totalMaxManaPix, manaTailPix + 5, HUDConfig.MAX_MANA_WIDTH.get());

        int manaParts = (totalMaxManaPix - manaTailPix) / manaMidPix;
        int manaRest = (totalMaxManaPix - manaTailPix) % manaMidPix;

        for(int i = 0; i < manaParts; i++){
            guiGraphics.blit(SoulLikeRL.MANA_BG_FULL,50 + i * manaMidPix,0,50,0, manaMidPix + 1,64,192,64);
        }
        guiGraphics.blit(SoulLikeRL.MANA_BG_FULL,50 + manaParts * manaMidPix,0,50,0, manaRest,64,192,64);
        guiGraphics.blit(SoulLikeRL.MANA_BG_FULL,50 + totalMaxManaPix - manaTailPix,0,99,0, 14,64,192,64);


        int manaRenderPix = Math.round(manaRatio * totalMaxManaPix);

        int manaMidWidth = Mth.clamp(manaRenderPix,0,totalMaxManaPix - manaTailPix);
        manaParts = manaMidWidth / manaMidPix;
        manaRest = manaMidWidth % manaMidPix;

        for (int i = 0; i < manaParts; i++){
            guiGraphics.blit(isMana ? SoulLikeRL.MANA_BAR : SoulLikeRL.MANA_GREEN_BAR,50 + i * manaMidPix,0,50,0,manaMidPix + 1,64,192,64);
        }
        guiGraphics.blit(isMana ? SoulLikeRL.MANA_BAR : SoulLikeRL.MANA_GREEN_BAR,50 + manaParts * manaMidPix,0,50,0,manaRest,64,192,64);

        if(manaRenderPix > totalMaxManaPix - manaTailPix){
            int tailWidth = Mth.clamp(manaRenderPix - manaMidWidth,0,manaTailPix);
            guiGraphics.blit(isMana ? SoulLikeRL.MANA_BAR : SoulLikeRL.MANA_GREEN_BAR,50 + manaParts * manaMidPix + manaRest,0,99,0,tailWidth,64,192,64);
        }




        /*---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/



        //绘制血量
        //起始位置 x = 45, 中段结束位置 x = 110, 尾段长度 19px


        float healthRatio = 0;
        float healthShieldRatio = 0;
        int totalMaxHealthPix = 0;

        int healthMidPix = 65;
        int healthTailPix = 13;



        float maxHealth = mc.player.getMaxHealth();
        float health = Mth.clamp(mc.player.getHealth(),0,maxHealth);
        float healthShield = mc.player.getAbsorptionAmount();

        healthRatio = Mth.clamp(health / (maxHealth + healthShield),0,1);
        healthShieldRatio = Mth.clamp((health + healthShield) / (maxHealth + healthShield),0,1);

        totalMaxHealthPix = Mth.clamp(Math.round(HUDConfig.PIX_PER_HEALTH.get().floatValue() * maxHealth), healthTailPix, HUDConfig.MAX_HEALTH_WIDTH.get());

        int healthParts = (totalMaxHealthPix - healthTailPix) / healthMidPix;
        int healthRest = (totalMaxHealthPix - healthTailPix) % healthMidPix;

        for(int i = 0; i < healthParts; i++){
            guiGraphics.blit(SoulLikeRL.HEALTH_BG_FULL,45 + i * healthMidPix,0,45,0,healthMidPix + 1,64,192,64);
        }
        guiGraphics.blit(SoulLikeRL.HEALTH_BG_FULL,45 + healthParts * healthMidPix,0,45,0,healthRest,64,192,64);
        guiGraphics.blit(SoulLikeRL.HEALTH_BG_FULL,45 + totalMaxHealthPix - healthTailPix,0,110,0,19,64,192,64);



        //当前时间
        long currentTime = System.currentTimeMillis();

        if(mc.screen != null && mc.isPaused()){
            lastDamageSyncTime = System.currentTimeMillis();
            lastHealthSyncTime = lastDamageSyncTime;
        }

        damagePercent = Mth.clamp(damagePercent,0,1);
        fillHealthPercent = Mth.clamp(fillHealthPercent,0,1);

        //血量降低-绘制和调整白条填充
        if(damagePercent > healthRatio){

            if(currentTime - lastDamageTime > 250){
                if(lastDamageTime == -1){
                    lastDamageTime = System.currentTimeMillis();
                }
                else{
                    damagePercent = Mth.approach(damagePercent,healthRatio,damageSyncSpeed*(currentTime - lastDamageSyncTime)/1000);
                    if(damagePercent == healthRatio) lastDamageTime = -1;
                }
            }

            int whiteRenderPix = Math.round(totalMaxHealthPix * damagePercent);
            int whiteMidWidth = Mth.clamp(whiteRenderPix,0,totalMaxHealthPix - healthTailPix);
            healthParts = whiteMidWidth / healthMidPix;
            healthRest = whiteMidWidth  % healthMidPix;
            //绘制白条
            for(int i = 0; i < healthParts; i++){
                guiGraphics.blit(SoulLikeRL.HEALTH_DAMAGE_BAR,45 + i * healthMidPix,0,45,0,healthMidPix + 1,64,192,64);
            }
            guiGraphics.blit(SoulLikeRL.HEALTH_DAMAGE_BAR,45 + healthParts * healthMidPix,0,45,0,healthRest,64,192,64);

            if(whiteRenderPix > totalMaxHealthPix - healthTailPix){
                int tailWidth = Mth.clamp(whiteRenderPix - whiteMidWidth,0,healthTailPix);
                guiGraphics.blit(SoulLikeRL.HEALTH_DAMAGE_BAR,45 + healthParts * healthMidPix + healthRest,0,110,0,tailWidth,64,192,64);
            }

        }
        else if(damagePercent < healthRatio){
            damagePercent = healthRatio;
        }
        lastDamageSyncTime = currentTime;


        //绘制血量护盾
        if(mc.player.getAbsorptionAmount() > 0) {
            int shieldRenderPix = Math.round(totalMaxHealthPix * healthShieldRatio);
            int shieldMidWidth = Mth.clamp(shieldRenderPix,0,totalMaxHealthPix - healthTailPix);
            healthParts = shieldMidWidth / healthMidPix;
            healthRest = shieldMidWidth  % healthMidPix;

            //绘制盾条
            for(int i = 0; i < healthParts; i++){
                guiGraphics.blit(SoulLikeRL.HEALTH_SHIELD_BAR,45 + i * healthMidPix,0,45,0,healthMidPix + 1,64,192,64);
            }
            guiGraphics.blit(SoulLikeRL.HEALTH_SHIELD_BAR,45 + healthParts * healthMidPix,0,45,0,healthRest,64,192,64);

            if(shieldRenderPix > totalMaxHealthPix - healthTailPix){
                int tailWidth = Mth.clamp(shieldRenderPix - shieldMidWidth,0,healthTailPix);
                guiGraphics.blit(SoulLikeRL.HEALTH_SHIELD_BAR,45 + healthParts * healthMidPix + healthRest,0,110,0,tailWidth,64,192,64);
            }

        }

        //血量增加-绘制绿色回复值，调整红色血量填充
        if(healthRatio > fillHealthPercent){
            fillHealthPercent = Mth.approach(fillHealthPercent,healthRatio,healSyncSpeed*(currentTime - lastHealthSyncTime)/1000);

            int healRenderPix = Math.round(totalMaxHealthPix * healthRatio);
            int healMidWidth = Mth.clamp(healRenderPix,0,totalMaxHealthPix - healthTailPix);
            healthParts = healMidWidth / healthMidPix;
            healthRest = healMidWidth  % healthMidPix;

            //绘制绿条
            for(int i = 0; i < healthParts; i++){
                guiGraphics.blit(SoulLikeRL.HEALTH_HEAL_BAR,45 + i * healthMidPix,0,45,0,healthMidPix + 1,64,192,64);
            }
            guiGraphics.blit(SoulLikeRL.HEALTH_HEAL_BAR,45 + healthParts * healthMidPix,0,45,0,healthRest,64,192,64);

            if(healRenderPix > totalMaxHealthPix - healthTailPix){
                int tailWidth = Mth.clamp(healRenderPix - healMidWidth,0,healthTailPix);
                guiGraphics.blit(SoulLikeRL.HEALTH_HEAL_BAR,45 + healthParts * healthMidPix + healthRest,0,110,0,tailWidth,64,192,64);
            }


        }
        else if(healthRatio < fillHealthPercent){
            fillHealthPercent = healthRatio;
        }
        lastHealthSyncTime = currentTime;


        /*----------------------------------------------------------------------------------------------------------------------------------*/


        //绘制血条
        //根据总长度进行区分
        int healthRenderPix = Math.round(totalMaxHealthPix * fillHealthPercent);

        int healthMidWidth = Mth.clamp(healthRenderPix,0,totalMaxHealthPix - healthTailPix);
        healthParts = healthMidWidth / healthMidPix;
        healthRest = healthMidWidth  % healthMidPix;

        for(int i = 0; i < healthParts; i++){
            guiGraphics.blit(SoulLikeRL.HEALTH_BAR,45 + i * healthMidPix,0,45,0,healthMidPix + 1,64,192,64);
        }
        guiGraphics.blit(SoulLikeRL.HEALTH_BAR,45 + healthParts * healthMidPix,0,45,0,healthRest,64,192,64);

        if(healthRenderPix > totalMaxHealthPix - healthTailPix){
            int tailWidth = Mth.clamp(healthRenderPix - healthMidWidth,0,healthTailPix);
            guiGraphics.blit(SoulLikeRL.HEALTH_BAR,45 + healthParts * healthMidPix + healthRest,0,110,0,tailWidth,64,192,64);
        }


        //绘制左侧图标
        guiGraphics.blit(SoulLikeRL.MAIN_ICON_LIGHT,0,0,0,0,192,64,192,64);



        //绘制文字
        String name = mc.player.getName().getString();
        String healthValue = "HP [" + String.format("%.1f",health) + "/" + String.format("%.1f",maxHealth) + "]";
        String expLevel = "" + mc.player.experienceLevel;

        int nameX = 50;
        int healthTextX = Math.max(totalMaxHealthPix + 50 - mc.font.width(healthValue), nameX + mc.font.width(name) + 10);
        int expX = 36;
        int expY = 28;

        if(position.isRightAligned()){
            pose.scale(-1,1,1);
            nameX =  -nameX - mc.font.width(name);
            healthTextX = -healthTextX - mc.font.width(healthValue);
            expX = -expX;
        }

        if(HUDConfig.SHOW_TEXT.get() == HUDConfig.ShowText.NAME || HUDConfig.SHOW_TEXT.get() == HUDConfig.ShowText.NAME_AND_VALUE) {
            cfr.drawString(guiGraphics, name, nameX, 12, 0xFFFFFF,true, 1);
        }

        if(HUDConfig.SHOW_TEXT.get() == HUDConfig.ShowText.VALUE || HUDConfig.SHOW_TEXT.get() == HUDConfig.ShowText.NAME_AND_VALUE) {
            cfr.drawString(guiGraphics, healthValue, healthTextX, 12, 0xFFFFFF, true, 1);
        }

        if(HUDConfig.SHOW_TEXT.get() != HUDConfig.ShowText.NONE) {
            cfr.drawCenterString(guiGraphics, expLevel, expX + 1, expY, 0, false,1);
            cfr.drawCenterString(guiGraphics, expLevel, expX - 1, expY, 0, false,1);
            cfr.drawCenterString(guiGraphics, expLevel, expX, expY + 1, 0, false,1);
            cfr.drawCenterString(guiGraphics, expLevel, expX, expY - 1, 0, false,1);
            cfr.drawCenterString(guiGraphics, expLevel, expX, expY, 8453920, false,1);
        }

        //绘制buff图标
        Collection<MobEffectInstance> collection = mc.player.getActiveEffects();
        MobEffectTextureManager mobeffecttexturemanager = mc.getMobEffectTextures();
        int xOffset = 0;
        for(MobEffectInstance mobeffectinstance : Ordering.natural().reverse().sortedCopy(collection)) {
            MobEffect mobeffect;
            if (mobeffectinstance != null && mobeffectinstance.isVisible()) {
                mobeffect = mobeffectinstance.getEffect();
                TextureAtlasSprite textureatlassprite = mobeffecttexturemanager.get(mobeffect);
                guiGraphics.blit(50 + xOffset,40,0,12,12,textureatlassprite);
                xOffset += 12;
            }
        }

        pose.popPose();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();

    }

    public static void renderSimpleType(RenderGuiEvent.Pre event) {
        if(mc.player == null || mc.screen instanceof ChatScreen && !HUDConfig.HUD_POSITION.get().isRightAligned() && HUDConfig.HUD_POSITION.get().isBottom()) return;

        GuiGraphics guiGraphics = event.getGuiGraphics();
        CustomFontRenderer cfr = new CustomFontRenderer(mc.font);

        float scale = HUDConfig.BAR_SCALE.get().floatValue();
        int textureSizeHeight = 512;
        int textureSizeWidth = 512;
        int healthBarWidth = 244;
        int healthBarHeight = 12;
        int manaBarWidth = 196;
        int manaBarHeight = 8;
        int staminaBarWidth = 148;
        int staminaBarHeight = 8;

        float maxHealth = mc.player.getMaxHealth();
        float health = Mth.clamp(mc.player.getHealth(),0,maxHealth);
        float healthShield = mc.player.getAbsorptionAmount();

        //血量百分比
        float healthPercent = Mth.clamp(health / (maxHealth + healthShield),0,1);
        //血量护盾百分比
        float healthShieldPercent = Mth.clamp((healthShield + health) / (maxHealth + healthShield),0,1);

        int totalHealthWidth = Mth.clamp(Math.round(HUDConfig.PIX_PER_HEALTH.get().floatValue() * maxHealth),6, HUDConfig.MAX_HEALTH_WIDTH.get());

        //渲染位置设置
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();

        int x = HUDConfig.BAR_OFFSET_X.get();
        int y = HUDConfig.BAR_OFFSET_Y.get() + 12;

        HUDConfig.HUDPosition position = HUDConfig.HUD_POSITION.get();
        if(position.isRightAligned()){
            x = screenWidth - x;
        }
        if(position.isBottom()){
            y = screenHeight - healthBarHeight - y;
        }

        //文字
        String name = mc.player.getName().getString();
        String firstText = "HP [" + String.format("%.1f",health) + "/" + String.format("%.1f",maxHealth) + "]";



        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();

        PoseStack pose = event.getGuiGraphics().pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(scale, scale, 1F);

        int valueX = 0;
        int valueTX = 0;
        int namePos = 0;

        if(position.isRightAligned()) {
            namePos -= mc.font.width(name);
            valueX -= totalHealthWidth;
        }
        else{
            valueX += totalHealthWidth - mc.font.width(firstText);
        }

        if(valueX < namePos+mc.font.width(name) + 5){
            valueX = namePos + mc.font.width(name) + 5;
        }


        if(HUDConfig.SHOW_TEXT.get() == HUDConfig.ShowText.NAME || HUDConfig.SHOW_TEXT.get() == HUDConfig.ShowText.NAME_AND_VALUE) {
            cfr.drawString(guiGraphics, name, namePos, -9, 0xFFFFFF,true, 1);
        }

        if(HUDConfig.SHOW_TEXT.get() == HUDConfig.ShowText.VALUE || HUDConfig.SHOW_TEXT.get() == HUDConfig.ShowText.NAME_AND_VALUE) {
            cfr.drawString(guiGraphics, firstText, valueX, -9, 0xFFFFFF, true, 1);
        }


        if(position.isRightAligned()) {
            //反转
            pose.scale(-1,1,1);
        }



        /*-----绘制血条背景-----------------------------------------------------------------------------------------------------------------------------*/

        //头
        guiGraphics.blit(
                PROGRESS_BAR,
                0, 0,
                healthBarWidth,0,
                3,healthBarHeight,
                textureSizeWidth, textureSizeHeight
        );

        //中段
        int ml = totalHealthWidth - 6;
        int bgOffsetX = 3;

        while (ml > 0){
            guiGraphics.blit(
                    PROGRESS_BAR,
                    bgOffsetX, 0,
                    healthBarWidth + 3,0,
                    Math.min(ml,238), healthBarHeight,
                    textureSizeWidth, textureSizeHeight
            );
            bgOffsetX += 238;
            ml -= 238;
        }

        //尾
        guiGraphics.blit(
                PROGRESS_BAR,
                 bgOffsetX + ml, 0,
                healthBarWidth + 241,0,
                3,healthBarHeight,
                textureSizeWidth, textureSizeHeight
        );


        /*------绘制血量变化过渡条----------------------------------------------------------------------------------------------------------------------------*/

        //当前时间
        long currentTime = System.currentTimeMillis();

        if(mc.screen != null && mc.screen.isPauseScreen()){
            lastDamageSyncTime = System.currentTimeMillis();
            lastHealthSyncTime = lastDamageSyncTime;
        }

        //血量降低-绘制和调整白条填充
        if(damagePercent > healthPercent){

            if(currentTime - lastDamageTime > 250){
                if(lastDamageTime == -1){
                    lastDamageTime = System.currentTimeMillis();
                }
                else{
                    damagePercent = Mth.approach(damagePercent,healthPercent,damageSyncSpeed*(currentTime - lastDamageSyncTime)/1000);
                    if(damagePercent == healthPercent) lastDamageTime = -1;
                }
            }

            int drawWhiteWidth = Math.round(totalHealthWidth * damagePercent);

            //绘制头部（0 ~ 3）
            guiGraphics.blit(
                    PROGRESS_BAR,
                    0, 0,
                    0, healthBarHeight,
                    Math.min(drawWhiteWidth, 3), healthBarHeight,
                    textureSizeWidth, textureSizeHeight
            );

            //绘制中段（3 ~ 最大值 - 3）
            int hOffsetX = 3;
            int mwl = drawWhiteWidth - 3 - Math.max(drawWhiteWidth - (totalHealthWidth - 3),0);
            while (mwl > 0){
                guiGraphics.blit(
                        PROGRESS_BAR,
                        hOffsetX, 0,
                        3, healthBarHeight,
                        Math.min(mwl,238), healthBarHeight,
                        textureSizeWidth, textureSizeHeight
                );
                hOffsetX += 238;
                mwl -= 238;
            }

            //绘制尾部(最大值 - 3 ~ 最大值)
            if(drawWhiteWidth > totalHealthWidth - 3){
                guiGraphics.blit(
                        PROGRESS_BAR,
                        hOffsetX + mwl, 0,
                        healthBarWidth - 3, healthBarHeight,
                        Math.min(drawWhiteWidth - (totalHealthWidth - 3),3), healthBarHeight,
                        textureSizeWidth, textureSizeHeight
                );
            }

            //guiGraphics.blit(PROGRESS_BAR, 0, 0, 0, healthBarHeight, Math.round(healthBarWidth * damagePercent), healthBarHeight, textureSizeWidth, textureSizeHeight);

        }
        else if(damagePercent < healthPercent){
            damagePercent = healthPercent;
        }
        lastDamageSyncTime = currentTime;


        //绘制血量护盾
        if(healthShield > 0) {
            int drawShieldWidth = Math.round(totalHealthWidth * healthShieldPercent);

            //绘制头部（0 ~ 3）
            guiGraphics.blit(
                    PROGRESS_BAR,
                    0, 0,
                    0, 2*healthBarHeight,
                    Math.min(drawShieldWidth, 3), healthBarHeight,
                    textureSizeWidth, textureSizeHeight
            );

            //绘制中段（3 ~ 最大值 - 3）
            int hOffsetX = 3;
            int mhl = drawShieldWidth - 3 - Math.max(drawShieldWidth - (totalHealthWidth - 3),0);
            while (mhl > 0){
                guiGraphics.blit(
                        PROGRESS_BAR,
                        hOffsetX, 0,
                        3, 2*healthBarHeight,
                        Math.min(mhl,238), healthBarHeight,
                        textureSizeWidth, textureSizeHeight
                );
                hOffsetX += 238;
                mhl -= 238;
            }

            //绘制尾部(最大值 - 3 ~ 最大值)
            if(drawShieldWidth > totalHealthWidth - 3){
                guiGraphics.blit(
                        PROGRESS_BAR,
                        hOffsetX + mhl, 0,
                        healthBarWidth - 3, 2*healthBarHeight,
                        Math.min(drawShieldWidth - (totalHealthWidth - 3),3), healthBarHeight,
                        textureSizeWidth, textureSizeHeight
                );
            }
            //guiGraphics.blit(PROGRESS_BAR, 0, 0, 0, 2*healthBarHeight, Math.round(healthBarWidth * healthShieldPercent),healthBarHeight, textureSizeWidth, textureSizeHeight);
        }

        //血量增加-绘制绿色回复值，调整红色血量填充
        if(healthPercent > fillHealthPercent){
            fillHealthPercent = Mth.approach(fillHealthPercent,healthPercent,healSyncSpeed*(currentTime - lastHealthSyncTime)/1000);


            int drawGreenWidth = Math.round(totalHealthWidth * healthPercent);

            //绘制头部（0 ~ 3）
            guiGraphics.blit(
                    PROGRESS_BAR,
                    0, 0,
                    0, 3*healthBarHeight,
                    Math.min(drawGreenWidth, 3), healthBarHeight,
                    textureSizeWidth, textureSizeHeight
            );

            //绘制中段（3 ~ 最大值 - 3）
            int hOffsetX = 3;
            int mgl = drawGreenWidth - 3 - Math.max(drawGreenWidth - (totalHealthWidth - 3),0);
            while (mgl > 0){
                guiGraphics.blit(
                        PROGRESS_BAR,
                        hOffsetX, 0,
                        3, 3*healthBarHeight,
                        Math.min(mgl,238), healthBarHeight,
                        textureSizeWidth, textureSizeHeight
                );
                hOffsetX += 238;
                mgl -= 238;
            }

            //绘制尾部(最大值 - 3 ~ 最大值)
            if(drawGreenWidth > totalHealthWidth - 3){
                guiGraphics.blit(
                        PROGRESS_BAR,
                        hOffsetX + mgl, 0,
                        healthBarWidth - 3, 3*healthBarHeight,
                        Math.min(drawGreenWidth - (totalHealthWidth - 3),3), healthBarHeight,
                        textureSizeWidth, textureSizeHeight
                );
            }

            //guiGraphics.blit(PROGRESS_BAR, 0,0, 0,3*healthBarHeight, Math.round(healthBarWidth * healthPercent),healthBarHeight, textureSizeWidth, textureSizeHeight);

        }
        else if(healthPercent < fillHealthPercent){
            fillHealthPercent = healthPercent;
        }
        lastHealthSyncTime = currentTime;


        /*----------------------------------------------------------------------------------------------------------------------------------*/


        //绘制血条
        //根据总长度进行区分
        int drawHealthWidth = Math.round(totalHealthWidth * fillHealthPercent);

        //绘制头部（0 ~ 3）
        guiGraphics.blit(
                PROGRESS_BAR,
                0, 0,
                0, 0,
                Math.min(drawHealthWidth, 3), healthBarHeight,
                textureSizeWidth, textureSizeHeight
        );

        //绘制中段（3 ~ 最大值 - 3）
        int hOffsetX = 3;
        int mhl = drawHealthWidth - 3 - Math.max(drawHealthWidth - (totalHealthWidth - 3),0);
        while (mhl > 0){
            guiGraphics.blit(
                    PROGRESS_BAR,
                    hOffsetX, 0,
                    3, 0,
                    Math.min(mhl,238), healthBarHeight,
                    textureSizeWidth, textureSizeHeight
            );
            hOffsetX += 238;
            mhl -= 238;
        }

        //绘制尾部(最大值 - 3 ~ 最大值)
        if(drawHealthWidth > totalHealthWidth - 3){
            guiGraphics.blit(
                    PROGRESS_BAR,
                    hOffsetX + mhl, 0,
                    healthBarWidth - 3, 0,
                    Math.min(drawHealthWidth - (totalHealthWidth - 3),3), healthBarHeight,
                    textureSizeWidth, textureSizeHeight
            );
        }

        /*----------------------------------------------------------------------------------------------------------------------------------*/

        int exBarYOffset = 0;
        float manaPercent = 0;
        int totalManaWidth = 0;
        //绘制铁魔法魔力条
        if(ModList.get().isLoaded(IronsSpellbooks.MODID)){
            int maxMana = (int)mc.player.getAttributeValue(AttributeRegistry.MAX_MANA.get());
            int mana = ClientMagicData.getPlayerMana();
            manaPercent = Mth.clamp((float) mana / maxMana,0F,1F);
            totalManaWidth = Mth.clamp(Math.round(HUDConfig.PIX_PER_MANA.get().floatValue() * maxMana),6, HUDConfig.MAX_MANA_WIDTH.get());
            isMana = true;
        }
        else{
            manaPercent = mc.player.experienceProgress;
            totalManaWidth = Math.round(HUDConfig.PIX_PER_MANA.get().floatValue() * (mc.player.experienceLevel * 8));
            isMana = false;
        }

        totalManaWidth = Mth.clamp(totalManaWidth, 6, HUDConfig.MAX_MANA_WIDTH.get());
        int drawManaWidth = Math.round(totalManaWidth * manaPercent);

        //绘制魔力条
        //背景
        //绘制头部（0 ~ 3）
        guiGraphics.blit(
                PROGRESS_BAR,
                0, healthBarHeight - 1,
                healthBarWidth,healthBarHeight,
                3, manaBarHeight,
                textureSizeWidth, textureSizeHeight
        );

        //绘制中段（3 ~ 最大值 - 3）
        int mOffsetX = 3;
        int mml = totalManaWidth - 6;
        while (mml > 0){
            guiGraphics.blit(
                    PROGRESS_BAR,
                    mOffsetX, healthBarHeight - 1,
                    healthBarWidth + 3,healthBarHeight,
                    Math.min(mml,190), manaBarHeight,
                    textureSizeWidth, textureSizeHeight
            );
            mOffsetX += 190;
            mml -= 190;
        }

        //绘制尾部(最大值 - 3 ~ 最大值)
        guiGraphics.blit(
                PROGRESS_BAR,
                mOffsetX + mml, healthBarHeight - 1,
                healthBarWidth + manaBarWidth - 3, healthBarHeight,
                3, manaBarHeight,
                textureSizeWidth, textureSizeHeight
        );

        //绘制头部（0 ~ 3）
        guiGraphics.blit(
                PROGRESS_BAR,
                0, healthBarHeight - 1,
                0, 4*healthBarHeight + (isMana ? 0 : 8),
                Math.min(drawManaWidth, 3), manaBarHeight,
                textureSizeWidth, textureSizeHeight
        );

        //绘制中段（3 ~ 最大值 - 3）
        int mmOffsetX = 3;
        int mgl = drawManaWidth - 3 - Math.max(drawManaWidth - (totalManaWidth - 3),0);
        while (mgl > 0){
            guiGraphics.blit(
                    PROGRESS_BAR,
                    mmOffsetX, healthBarHeight - 1,
                    3, 4*healthBarHeight + (isMana ? 0 : 8),
                    Math.min(mgl,190), manaBarHeight,
                    textureSizeWidth, textureSizeHeight
            );
            mmOffsetX += 190;
            mgl -= 190;
        }

        //绘制尾部(最大值 - 3 ~ 最大值)
        if(drawManaWidth > totalManaWidth - 3){
            guiGraphics.blit(
                    PROGRESS_BAR,
                    mmOffsetX + mgl, healthBarHeight - 1,
                    manaBarWidth - 3, 4*healthBarHeight + (isMana ? 0 : 8),
                    Math.min(drawManaWidth - (totalManaWidth - 3),3), manaBarHeight,
                    textureSizeWidth, textureSizeHeight

            );
        }

        exBarYOffset += 7;
        /*----------------------------------------------------------------------------------------------------------------------------------*/

        //绘制耐力条
        float staminaPercent = 0;
        int totalStaminaWidth = 0;

        if(ModList.get().isLoaded(EpicFightMod.MODID)){
            LocalPlayerPatch playerPatch = ClientEngine.getInstance().getPlayerPatch();
            if (playerPatch != null) {
                float maxStamina = playerPatch.getMaxStamina();
                float stamina = playerPatch.getStamina();
                //耐力百分比
                staminaPercent = Mth.clamp(stamina / maxStamina,0,1);
                totalStaminaWidth = Mth.clamp(Math.round(HUDConfig.PIX_PER_STAMINA.get().floatValue() * maxStamina),6, HUDConfig.MAX_STAMINA_WIDTH.get());
                isStamina = true;
            }
        }
        else{
            totalStaminaWidth = Math.round(20 * HUDConfig.PIX_PER_STAMINA.get().floatValue());
            staminaPercent = mc.player.getFoodData().getFoodLevel() / 20F;
            isStamina = false;
        }

        totalStaminaWidth = Mth.clamp(totalStaminaWidth, 6, HUDConfig.MAX_STAMINA_WIDTH.get());
        int drawStaminaWidth = Math.round(totalStaminaWidth * staminaPercent);

        //绘制头部（0 ~ 3）
        guiGraphics.blit(
                PROGRESS_BAR,
                0, healthBarHeight - 1 + exBarYOffset,
                healthBarWidth,healthBarHeight + manaBarHeight,
                3, staminaBarHeight,
                textureSizeWidth, textureSizeHeight
        );

        //绘制中段（3 ~ 最大值 - 3）
        mOffsetX = 3;
        int msl = totalStaminaWidth - 6;
        while (msl > 0){
            guiGraphics.blit(
                    PROGRESS_BAR,
                    mOffsetX, healthBarHeight - 1 + exBarYOffset,
                    healthBarWidth + 3,healthBarHeight + manaBarHeight,
                    Math.min(msl,142), staminaBarHeight,
                    textureSizeWidth, textureSizeHeight
            );
            mOffsetX += 142;
            msl -= 142;
        }

        //绘制尾部(最大值 - 3 ~ 最大值)
        guiGraphics.blit(
                PROGRESS_BAR,
                mOffsetX + msl, healthBarHeight - 1 + exBarYOffset,
                healthBarWidth + staminaBarWidth - 3,healthBarHeight + manaBarHeight,
                3, staminaBarHeight,
                textureSizeWidth, textureSizeHeight
        );



        //绘制头部（0 ~ 3）
        guiGraphics.blit(
                PROGRESS_BAR,
                0, healthBarHeight - 1 + exBarYOffset,
                0, 4*healthBarHeight + 2*manaBarHeight,
                Math.min(drawStaminaWidth, 3), staminaBarHeight,
                textureSizeWidth, textureSizeHeight
        );

        //绘制中段（3 ~ 最大值 - 3）
        int msOffsetX = 3;
        int msgl = drawStaminaWidth - 3 - Math.max(drawStaminaWidth - (totalStaminaWidth - 3),0);
        while (msgl > 0){
            guiGraphics.blit(
                    PROGRESS_BAR,
                    msOffsetX, healthBarHeight - 1 + exBarYOffset,
                    3, 4*healthBarHeight + 2*manaBarHeight,
                    Math.min(msgl,142), staminaBarHeight,
                    textureSizeWidth, textureSizeHeight
            );
            msOffsetX += 142;
            msgl -= 142;
        }

        //绘制尾部(最大值 - 3 ~ 最大值)
        if(drawStaminaWidth > totalStaminaWidth - 3){
            guiGraphics.blit(
                    PROGRESS_BAR,
                    msOffsetX + msgl, healthBarHeight - 1 + exBarYOffset,
                    staminaBarWidth - 3, 4*healthBarHeight + 2*manaBarHeight,
                    Math.min(drawStaminaWidth - (totalStaminaWidth - 3),3), staminaBarHeight,
                    textureSizeWidth, textureSizeHeight

            );
        }


        int expX = 2;
        int expY = 28;
        String expLevel = "[" + mc.player.experienceLevel + "]";

        if(HUDConfig.SHOW_TEXT.get() != HUDConfig.ShowText.NONE) {
            cfr.drawString(guiGraphics, expLevel, expX + 1, expY, 0, false,1);
            cfr.drawString(guiGraphics, expLevel, expX - 1, expY, 0, false,1);
            cfr.drawString(guiGraphics, expLevel, expX, expY + 1, 0, false,1);
            cfr.drawString(guiGraphics, expLevel, expX, expY - 1, 0, false,1);
            cfr.drawString(guiGraphics, expLevel, expX, expY, 8453920, false,1);
        }

        //绘制buff图标
        Collection<MobEffectInstance> collection = mc.player.getActiveEffects();
        MobEffectTextureManager mobeffecttexturemanager = mc.getMobEffectTextures();
        int xOffset = 0;
        for(MobEffectInstance mobeffectinstance : Ordering.natural().reverse().sortedCopy(collection)) {
            MobEffect mobeffect;
            if (mobeffectinstance != null && mobeffectinstance.isVisible()) {
                mobeffect = mobeffectinstance.getEffect();
                TextureAtlasSprite textureatlassprite = mobeffecttexturemanager.get(mobeffect);
                guiGraphics.blit(expX + mc.font.width(expLevel) + 5 + xOffset,expY,0,12,12,textureatlassprite);
                xOffset += 12;
            }
        }

        pose.popPose();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void renderHotBar(RenderGuiEvent.Pre event) {
        HUDConfig.HUDPosition position = HUDConfig.HUD_POSITION.get();

        if(mc.player == null || mc.screen instanceof ChatScreen && (HUDConfig.HOTBAR_AVOID.get() && !position.isBottom() && position.isRightAligned() ||
                        !HUDConfig.HOTBAR_AVOID.get() && !position.isBottom() && !position.isRightAligned() ||
                        position.isBottom() && position.isRightAligned())
        )return;

        GuiGraphics guiGraphics = event.getGuiGraphics();
        Inventory inv = mc.player.getInventory();

        int selected = inv.selected;
        int prev = (selected + 8) % 9;
        int next = (selected + 1) % 9;

        ItemStack prevStack = inv.getItem(prev);
        ItemStack currentStack = inv.getItem(selected);
        ItemStack nextStack = inv.getItem(next);
        ItemStack offhand = mc.player.getOffhandItem();

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        int backgroundWidth = 160;
        int backgroundHeight = 112;

        float bgScale = HUDConfig.HOTBAR_SCALE.get().floatValue() * 0.65F;
        float itemScale = 2.5F * bgScale;

        //起始位置
        int x = HUDConfig.HOTBAR_OFFSET_X.get();
        int y = screenHeight - backgroundHeight + HUDConfig.HOTBAR_OFFSET_Y.get();

        if(HUDConfig.HOTBAR_AVOID.get() && !position.isBottom() && !position.isRightAligned() ||
                !HUDConfig.HOTBAR_AVOID.get() && !position.isBottom() && position.isRightAligned() ||
                position.isBottom() && !position.isRightAligned()){
            x = screenWidth - backgroundWidth + x;
        }

        PoseStack pose = guiGraphics.pose();
        // 渲染背景框
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(bgScale, bgScale, 1F);

        guiGraphics.blit(HOT_BAR, 0, 0, 0, 0, backgroundWidth, backgroundHeight,
                backgroundWidth, backgroundHeight);

        // 图标偏移量
        int posX1 = 6;
        int posY1 = 36;
        int posX2 = 60;
        int posY2 = 6;
        int posX3 = 60;
        int posY3 = 66;
        int posX4 = 114;
        int posY4 = 36;

        // 渲染物品
        //左
        renderScaledItem(guiGraphics,offhand,posX1, posY1,itemScale / bgScale);
        //上
        if(ModList.get().isLoaded(IronsSpellbooks.MODID)){
            renderISSSpell(guiGraphics,posX2, posY2,itemScale / bgScale);
        }
        else {
            renderScaledItem(guiGraphics,prevStack,posX2, posY2,itemScale / bgScale);
        }
        //下
        renderScaledItem(guiGraphics,nextStack,posX3,posY3,itemScale / bgScale);
        //右
        renderScaledItem(guiGraphics,currentStack,posX4,posY4,itemScale / bgScale);

        pose.popPose();
    }

    private static void renderScaledItem(GuiGraphics guiGraphics,  ItemStack stack, int x, int y, float scale) {
        PoseStack pose = guiGraphics.pose();
        pose.pushPose(); pose.translate(x, y, 0);
        pose.scale(scale, scale, 1);
        guiGraphics.renderItem(stack, 0, 0);
        guiGraphics.renderItemDecorations(mc.font, stack, 0, 0);
        pose.popPose();
    }

    private static void renderISSSpell(GuiGraphics guiGraphics, int x, int y, float scale){
        PoseStack pose = guiGraphics.pose();
        pose.pushPose(); pose.translate(x, y, 0);
        pose.scale(scale, scale, 1);

        SpellSelectionManager ssm = ClientMagicData.getSpellSelectionManager();
        List<SpellData> spells = ssm.getAllSpells().stream().map((slot) -> slot.spellData).toList();
        if(!spells.isEmpty()){

            ResourceLocation spell = spells.get(ssm.getSelectionIndex()).getSpell().getSpellIconResource();
            guiGraphics.blit(spell,0, 0,0,0,16,16,16,16);

            float f = ClientMagicData.getCooldownPercent(spells.get(ssm.getSelectionIndex()).getSpell());
            if(f > 0) {
                RenderSystem.enableBlend();

                ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "textures/gui/icons.png");
                int pixels = (int) (16.0F * f + 1.0F);
                guiGraphics.blit(texture, 0, -pixels + 16, 47, 87, 16, pixels);

                RenderSystem.disableBlend();
            }
        }

        pose.popPose();
    }

}
