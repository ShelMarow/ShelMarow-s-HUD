package net.shelmarow.shel_hud.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.shelmarow.shel_hud.client.hud.ExpBarType;
import net.shelmarow.shel_hud.client.hud.FoodBarType;
import net.shelmarow.shel_hud.client.hud.renderer.MainHUDRenderer;
import net.shelmarow.shel_hud.config.HUDConfig;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class CompatSettingScreen extends Screen {
    private final Screen parent;

    public CompatSettingScreen(Screen parent) {
        super(Component.translatable("shelmarow_hud.config.compat_setting"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();

        int centerX = this.width / 2;
        int topY = 40;
        int bottomY = this.height - 25;

        ExpBarType[] expBarTypes = ExpBarType.values();
        Component expBarType = HUDConfig.EXP_BAR_TYPE.get().getName();
        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.exp_compat").append(expBarType), b->{
            int index = (HUDConfig.EXP_BAR_TYPE.get().ordinal() + 1) % expBarTypes.length;
            HUDConfig.EXP_BAR_TYPE.set(expBarTypes[index]);
            HUDConfig.EXP_BAR_TYPE.save();
            MainHUDRenderer.getInstance().reflashElements();
            b.setMessage(Component.translatable("shelmarow_hud.config.exp_compat").append(expBarTypes[index].getName()));
        }).bounds(centerX - 160 - 10, topY, 160, 20).build());

        FoodBarType[] foodBarTypes = FoodBarType.values();
        Component foodBarType = HUDConfig.FOOD_BAR_TYPE.get().getName();
        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.food_compat").append(foodBarType), b->{
            int index = (HUDConfig.FOOD_BAR_TYPE.get().ordinal() + 1) % foodBarTypes.length;
            HUDConfig.FOOD_BAR_TYPE.set(foodBarTypes[index]);
            HUDConfig.FOOD_BAR_TYPE.save();
            MainHUDRenderer.getInstance().reflashElements();
            b.setMessage(Component.translatable("shelmarow_hud.config.food_compat").append(foodBarTypes[index].getName()));
        }).bounds(centerX + 10, topY, 160, 20).build());


        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.save"), b->{
            applyChange();
        }).bounds(centerX - 140 - 10,bottomY,80,20).build());

        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.back"), b->{
            this.onClose();
        }).bounds(centerX + 60 + 10,bottomY,80,20).build());
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mx, int my, float pt) {
        renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        super.render(guiGraphics, mx, my, pt);
    }

    public void applyChange(){

    }
    @Override
    public void onClose() {
        if(minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
