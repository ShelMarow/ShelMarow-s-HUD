package net.shelmarow.shel_hud.client.hud.element.elements;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.TotemFinder;
import com.alrex.parcool.ParCool;
import com.alrex.parcool.common.capability.IStamina;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.ModList;
import net.shelmarow.low_core.LowCore;
import net.shelmarow.low_core.world.capability.attribute.ManaHandler;
import net.shelmarow.shel_hud.assets.HUDResourceLocation;
import net.shelmarow.shel_hud.client.hud.ExpBarType;
import net.shelmarow.shel_hud.client.hud.FoodBarType;
import net.shelmarow.shel_hud.client.hud.element.HUDElement;
import net.shelmarow.shel_hud.config.HUDConfig;
import org.joml.Matrix4f;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.main.EpicFightMod;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class PlayerStatusBar extends HUDElement {

    private final int textureWidth = 256;
    private final int textureHeight = 256;

    private FoodBarType foodbartype = FoodBarType.FOOD;
    private int maxFoodLength = 256;
    private int food = 20;
    private int foodValue = 20;
    private float foodRenderPercent = 1F;
    private float foodTransition = 1F;
    private long lastFoodSyncTime = 0;

    private ExpBarType expBarType = ExpBarType.EXP;
    private int maxExpLength = 256;
    private int expLevel = 0;
    private float expRenderPercent = 1F;
    private int lastExpLevel = 0;
    private float expTransition = 1F;
    private long lastExpSyncTime = 0;


    //最大血条长度
    private int maxHealthLength = 256;
    //真实血量
    private float healthPercent = 1F;
    //伤害吸收
    private float absorptionPercent = 0F;
    //过渡血量（受伤、回复时运动的血条）
    private float healthTransition = 1F;
    //上一次受伤的血量
    private float damageHealth = 0F;
    //等待多久开始过渡白条
    private int witheWaitTick = 0;
    //上一次同步的时间
    private long lastHealthSyncTime = 0;
    //过渡速度
    private float healthTransitionSpeed = 2F;
    //低血量闪烁
    private float blinkPhase = 0F;
    private long lastBlinkTime = 0;

    public PlayerStatusBar() {
        width = 256 + 64F;
        height = 64F;
    }

    @Override
    public void setConfig(){
        HUDConfig.BAR_OFFSET_X.set((int) x);
        HUDConfig.BAR_OFFSET_Y.set((int) y);
        HUDConfig.BAR_SCALE.set((double) scale);
        HUDConfig.BAR_ANCHOR.set(anchor);
        HUDConfig.CLIENT_CONFIG.save();
    }

    @Override
    public void resetConfig(){
        HUDConfig.BAR_OFFSET_X.set(HUDConfig.BAR_OFFSET_X.getDefault());
        HUDConfig.BAR_OFFSET_Y.set(HUDConfig.BAR_OFFSET_Y.getDefault());
        HUDConfig.BAR_SCALE.set(HUDConfig.BAR_SCALE.getDefault());
        HUDConfig.BAR_ANCHOR.set(HUDConfig.BAR_ANCHOR.getDefault());
        HUDConfig.CLIENT_CONFIG.save();

        x = HUDConfig.BAR_OFFSET_X.get();
        y = HUDConfig.BAR_OFFSET_Y.get();
        scale = HUDConfig.BAR_SCALE.get().floatValue();
        anchor = HUDConfig.BAR_ANCHOR.get();
    }

    @Override
    public void init() {
        x = HUDConfig.BAR_OFFSET_X.get();
        y = HUDConfig.BAR_OFFSET_Y.get();
        scale = HUDConfig.BAR_SCALE.get().floatValue();
        anchor = HUDConfig.BAR_ANCHOR.get();
    }

    @Override
    public void tick() {
        if(!HUDConfig.ENABLE_STATUS_BAR.get()) return;
        LocalPlayer player = MC.player;
        if (player == null) {
            return;
        }

        //饱食度
        food = player.getFoodData().getFoodLevel();
        foodRenderPercent = food / 20F;
        float perFood = HUDConfig.PIX_PER_STAMINA.get().floatValue();
        float totalFood = 20 * perFood;

        if(HUDConfig.FOOD_BAR_TYPE.get() == FoodBarType.EPIC_FIGHT_STAMINA && ModList.get().isLoaded(EpicFightMod.MODID)){
            foodbartype = FoodBarType.EPIC_FIGHT_STAMINA;
            LocalPlayerPatch playerPatch = EpicFightCapabilities.getLocalPlayerPatch(MC.player);
            if(playerPatch != null){
                float stamina = playerPatch.getStamina();
                float maxStamina = playerPatch.getMaxStamina();
                foodRenderPercent = stamina / maxStamina;
                totalFood = maxStamina * perFood;
            }
        }
        else if(HUDConfig.FOOD_BAR_TYPE.get() == FoodBarType.PARCOOL && ModList.get().isLoaded(ParCool.MOD_ID)){
            foodbartype = FoodBarType.PARCOOL;
            IStamina stamina = IStamina.get(MC.player);
            if(stamina != null){
                int maxStamina = stamina.getActualMaxStamina();
                foodRenderPercent = (float)stamina.get() / (float) maxStamina;
                totalFood = (maxStamina / 100F) * perFood;
            }
        }
        else {
            foodbartype = FoodBarType.FOOD;
            foodValue = 0;
            ItemStack itemStack = MC.player.getItemInHand(MC.player.getUsedItemHand());
            FoodProperties foodProperties = itemStack.getItem().getFoodProperties(itemStack, MC.player);
            if (foodProperties != null) {
                foodValue = foodProperties.getNutrition();
            }
        }

        foodRenderPercent = Mth.clamp(foodRenderPercent, 0, 1);

        maxFoodLength = Math.round(Mth.clamp(totalFood, 20, HUDConfig.MAX_STAMINA_WIDTH.get()));



        //经验条
        expLevel = player.experienceLevel;
        expRenderPercent = player.experienceProgress;
        float perExp = HUDConfig.PIX_PER_EXP.get().floatValue();
        float totalExp = lastExpLevel * perExp;

        if(HUDConfig.EXP_BAR_TYPE.get() == ExpBarType.LOW_CORE && ModList.get().isLoaded(LowCore.MOD_ID)){
            expBarType = ExpBarType.LOW_CORE;
            float maxMana = ManaHandler.getMaxMana(player);
            float currentMana = ManaHandler.getCurrentMana(player);
            expRenderPercent = currentMana / maxMana;
            totalExp = maxMana * perExp;
        }
        else if(HUDConfig.EXP_BAR_TYPE.get() == ExpBarType.GOETY_MANA && ModList.get().isLoaded(Goety.MOD_ID)){
            expBarType = ExpBarType.GOETY_MANA;
            ItemStack stack = TotemFinder.FindTotem(MC.player);
            int soulEnergy = 0;
            int soulEnergyTotal = MainConfig.MaxSouls.get();
            if (SEHelper.getSEActive(MC.player)) {
                soulEnergy = SEHelper.getSESouls(MC.player);
                soulEnergyTotal = MainConfig.MaxArcaSouls.get();
            } else if (!stack.isEmpty() && stack.getTag() != null) {
                soulEnergy = ITotem.currentSouls(stack);
                if (stack.getTag().contains("Max Souls")) {
                    soulEnergyTotal = ITotem.maximumSouls(stack);
                }
            }
            expRenderPercent = (float) soulEnergy / soulEnergyTotal;
            totalExp = soulEnergyTotal * perExp;
        }
        else if(HUDConfig.EXP_BAR_TYPE.get() == ExpBarType.IRON_SPELL_MANA && ModList.get().isLoaded(IronsSpellbooks.MODID)){
            expBarType = ExpBarType.IRON_SPELL_MANA;
            int playerMana = ClientMagicData.getPlayerMana();
            float maxMana = (float) player.getAttributeValue(AttributeRegistry.MAX_MANA.get());
            expRenderPercent = playerMana / maxMana;
            totalExp = maxMana * perExp;
        }
        else {
            expBarType = ExpBarType.EXP;
            if(expLevel > lastExpLevel){
                expRenderPercent += 1F;
            }
            else if(expLevel < lastExpLevel){
                expRenderPercent -= 1F;
            }
        }
        maxExpLength = Math.round(Mth.clamp(totalExp, 20, HUDConfig.MAX_MANA_WIDTH.get()));


        //血条
        float maxHealth = player.getMaxHealth();
        float health = player.getHealth();
        float absorption = player.getAbsorptionAmount();
        healthPercent = Mth.clamp(health / (maxHealth + absorption), 0, 1);
        absorptionPercent = Mth.clamp(absorption / (maxHealth + absorption), 0, 1);

        float perHealth = HUDConfig.PIX_PER_HEALTH.get().floatValue();
        float totalHealth = maxHealth * perHealth;
        maxHealthLength = Math.round(Mth.clamp(totalHealth, 24, HUDConfig.MAX_HEALTH_WIDTH.get()));


        //伤害条等待
        int totalWaitTick = 20;
        if (damageHealth > healthPercent) {
            damageHealth = healthPercent;
            if (witheWaitTick > 0) {
                witheWaitTick = totalWaitTick;
            }
        } else if (damageHealth != healthPercent) {
            damageHealth = healthPercent;
        }

        if (healthTransition == healthPercent) {
            witheWaitTick = totalWaitTick;
        } else if (healthTransition > healthPercent && witheWaitTick > 0) {
            witheWaitTick--;
        } else if (healthTransition < healthPercent && witheWaitTick != 0) {
            witheWaitTick = 0;
        }
    }

    @Override
    public boolean shouldRender(){
        return !MC.options.renderDebug && MC.player != null && !MC.player.isSpectator() && HUDConfig.ENABLE_STATUS_BAR.get();
    }

    @Override
    public void render(GuiGraphics guiGraphics, float partialTick) {
        RenderSystem.enableBlend();
        renderClassic(guiGraphics, partialTick);
        RenderSystem.disableBlend();
    }

    @Override
    public float getRenderX() {
        return x + getAnchorX();
    }

    @Override
    public float getRenderY() {
        return y + getAnchorY();
    }

    public void renderClassic(GuiGraphics guiGraphics, float partialTick) {

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(getRenderX(), getRenderY(), 0);
        poseStack.scale(scale, scale, scale);


        long currentTime = System.currentTimeMillis();
        renderFood(guiGraphics, currentTime);
        renderExp(guiGraphics, currentTime);
        renderHealth(guiGraphics, currentTime);

        //左侧主图标
        guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 0, 0, 64, 0, 64, 60, textureWidth, textureHeight);
        float flash = getHealthFlashAlpha();
        RenderSystem.setShaderColor(1, 1, 1, flash);
        guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 0, 0, 0, 0, 64, 60, textureWidth, textureHeight);
        RenderSystem.setShaderColor(1, 1, 1, 1);

        //经验数字
        String levelNum = "" + (expBarType == ExpBarType.EXP ? lastExpLevel : expLevel);
        int halfLength = MC.font.width(levelNum) / 2;
        guiGraphics.drawString(MC.font, levelNum, 36 + 1 - halfLength, 28, 0x000000, false);
        guiGraphics.drawString(MC.font, levelNum, 36 - 1 - halfLength, 28, 0, false);
        guiGraphics.drawString(MC.font, levelNum, 36 - halfLength, 28 + 1, 0, false);
        guiGraphics.drawString(MC.font, levelNum, 36 - halfLength, 28 - 1, 0, false);
        guiGraphics.drawString(MC.font, levelNum, 36 - halfLength, 28, 8453920, false);


        LocalPlayer player = MC.player;
        //名字
        int nameX = 50;
        String name = "Player";
        if(HUDConfig.DISPLAY_NAME.get()){
            int color = 0xFFFFFF;
            if (player != null) {
                name = player.getName().getString();
                color = player.isCreative() ? 0xFFD700 : color;
            }
            guiGraphics.drawString(MC.font, name, nameX, 12, color,true);
        }

        if(HUDConfig.DISPLAY_HEALTH_VALUE.get()){
            //血量
            float health = 20;
            float maxHealth = 20;
            if(player != null) {
                health = player.getHealth();
                maxHealth = player.getMaxHealth();
            }
            String healthValue = "HP [" + String.format("%.1f", health) + "/" + String.format("%.1f",maxHealth) + "]";
            int healthX = Math.max(maxHealthLength + 45 - MC.font.width(healthValue), nameX + MC.font.width(name) + 10);
            guiGraphics.drawString(MC.font, healthValue, healthX, 12, 0xFFFFFF,true);
        }

        //药水效果
        if(player != null) {
            Collection<MobEffectInstance> collection = player.getActiveEffects();
            MobEffectTextureManager mobeffecttexturemanager = MC.getMobEffectTextures();

            //排序：增益在前，负面在后
            List<MobEffectInstance> sortedEffects = new ArrayList<>(collection);
            sortedEffects.sort((e1, e2) -> {
                MobEffectCategory cat1 = e1.getEffect().getCategory();
                MobEffectCategory cat2 = e2.getEffect().getCategory();

                if (cat1 == MobEffectCategory.BENEFICIAL && cat2 == MobEffectCategory.HARMFUL) {
                    return -1;
                } else if (cat1 == MobEffectCategory.HARMFUL && cat2 == MobEffectCategory.BENEFICIAL) {
                    return 1;
                }
                return 0;
            });

            int xOffset = 2;
            int yOffset = 0;
            int count = 0;
            for(MobEffectInstance mobeffectinstance : sortedEffects) {
                if (mobeffectinstance != null) {
                    MobEffect mobeffect = mobeffectinstance.getEffect();
                    TextureAtlasSprite textureatlassprite = mobeffecttexturemanager.get(mobeffect);
                    guiGraphics.blit(50 + xOffset,40 + yOffset,0,12,12,textureatlassprite);

                    poseStack.pushPose();
                    poseStack.translate(50 + xOffset + 6,40 + yOffset + 12,0);
                    poseStack.scale(0.75F,0.75F,0.75F);

                    int duration = mobeffectinstance.getDuration();
                    float time = duration * 0.05F;
                    int m = (int) (time / 60);
                    int s = (int) (time % 60);

                    String timeText = String.format("%d:%02d", m, s);
                    if (m > 99 || time < 0) {
                        timeText = "∞";
                    }
                    int textOffset = -MC.font.width(timeText) / 2;
                    guiGraphics.drawString(MC.font, timeText, textOffset + 1, 0, 0, false);
                    guiGraphics.drawString(MC.font, timeText, textOffset - 1, 0, 0, false);
                    guiGraphics.drawString(MC.font, timeText, textOffset, 1, 0, false);
                    guiGraphics.drawString(MC.font, timeText, textOffset, -1, 0, false);
                    guiGraphics.drawString(MC.font, timeText, textOffset, 0, mobeffect.getCategory() == MobEffectCategory.HARMFUL ? 0xDD3333 : 0xFFFFFF, false);

                    poseStack.popPose();

                    xOffset += 18;
                    count++;
                    if(count % 16 == 0){
                        xOffset = 2;
                        yOffset += 18;
                    }
                }
            }
        }

        poseStack.popPose();
    }

    private void renderFood(GuiGraphics guiGraphics, long currentTime) {
        //饱食度背景
        guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 47, 32, 0, 128, maxFoodLength - 4, 7, textureWidth, textureHeight);
        guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 47 + maxFoodLength - 4, 32, 174, 12, 8, 7, textureWidth, textureHeight);


        //饱食度
        foodTransition = Mth.approach(foodTransition, foodRenderPercent, Math.max(
                Math.abs(foodRenderPercent - foodTransition) * 2F * (currentTime - lastFoodSyncTime) / 1000L,
                0.15F * (currentTime - lastFoodSyncTime) / 1000L
        ));
        lastFoodSyncTime = currentTime;


        if(foodbartype == FoodBarType.FOOD){
            //饱食度
            enableScaledScissor(guiGraphics,47, 33,47 + Math.round(maxFoodLength * foodTransition), 33 + 4);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 47, 33, 0, 116, maxFoodLength - 4, 4, textureWidth, textureHeight);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 47 + maxFoodLength - 4, 33, 174, 0, 4, 4, textureWidth, textureHeight);
            guiGraphics.disableScissor();

            //手中食物可恢复的饱食度
            enableScaledScissor(guiGraphics,47, 33,47 + Math.round(maxFoodLength * (foodTransition + foodValue / 20F)), 33 + 4);
            RenderSystem.setShaderColor(1,1,1,0.25F);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 47, 33, 0, 116, maxFoodLength - 4, 4, textureWidth, textureHeight);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 47 + maxFoodLength - 4, 33, 174, 0, 4, 4, textureWidth, textureHeight);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            guiGraphics.disableScissor();
        }
        //过渡耐力值
        else {
            //消耗时，变为半透明，额外渲染不透明的真实值
            float alpha = 1F;
            if(foodRenderPercent < foodTransition){
                alpha = 0.5F;
            }
            enableScaledScissor(guiGraphics,47, 33,47 + Math.round(maxFoodLength * foodTransition), 33 + 4);
            RenderSystem.setShaderColor(1,1,1,alpha);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 47, 33, 0, 116, maxFoodLength - 4, 4, textureWidth, textureHeight);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 47 + maxFoodLength - 4, 33, 174, 0, 4, 4, textureWidth, textureHeight);
            RenderSystem.setShaderColor(1,1,1,1);
            guiGraphics.disableScissor();


            if(foodRenderPercent < foodTransition){
                enableScaledScissor(guiGraphics,47, 33,47 + Math.round(maxFoodLength * foodRenderPercent), 33 + 4);
                RenderSystem.setShaderColor(1,1,1,1);
                guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 47, 33, 0, 116, maxFoodLength - 4, 4, textureWidth, textureHeight);
                guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 47 + maxFoodLength - 4, 33, 174, 0, 4, 4, textureWidth, textureHeight);
                RenderSystem.setShaderColor(1,1,1,1);
                guiGraphics.disableScissor();
            }
        }
    }

    private void renderExp(GuiGraphics guiGraphics, long currentTime) {
        //经验条背景
        guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 50, 27, 0, 107, maxExpLength - 5, 7, textureWidth, textureHeight);
        guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 50 + maxExpLength - 5, 27, 156, 15, 13, 7, textureWidth, textureHeight);

        //经验条
        expTransition = Mth.approach(expTransition, expRenderPercent, Math.max(
                Math.abs(expRenderPercent - expTransition) * 2F * (currentTime - lastExpSyncTime) / 1000L,
                0.05F * (currentTime - lastExpSyncTime) / 1000L
        ));
        if(expBarType == ExpBarType.EXP){
            if(expTransition > 1F){
                expTransition = 0F;
                expRenderPercent -= 1F;
                lastExpLevel = expLevel;
            }
            else if(expTransition < 0F){
                expTransition = 1F;
                expRenderPercent += 1F;
                lastExpLevel = expLevel;
            }
        }
        lastExpSyncTime = currentTime;

        if(expBarType == ExpBarType.EXP){
            enableScaledScissor(guiGraphics,50, 29, 50 + Math.round(maxExpLength * expTransition), 29 + 3);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 50, 29, 0, 92 + 5, maxExpLength - 5, 3, textureWidth, textureHeight);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 50 + maxExpLength - 5, 29, 156, 5, 5, 3, textureWidth, textureHeight);
            guiGraphics.disableScissor();
        }
        else{
            float alpha = 1F;
            if(expRenderPercent < expTransition){
                alpha = 0.35F;
            }
            enableScaledScissor(guiGraphics,50, 29, 50 + Math.round(maxExpLength * expTransition), 29 + 3);
            RenderSystem.setShaderColor(1,1,1,alpha);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 50, 29, 0, 92, maxExpLength - 5, 3, textureWidth, textureHeight);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 50 + maxExpLength - 5, 29, 156, 0, 5, 3, textureWidth, textureHeight);
            RenderSystem.setShaderColor(1,1,1,1);
            guiGraphics.disableScissor();

            if(expRenderPercent < expTransition){
                enableScaledScissor(guiGraphics,50, 29, 50 + Math.round(maxExpLength * expRenderPercent), 29 + 3);
                guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 50, 29, 0, 92, maxExpLength - 5, 3, textureWidth, textureHeight);
                guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 50 + maxExpLength - 5, 29, 156, 0, 5, 3, textureWidth, textureHeight);
                guiGraphics.disableScissor();
            }
        }
    }

    private void renderHealth(GuiGraphics guiGraphics, long currentTime) {
        //过渡速度
        float healthSpeed = healthPercent < healthTransition ? healthTransitionSpeed : 2 * healthTransitionSpeed;
        if (witheWaitTick <= 0) {
            healthTransition = Mth.approach(
                    healthTransition, healthPercent,
                    Math.max(
                            Math.abs(healthPercent - healthTransition) * healthSpeed * (currentTime - lastHealthSyncTime) / 1000L,
                            0.1F * (currentTime - lastHealthSyncTime) / 1000L
                    )
            );
        }
        lastHealthSyncTime = currentTime;

        //血条背景
        guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 45, 21, 0, 82, maxHealthLength - 12, 8, textureWidth, textureHeight);
        guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 45 + maxHealthLength - 12, 21, 133, 21, 18, 8, textureWidth, textureHeight);

        //生命值小于过渡生命值时，显示血量材质
        if (healthTransition >= healthPercent) {
            if (healthTransition > healthPercent) {
                //过渡伤害白条
                enableScaledScissor(guiGraphics,45, 22, 45 + Math.round(maxHealthLength * healthTransition), 22 + 5);
                guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 45, 22, 0, 61 + 7, maxHealthLength - 12, 5, textureWidth, textureHeight);
                guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 45 + maxHealthLength - 12, 22, 133, 7, 12, 5, textureWidth, textureHeight);
                guiGraphics.disableScissor();
            }

            drawHealthBar(guiGraphics, healthPercent, MC.player);
        }

        //生命值大于过渡生命值时，显示回复材质
        if (healthTransition < healthPercent) {
            //半透明实际血条
            enableScaledScissor(guiGraphics,45, 22, 45 + Math.round(maxHealthLength * healthPercent), 22 + 5);
            RenderSystem.setShaderColor(1F, 1F, 1F, 0.25F);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 45, 22, 0, 61, maxHealthLength - 12, 5, textureWidth, textureHeight);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 45 + maxHealthLength - 12, 22, 133, 0, 12, 5, textureWidth, textureHeight);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            guiGraphics.disableScissor();

            //过渡回复血条
            drawHealthBar(guiGraphics, healthTransition, MC.player);
        }
    }

    private void drawHealthBar(GuiGraphics guiGraphics, float healthPercent, Player player) {

        float r = 1F;
        float g = 1F;
        float b = 1F;
        float a = 1F;
        float v = 0F;
        if (player != null) {
            Gui.HeartType heartType = Gui.HeartType.forPlayer(player);
            switch (heartType) {
                case POISIONED -> {
                    r = 0.35F;
                    g = 0.15F;
                    b = 0.65F;
                    v = 14;
                }
                case WITHERED -> {
                    r = 0.43F;
                    g = 0.35F;
                    b = 0.23F;
                    v = 14;
                }
                case FROZEN -> {
                    r = 0F;
                    v = 14;
                }
            }
        }

        //伤害吸收
        if (absorptionPercent > 0) {
            int round = Math.round(maxHealthLength * (this.healthPercent + absorptionPercent));
            enableScaledScissor(guiGraphics,45, 22, 45 + round, 22 + 5);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 45, 22, 0, 61 + 14, maxHealthLength - 12, 5, textureWidth, textureHeight);
            guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 45 + (maxHealthLength - 12), 22, 133, 14, 12, 5, textureWidth, textureHeight);
            guiGraphics.disableScissor();
        }


        //血条
        enableScaledScissor(guiGraphics,45, 22, 45 + Math.round(maxHealthLength * healthPercent), 22 + 5);
        RenderSystem.setShaderColor(r, g, b, a);
        guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 45, 22, 0, 61 + v, maxHealthLength - 12, 5, textureWidth, textureHeight);
        guiGraphics.blit(HUDResourceLocation.Classic.TEXTURE, 45 + (maxHealthLength - 12), 22, 133, v, 12, 5, textureWidth, textureHeight);
        RenderSystem.setShaderColor(r, g, b, a);
        guiGraphics.disableScissor();
    }

    private void enableScaledScissor(GuiGraphics guiGraphics, int x1, int y1, int x2, int y2) {
        Matrix4f matrix = guiGraphics.pose().last().pose();

        float offsetX = matrix.m30();
        float offsetY = matrix.m31();

        float scaleX = matrix.m00();
        float scaleY = matrix.m11();

        int sx1 = Math.round(offsetX + x1 * scaleX);
        int sy1 = Math.round(offsetY + y1 * scaleY);
        int sx2 = Math.round(offsetX + x2 * scaleX);
        int sy2 = Math.round(offsetY + y2 * scaleY);

        guiGraphics.enableScissor(sx1, sy1, sx2, sy2);
    }

    public float getHealthFlashAlpha() {

        long current = System.currentTimeMillis();

        if (lastBlinkTime == 0) {
            lastBlinkTime = current;
        }

        long delta = current - lastBlinkTime;
        lastBlinkTime = current;
        float step;

        if (healthPercent < 0.5F) {
            float lowFactor = Mth.clamp((0.5F - healthPercent) / (0.5F - 0.1F), 0F, 1F);
            float period = Mth.lerp(lowFactor, 3000F, 500F);
            step = delta / period;
        } else {
            step = delta / 3000F;
        }

        blinkPhase += step;

        if (healthPercent < 0.5F) {
            blinkPhase %= 1F;
        } else if (blinkPhase > 1F) {
            blinkPhase = 1F;
        }

        if (blinkPhase < 0.5F) {
            return Mth.clamp(1F - blinkPhase * 2F, 0F, 1F);
        } else {
            return Mth.clamp((blinkPhase - 0.5F) * 2F, 0F, 1F);
        }
    }
}
