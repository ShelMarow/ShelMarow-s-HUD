package net.shelmarow.shel_hud.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public class CustomFontRenderer {
    private final Font font;
    private final Minecraft mc = Minecraft.getInstance();

    public CustomFontRenderer(Font font) {
        if (font == null) {
            throw new IllegalArgumentException("Font cannot be null!");
        }
        this.font = font;
    }

    public void drawString(GuiGraphics guiGraphics, String text, int x, int y, int color, boolean shadow, float scale) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(scale, scale, 1);
        guiGraphics.drawString(font, text, x/scale, y/scale, color,shadow);
        guiGraphics.pose().popPose();
    }

    public void drawString(GuiGraphics guiGraphics, FormattedCharSequence text, int x, int y, int color, boolean shadow, float scale) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(scale, scale, 1);
        guiGraphics.drawString(font, text, x/scale, y/scale, color,shadow);
        guiGraphics.pose().popPose();
    }

    public void drawString(GuiGraphics guiGraphics, Component text, int x, int y, int color, boolean shadow, float scale) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(scale, scale, 1);
        guiGraphics.drawString(font, text, (int)(x/scale), (int)(y/scale), color,shadow);
        guiGraphics.pose().popPose();
    }

    public void drawCenterString(GuiGraphics guiGraphics, String text, int x, int y, int color,boolean shadow, float scale) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(scale, scale, 1);
        guiGraphics.drawString(font, text, (x - mc.font.width(text)*scale / 2F)/scale, y/scale, color,shadow);
        guiGraphics.pose().popPose();
    }

    public void drawCenterString(GuiGraphics guiGraphics, FormattedCharSequence text, int x, int y, int color,boolean shadow, float scale) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(scale, scale, 1);
        guiGraphics.drawString(font, text, (x - mc.font.width(text)*scale / 2F)/scale, y/scale, color,shadow);
        guiGraphics.pose().popPose();
    }

    public void drawCenterString(GuiGraphics guiGraphics, Component text, int x, int y, int color,boolean shadow, float scale) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().scale(scale, scale, 1);
        guiGraphics.drawString(font, text, (int)((x - mc.font.width(text)*scale / 2F)/scale), (int)(y/scale), color,shadow);
        guiGraphics.pose().popPose();
    }
}