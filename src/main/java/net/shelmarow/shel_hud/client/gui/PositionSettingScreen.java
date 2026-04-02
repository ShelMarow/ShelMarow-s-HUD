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
public class PositionSettingScreen extends Screen {
    //对齐位置、状态条和物品栏位置

    private final Screen parent;
    private final HUDConfig.HUDPosition[] positions = HUDConfig.HUDPosition.values();
    private EditBox statusBarX,statusBarY,hotBarX,hotBarY;

    public PositionSettingScreen(Screen parent) {
        super(Component.translatable("shelmarow_hud.config.position_setting"));
        this.parent = parent;
    }


    @Override
    protected void init() {
        this.clearWidgets();

        int centerX = this.width / 2;
        int topY = 40;
        int bottomY = this.height - 25;

        Component position = HUDConfig.HUD_POSITION.get().getName();
        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.position").append(position),b->{
            int index = (HUDConfig.HUD_POSITION.get().ordinal() + 1) % positions.length;
            HUDConfig.HUD_POSITION.set(positions[index]);
            HUDConfig.HUD_POSITION.save();
            b.setMessage(Component.translatable("shelmarow_hud.config.position").append(positions[index].getName()));
        }).bounds(centerX - 160 - 10, topY, 160, 20).build());

        statusBarX = addEditBox(centerX - 80 - 10, topY + 30,Component.translatable("shelmarow_hud.config.bar_offset_x"),String.valueOf(HUDConfig.BAR_OFFSET_X.get()),true);
        statusBarY = addEditBox(centerX + 80 + 10, topY + 30,Component.translatable("shelmarow_hud.config.bar_offset_y"),String.valueOf(HUDConfig.BAR_OFFSET_Y.get()),true);

        hotBarX = addEditBox(centerX - 80 - 10, topY + 60,Component.translatable("shelmarow_hud.config.hotbar_offset_x"),String.valueOf(HUDConfig.HOTBAR_OFFSET_X.get()),true);
        hotBarY = addEditBox(centerX + 80 + 10, topY + 60,Component.translatable("shelmarow_hud.config.hotbar_offset_y"),String.valueOf(HUDConfig.HOTBAR_OFFSET_Y.get()),true);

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
        HUDConfig.BAR_OFFSET_X.set(Integer.valueOf(statusBarX.getValue()));
        HUDConfig.BAR_OFFSET_Y.set(Integer.valueOf(statusBarY.getValue()));

        HUDConfig.HOTBAR_OFFSET_X.set(Integer.valueOf(hotBarX.getValue()));
        HUDConfig.HOTBAR_OFFSET_Y.set(Integer.valueOf(hotBarY.getValue()));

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
