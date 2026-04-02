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
public class CommonSettingScreen extends Screen {
    //状态条和物品栏以及文字显示设置、物品栏避让、BOSS血条设置

    private final Screen parent;
    private final HUDConfig.ShowText[] showTexts = HUDConfig.ShowText.values();
    private EditBox bossBarOffsetY;

    public CommonSettingScreen(Screen parent) {
        super(Component.translatable("shelmarow_hud.config.common_setting"));
        this.parent = parent;
    }


    @Override
    protected void init() {
        this.clearWidgets();

        int centerX = this.width / 2;
        int topY = 40;
        int bottomY = this.height - 25;

        addRenderableWidget(Button.builder(Component.translatable(HUDConfig.ENABLE_STATUS_BAR.get() ? "shelmarow_hud.config.enabled_status_bar" : "shelmarow_hud.config.disabled_status_bar"), b -> {
            HUDConfig.ENABLE_STATUS_BAR.set(!HUDConfig.ENABLE_STATUS_BAR.get());
            HUDConfig.ENABLE_STATUS_BAR.save();
            b.setMessage(Component.translatable(HUDConfig.ENABLE_STATUS_BAR.get() ? "shelmarow_hud.config.enabled_status_bar" : "shelmarow_hud.config.disabled_status_bar"));
        }).bounds(centerX - 160 - 10, topY, 160, 20).build());

        addRenderableWidget(Button.builder(Component.translatable(HUDConfig.ENABLE_HOTBAR.get() ? "shelmarow_hud.config.enabled_hotbar" : "shelmarow_hud.config.disabled_hotbar"), b -> {
            HUDConfig.ENABLE_HOTBAR.set(!HUDConfig.ENABLE_HOTBAR.get());
            HUDConfig.ENABLE_HOTBAR.save();
            b.setMessage(Component.translatable(HUDConfig.ENABLE_HOTBAR.get() ? "shelmarow_hud.config.enabled_hotbar" : "shelmarow_hud.config.disabled_hotbar"));
        }).bounds(centerX + 10, topY, 160, 20).build());

        Component showText = HUDConfig.SHOW_TEXT.get().getName();
        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.show_text").append(showText), b -> {
            int index = (HUDConfig.SHOW_TEXT.get().ordinal() + 1) % showTexts.length;
            HUDConfig.SHOW_TEXT.set(showTexts[index]);
            HUDConfig.SHOW_TEXT.save();
            b.setMessage(Component.translatable("shelmarow_hud.config.show_text").append(showTexts[index].getName()));
        }).bounds(centerX - 160 - 10, topY + 30, 160, 20).build());

        addRenderableWidget(Button.builder(Component.translatable(HUDConfig.HOTBAR_AVOID.get() ? "shelmarow_hud.config.hotbar_avoid_on" : "shelmarow_hud.config.hotbar_avoid_off"), b -> {
            HUDConfig.HOTBAR_AVOID.set(!HUDConfig.HOTBAR_AVOID.get());
            HUDConfig.HOTBAR_AVOID.save();
            b.setMessage(Component.translatable(HUDConfig.HOTBAR_AVOID.get() ? "shelmarow_hud.config.hotbar_avoid_on" : "shelmarow_hud.config.hotbar_avoid_off"));
        }).bounds(centerX + 10, topY + 30, 160, 20).build());

        addRenderableWidget(Button.builder(Component.translatable(HUDConfig.BOSS_BAR_INVERT.get() ? "shelmarow_hud.config.boss_bar_invert_true" : "shelmarow_hud.config.boss_bar_invert_false"), b -> {
            HUDConfig.BOSS_BAR_INVERT.set(!HUDConfig.BOSS_BAR_INVERT.get());
            HUDConfig.BOSS_BAR_INVERT.save();
            b.setMessage(Component.translatable(HUDConfig.BOSS_BAR_INVERT.get() ? "shelmarow_hud.config.boss_bar_invert_true" : "shelmarow_hud.config.boss_bar_invert_false"));
        }).bounds(centerX - 160 - 10, topY + 60, 160, 20).build());

        bossBarOffsetY = addEditBox(centerX + 10 + 80, topY + 60, Component.translatable("shelmarow_hud.config.boss_bar_y_offset"),String.valueOf(HUDConfig.BOSS_BAR_Y_OFFSET.get()));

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

    private void applyChange() {
        HUDConfig.BOSS_BAR_Y_OFFSET.set(Integer.valueOf(bossBarOffsetY.getValue()));
        HUDConfig.BOSS_BAR_Y_OFFSET.save();
    }


    public EditBox addEditBox(int x, int y, Component text, String value) {
        addRenderableOnly((g, mx, my, pt) -> g.drawString(this.font, text, x - 5 - font.width(text), y + 6, 0xFFFFFF));
        EditBox editBox = new EditBox(font,x,y,80,20,Component.empty());
        editBox.setFilter(s -> s.matches("-?\\d*"));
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
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }
}
