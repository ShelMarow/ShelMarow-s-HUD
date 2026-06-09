package net.shelmarow.shel_hud.client.hud.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.shelmarow.shel_hud.ShelMarowHUD;
import net.shelmarow.shel_hud.client.hud.element.HUDElement;
import net.shelmarow.shel_hud.client.hud.element.elements.MountHealthBar;
import net.shelmarow.shel_hud.client.hud.element.elements.PlayerStatusBar;
import net.shelmarow.shel_hud.client.hud.element.elements.PlayerStatusInfo;
import net.shelmarow.shel_hud.client.hud.element.elements.WaterBreathBar;
import net.shelmarow.shel_hud.client.screen.PositionSettingScreen;
import net.shelmarow.shel_hud.config.HUDConfig;

import java.util.HashMap;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ShelMarowHUD.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class MainHUDRenderer implements IGuiOverlay {
    private static final MainHUDRenderer INSTANCE = new MainHUDRenderer();
    private static final Map<String, HUDElement> elements = new HashMap<>();

    public static MainHUDRenderer getInstance() {
        return INSTANCE;
    }

    public void init() {
        elements.put("StatusBar", new PlayerStatusBar());
        elements.put("StatusInfo", new PlayerStatusInfo());
        elements.put("WaterBreathBar", new WaterBreathBar());
        elements.put("MountHealthBar", new MountHealthBar());
    }

    public void reflashElements(){
        for (HUDElement element : elements.values()) {
            element.init();
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiOverlayEvent.Pre event) {
        if(HUDConfig.HUD_ENABLED.get()){
            if(HUDConfig.ENABLE_STATUS_BAR.get()){
                //取消原UI渲染
                if (event.getOverlay() == VanillaGuiOverlay.POTION_ICONS.type()) {
                    event.setCanceled(true);
                }
                if (event.getOverlay() == VanillaGuiOverlay.PLAYER_HEALTH.type()) {
                    event.setCanceled(true);
                }
            }
            if(HUDConfig.ENABLE_STATUS_INFO.get()){
                if (event.getOverlay() == VanillaGuiOverlay.ARMOR_LEVEL.type()) {
                    event.setCanceled(true);
                }
                if (event.getOverlay() == VanillaGuiOverlay.FOOD_LEVEL.type()) {
                    event.setCanceled(true);
                }
                if (event.getOverlay() == VanillaGuiOverlay.EXPERIENCE_BAR.type()) {
                    event.setCanceled(true);
                }
            }
            if(HUDConfig.ENABLE_AIR_BAR.get()){
                if(event.getOverlay() == VanillaGuiOverlay.AIR_LEVEL.type()){
                    event.setCanceled(true);
                }
            }
            if(HUDConfig.ENABLE_MOUNT_BAR.get()){
                if(event.getOverlay() == VanillaGuiOverlay.MOUNT_HEALTH.type()){
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if(HUDConfig.HUD_ENABLED.get()){
            //一些UI计算逻辑
            for(HUDElement element : elements.values()) {
                element.tick();
            }
        }
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        if(HUDConfig.HUD_ENABLED.get() && !(Minecraft.getInstance().screen instanceof PositionSettingScreen)){
            //渲染所有HUDElement
            for(HUDElement element : elements.values()) {
                if(element.shouldRender()){
                    element.render(guiGraphics, partialTick);
                }
            }
        }
    }

    public Map<String,HUDElement> getElements(){
        return elements;
    }

}
