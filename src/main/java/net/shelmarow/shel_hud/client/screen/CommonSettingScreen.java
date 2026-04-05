package net.shelmarow.shel_hud.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.shelmarow.shel_hud.client.hud.renderer.MainHUDRenderer;
import net.shelmarow.shel_hud.config.HUDConfig;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class CommonSettingScreen extends Screen {
    //状态条和物品栏以及文字显示设置、物品栏避让、BOSS血条设置

    private final Screen parent;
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

        addRenderableWidget(Button.builder(
                Component.translatable(HUDConfig.DISPLAY_NAME.get()
                        ? "shelmarow_hud.config.display_name_on"
                        : "shelmarow_hud.config.display_name_off"),
                b -> {
                    HUDConfig.DISPLAY_NAME.set(!HUDConfig.DISPLAY_NAME.get());
                    HUDConfig.DISPLAY_NAME.save();
                    MainHUDRenderer.getInstance().reflashElements();
                    b.setMessage(Component.translatable(HUDConfig.DISPLAY_NAME.get()
                            ? "shelmarow_hud.config.display_name_on"
                            : "shelmarow_hud.config.display_name_off"));
                }
        ).bounds(centerX - 170, topY, 160, 20).build());

        addRenderableWidget(Button.builder(
                Component.translatable(HUDConfig.DISPLAY_HEALTH_VALUE.get()
                        ? "shelmarow_hud.config.display_health_value_on"
                        : "shelmarow_hud.config.display_health_value_off"),
                b -> {
                    HUDConfig.DISPLAY_HEALTH_VALUE.set(!HUDConfig.DISPLAY_HEALTH_VALUE.get());
                    HUDConfig.DISPLAY_HEALTH_VALUE.save();
                    MainHUDRenderer.getInstance().reflashElements();
                    b.setMessage(Component.translatable(HUDConfig.DISPLAY_HEALTH_VALUE.get()
                            ? "shelmarow_hud.config.display_health_value_on"
                            : "shelmarow_hud.config.display_health_value_off"));
                }
        ).bounds(centerX + 10, topY, 160, 20).build());

        addRenderableWidget(Button.builder(
                Component.translatable(HUDConfig.ENABLE_STATUS_BAR.get()
                        ? "shelmarow_hud.config.enabled_status_bar"
                        : "shelmarow_hud.config.disabled_status_bar"),
                b -> {
                    HUDConfig.ENABLE_STATUS_BAR.set(!HUDConfig.ENABLE_STATUS_BAR.get());
                    HUDConfig.ENABLE_STATUS_BAR.save();
                    MainHUDRenderer.getInstance().reflashElements();
                    b.setMessage(Component.translatable(HUDConfig.ENABLE_STATUS_BAR.get()
                            ? "shelmarow_hud.config.enabled_status_bar"
                            : "shelmarow_hud.config.disabled_status_bar"));
                }
        ).bounds(centerX - 170, topY + 30, 160, 20).build());

        addRenderableWidget(Button.builder(
                Component.translatable(HUDConfig.ENABLE_STATUS_INFO.get()
                        ? "shelmarow_hud.config.enabled_status_info"
                        : "shelmarow_hud.config.disabled_status_info"),
                b -> {
                    HUDConfig.ENABLE_STATUS_INFO.set(!HUDConfig.ENABLE_STATUS_INFO.get());
                    HUDConfig.ENABLE_STATUS_INFO.save();
                    MainHUDRenderer.getInstance().reflashElements();
                    b.setMessage(Component.translatable(HUDConfig.ENABLE_STATUS_INFO.get()
                            ? "shelmarow_hud.config.enabled_status_info"
                            : "shelmarow_hud.config.disabled_status_info"));
                }
        ).bounds(centerX + 10, topY + 30, 160, 20).build());


        addRenderableWidget(Button.builder(
                Component.translatable(HUDConfig.ENABLE_AIR_BAR.get()
                        ? "shelmarow_hud.config.enabled_air_bar"
                        : "shelmarow_hud.config.disabled_air_bar"),
                b -> {
                    HUDConfig.ENABLE_AIR_BAR.set(!HUDConfig.ENABLE_AIR_BAR.get());
                    HUDConfig.ENABLE_AIR_BAR.save();
                    MainHUDRenderer.getInstance().reflashElements();
                    b.setMessage(Component.translatable(HUDConfig.ENABLE_AIR_BAR.get()
                            ? "shelmarow_hud.config.enabled_air_bar"
                            : "shelmarow_hud.config.disabled_air_bar"));
                }
        ).bounds(centerX - 170, topY + 60, 160, 20).build());

        addRenderableWidget(Button.builder(
                Component.translatable(HUDConfig.ENABLE_MOUNT_BAR.get()
                        ? "shelmarow_hud.config.enabled_mount_bar"
                        : "shelmarow_hud.config.disabled_mount_bar"),
                b -> {
                    HUDConfig.ENABLE_MOUNT_BAR.set(!HUDConfig.ENABLE_MOUNT_BAR.get());
                    HUDConfig.ENABLE_MOUNT_BAR.save();
                    MainHUDRenderer.getInstance().reflashElements();
                    b.setMessage(Component.translatable(HUDConfig.ENABLE_MOUNT_BAR.get()
                            ? "shelmarow_hud.config.enabled_mount_bar"
                            : "shelmarow_hud.config.disabled_mount_bar"));
                }
        ).bounds(centerX + 10, topY + 60, 160, 20).build());


        addRenderableWidget(Button.builder(
                Component.translatable(HUDConfig.BOSS_BAR_INVERT.get()
                        ? "shelmarow_hud.config.boss_bar_invert_true"
                        : "shelmarow_hud.config.boss_bar_invert_false"),
                b -> {
                    HUDConfig.BOSS_BAR_INVERT.set(!HUDConfig.BOSS_BAR_INVERT.get());
                    HUDConfig.BOSS_BAR_INVERT.save();
                    MainHUDRenderer.getInstance().reflashElements();
                    b.setMessage(Component.translatable(HUDConfig.BOSS_BAR_INVERT.get()
                            ? "shelmarow_hud.config.boss_bar_invert_true"
                            : "shelmarow_hud.config.boss_bar_invert_false"));
                }
        ).bounds(centerX - 170, topY + 90, 160, 20).build());

        bossBarOffsetY = addEditBox(
                centerX + 10 + 80,
                topY + 90,
                Component.translatable("shelmarow_hud.config.boss_bar_y_offset"),
                String.valueOf(HUDConfig.BOSS_BAR_Y_OFFSET.get())
        );

        addRenderableWidget(Button.builder(
                Component.translatable("shelmarow_hud.config.save"),
                b -> applyChange()
        ).bounds(centerX - 150, bottomY, 100, 20).build());

        addRenderableWidget(Button.builder(
                Component.translatable("shelmarow_hud.config.back"),
                b -> this.onClose()
        ).bounds(centerX + 50, bottomY, 100, 20).build());

    }


    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mx, int my, float pt) {
        renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        super.render(guiGraphics, mx, my, pt);
    }

    private void applyChange() {
        HUDConfig.BOSS_BAR_Y_OFFSET.set(Integer.valueOf(bossBarOffsetY.getValue()));
        HUDConfig.BOSS_BAR_Y_OFFSET.save();
        MainHUDRenderer.getInstance().reflashElements();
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
