package net.shelmarow.shel_hud.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.shelmarow.shel_hud.config.HUDConfig;

@OnlyIn(Dist.CLIENT)
public class HUDConfigScreen extends Screen {

    //HUD类型、HUD开关
    private final Screen parent;
    private final HUDConfig.StatusBarType[] types = HUDConfig.StatusBarType.values();

    public HUDConfigScreen(Screen parent) {
        super(Component.translatable("shelmarow_hud.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();

        int centerX = this.width / 2;
        int topY = 40;
        int bottomY = this.height - 25;

        addRenderableWidget(Button.builder(Component.translatable(HUDConfig.HUD_ENABLED.get() ? "shelmarow_hud.config.hud_enabled" : "shelmarow_hud.config.hud_disabled"), b -> {
            HUDConfig.HUD_ENABLED.set(!HUDConfig.HUD_ENABLED.get());
            HUDConfig.HUD_ENABLED.save();
            b.setMessage(Component.translatable(HUDConfig.HUD_ENABLED.get() ? "shelmarow_hud.config.hud_enabled" : "shelmarow_hud.config.hud_disabled"));
        }).bounds(centerX - 160 - 10, topY, 160, 20).build());

        Component typeName = HUDConfig.STATUS_BAR_TYPE.get().getName();
        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.status_bar_type").append(typeName),b->{
            int index = (HUDConfig.STATUS_BAR_TYPE.get().ordinal() + 1) % types.length;
            HUDConfig.STATUS_BAR_TYPE.set(types[index]);
            HUDConfig.STATUS_BAR_TYPE.save();
            b.setMessage(Component.translatable("shelmarow_hud.config.status_bar_type").append(types[index].getName()));
        }).bounds(centerX + 10,topY,160,20).build());

        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.common_setting"),b->{
            if (this.minecraft != null) {
                this.minecraft.setScreen(new CommonSettingScreen(this));
            }
        }).bounds(centerX - 160 - 10, topY + 30,160,20).build());

        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.position_setting"),b->{
            if (this.minecraft != null) {
                this.minecraft.setScreen(new PositionSettingScreen(this));
            }
        }).bounds(centerX + 10, topY + 30,160,20).build());

        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.size_setting"),b->{
            if (this.minecraft != null) {
                this.minecraft.setScreen(new SizeSettingScreen(this));
            }
        }).bounds(centerX - 160 - 10, topY + 60,160,20).build());

        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.confirm"),b->{
            this.onClose();
        }).bounds(centerX - 80,bottomY,160,20).build());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        super.render(g, mx, my, pt);
    }

    public void onClose() {
        if (this.minecraft != null) {
            if (parent != null) {
                this.minecraft.setScreen(this.parent);
            }
            else super.onClose();
        }
    }
}
