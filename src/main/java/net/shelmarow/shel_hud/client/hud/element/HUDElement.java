package net.shelmarow.shel_hud.client.hud.element;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.shelmarow.shel_hud.client.hud.Anchor;

@OnlyIn(Dist.CLIENT)
public abstract class HUDElement {
    protected static final Minecraft MC = Minecraft.getInstance();
    protected float x = 0;
    protected float y = 0;
    protected float width = 0;
    protected float height = 0;
    protected float scale = 1;
    protected Anchor anchor = Anchor.CENTER;

    public HUDElement() {
        init();
    }


    public void setConfig() {

    }

    public void resetConfig() {

    }

    public boolean shouldRender() {
        return true;
    }

    public abstract void init();

    public abstract void tick();

    public abstract void render(GuiGraphics guiGraphics, float partialTick);

    public void renderAnchorLine(GuiGraphics guiGraphics, float partialTick){
        int alignX = switch (anchor){
            case CENTER, TOP_CENTER, BOTTOM_CENTER -> guiGraphics.guiWidth() / 2;
            case TOP_LEFT, CENTER_LEFT, BOTTOM_LEFT -> 0;
            case TOP_RIGHT, CENTER_RIGHT, BOTTOM_RIGHT -> guiGraphics.guiWidth();
        };

        int alignY = switch (anchor){
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> 0;
            case CENTER_LEFT, CENTER, CENTER_RIGHT -> guiGraphics.guiHeight() / 2;
            case BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT -> guiGraphics.guiHeight();
        };

        float renderWidth = width * scale;
        float renderHeight = height * scale;
        guiGraphics.hLine(
                (int) (getRenderX() + renderWidth / 2F),
                alignX,
                (int) (getRenderY() + renderHeight / 2F),
                0XFFFF0000
        );

        guiGraphics.vLine(
                (int) (getRenderX() + renderWidth / 2F),
                (int) (getRenderY() + renderHeight / 2F),
                alignY,
                0XFFFF0000
        );

        guiGraphics.renderOutline((int) getRenderX(), (int) getRenderY(), (int) renderWidth, (int) renderHeight, 0xFF0000FF);
    }

    public boolean isMouseHovered(float mouseX, float mouseY) {
        return mouseX >= getRenderX() && mouseY >= getRenderY() && mouseX < getRenderX() + width * scale && mouseY < getRenderY() + height * scale;
    }

    public float getRenderX(){
        return getX() + getAnchorX();
    }

    public float getRenderY(){
        return getY() + getAnchorY();
    }

    public float getAnchorX() {
        int sw = MC.getWindow().getGuiScaledWidth();
        return switch (anchor) {
            case TOP_LEFT, CENTER_LEFT, BOTTOM_LEFT -> 0;
            case TOP_CENTER, CENTER, BOTTOM_CENTER -> sw / 2F;
            case TOP_RIGHT, CENTER_RIGHT, BOTTOM_RIGHT -> sw;
        };
    }

    public float getAnchorY() {
        int sh = MC.getWindow().getGuiScaledHeight();
        return switch (anchor) {
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> 0;
            case CENTER, CENTER_LEFT, CENTER_RIGHT -> sh / 2F;
            case BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT -> sh;
        };
    }

    public float getX() {
        return x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public float getY() {
        return y;
    }

    public void setY(float y) {
        this.y = y;
    }

    public float getScale() {
        return scale;
    }

    public void setScale(float scale) {
        this.scale = scale;
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getHeight() {
        return height;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public void changeAnchor() {
        float oldRenderX = getRenderX();
        float oldRenderY = getRenderY();

        this.anchor = anchor.next();

        float newAnchorX = getAnchorX();
        float newAnchorY = getAnchorY();

        this.x = oldRenderX - newAnchorX;
        this.y = oldRenderY - newAnchorY;
        setConfig();
    }

    public Anchor getAnchor() {
        return anchor;
    }

    public void setAnchor(Anchor anchor) {
        this.anchor = anchor;
    }
}
