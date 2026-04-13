package net.shelmarow.shel_hud.event;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.shelmarow.shel_hud.ShelMarowHUD;
import net.shelmarow.shel_hud.client.hud.renderer.MainHUDRenderer;

@Mod.EventBusSubscriber(modid = ShelMarowHUD.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientEvent {

    @SubscribeEvent
    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("shelmarow_hud_renderer", MainHUDRenderer.getInstance());
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        MainHUDRenderer.getInstance().init();
    }
}
