package net.shelmarow.shel_hud.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.shelmarow.shel_hud.config.HUDConfig;

@OnlyIn(Dist.CLIENT)
public class SizeSettingScreen extends Screen {
    //状态条宽度设置、尺寸调整
    private final Screen parent;
    private EditBox statusBarScale,hotBarScale,pixPerHealth,maxHealthWidth,pixPerMana,maxManaWidth,pixPerStamina,maxStaminaWidth;

    public SizeSettingScreen(Screen parent) {
        super(Component.translatable("shelmarow_hud.config.size_setting"));
        this.parent = parent;
    }


    @Override
    protected void init() {
        this.clearWidgets();

        int centerX = this.width / 2;
        int topY = 40;
        int bottomY = this.height - 25;

        statusBarScale = addEditBox(centerX - 80 - 10, topY, Component.translatable("shelmarow_hud.config.bar_scale"),String.valueOf(HUDConfig.BAR_SCALE.get()),false);
        hotBarScale = addEditBox(centerX + 80 + 10, topY, Component.translatable("shelmarow_hud.config.hotbar_scale"),String.valueOf(HUDConfig.HOTBAR_SCALE.get()),false);

        pixPerHealth = addEditBox(centerX - 80 - 10, topY + 30,Component.translatable("shelmarow_hud.config.pix_per_health"),String.valueOf(HUDConfig.PIX_PER_HEALTH.get()),false);
        maxHealthWidth = addEditBox(centerX + 80 + 10, topY + 30,Component.translatable("shelmarow_hud.config.max_health_width"),String.valueOf(HUDConfig.MAX_HEALTH_WIDTH.get()),true);

        pixPerMana = addEditBox(centerX - 80 - 10, topY + 60,Component.translatable("shelmarow_hud.config.pix_per_mana"),String.valueOf(HUDConfig.PIX_PER_MANA.get()),false);
        maxManaWidth = addEditBox(centerX + 80 + 10, topY + 60,Component.translatable("shelmarow_hud.config.max_mana_width"),String.valueOf(HUDConfig.MAX_MANA_WIDTH.get()),true);

        pixPerStamina = addEditBox(centerX - 80 - 10, topY + 90,Component.translatable("shelmarow_hud.config.pix_per_stamina"),String.valueOf(HUDConfig.PIX_PER_STAMINA.get()),false);
        maxStaminaWidth = addEditBox(centerX + 80 + 10, topY + 90,Component.translatable("shelmarow_hud.config.max_stamina_width"),String.valueOf(HUDConfig.MAX_STAMINA_WIDTH.get()),true);

        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.save"), b->{
            applyChange();
        }).bounds(centerX - 140 - 10,bottomY,80,20).build());

        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.back"), b->{
            this.onClose();
        }).bounds(centerX + 60 + 10,bottomY,80,20).build());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        super.render(g, mx, my, pt);
    }

    public void applyChange(){
        HUDConfig.BAR_SCALE.set(Double.parseDouble(statusBarScale.getValue()));
        HUDConfig.HOTBAR_SCALE.set(Double.parseDouble(hotBarScale.getValue()));

        HUDConfig.PIX_PER_HEALTH.set(Double.parseDouble(pixPerHealth.getValue()));
        HUDConfig.MAX_HEALTH_WIDTH.set(Integer.valueOf(maxHealthWidth.getValue()));

        HUDConfig.PIX_PER_MANA.set(Double.parseDouble(pixPerMana.getValue()));
        HUDConfig.MAX_MANA_WIDTH.set(Integer.valueOf(maxManaWidth.getValue()));

        HUDConfig.PIX_PER_STAMINA.set(Double.parseDouble(pixPerStamina.getValue()));
        HUDConfig.MAX_STAMINA_WIDTH.set(Integer.valueOf(maxStaminaWidth.getValue()));

        HUDConfig.CLIENT_CONFIG.save();
    }


    public EditBox addEditBox(int x, int y, Component text, String value, boolean isInteger) {
        addRenderableOnly((g, mx, my, pt) -> g.drawString(this.font, text, x - 5 - font.width(text), y + 6, 0xFFFFFF));
        EditBox editBox = new EditBox(font,x,y,80,20,Component.empty());
        editBox.setFilter(s -> isInteger ? s.matches("\\d*") : s.matches("\\d*(\\.\\d*)?"));
        editBox.setValue(value);
        addRenderableWidget(editBox);
        return editBox;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) {
            applyChange();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if(minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
