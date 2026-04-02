package net.shelmarow.shel_hud;

import com.mojang.logging.LogUtils;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.shelmarow.shel_hud.config.HUDConfig;
import net.shelmarow.shel_hud.client.gui.HUDConfigScreen;
import org.slf4j.Logger;

@Mod(ShelMarowHUD.MOD_ID)
public class ShelMarowHUD {
    public static final String MOD_ID = "shelmarow_hud";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ShelMarowHUD(FMLJavaModLoadingContext context){
        IEventBus modEventBus = context.getModEventBus();
        MinecraftForge.EVENT_BUS.register(this);

        context.registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,() ->
                        new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) ->
                                new HUDConfigScreen(parent)
                        )
        );
        
        context.registerConfig(ModConfig.Type.CLIENT, HUDConfig.CLIENT_CONFIG, "shelmarow_hud_client.toml");
    }

}
