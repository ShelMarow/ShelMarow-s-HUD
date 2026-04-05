package net.shelmarow.shel_hud.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.shelmarow.shel_hud.client.hud.element.HUDElement;
import net.shelmarow.shel_hud.client.hud.renderer.MainHUDRenderer;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class PositionSettingScreen extends Screen {
    //对齐位置、状态条和物品栏位置

    private final Screen parent;
    private HUDElement selectedElement;

    public PositionSettingScreen(Screen parent) {
        super(Component.translatable("shelmarow_hud.config.position_setting"));
        this.parent = parent;
        MainHUDRenderer.getInstance().reflashElements();
    }


    @Override
    protected void init() {
        this.clearWidgets();

        int centerX = this.width / 2;
        int bottomY = this.height - 25;


        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.save"), b->{
            applyChange();
        }).bounds(centerX - 140 - 10,bottomY,80,20).build());


        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.reset"), b->{
            for (HUDElement hudElement : MainHUDRenderer.getInstance().getElements().values()) {
                hudElement.resetConfig();
            }
        }).bounds(centerX - 40 ,bottomY,80,20).build());

        addRenderableWidget(Button.builder(Component.translatable("shelmarow_hud.config.back"), b->{
            this.onClose();
        }).bounds(centerX + 60 + 10,bottomY,80,20).build());
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mx, int my, float pt) {
        renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);

        boolean drawn = false;
        for (HUDElement hudElement : MainHUDRenderer.getInstance().getElements().values()) {
            hudElement.render(guiGraphics, pt);
            if(!drawn && hudElement.isMouseHovered(mx, my)) {
                drawn = true;
                MutableComponent scale = Component.translatable("shelmarow_hud.config.current_scale").append(Component.literal(String.format("%.2f",hudElement.getScale())));
                guiGraphics.drawString(font, scale, width - font.width(scale),height / 2 - font.lineHeight,0xFFFFFF);
                MutableComponent anchor = Component.translatable("shelmarow_hud.config.current_anchor").append(hudElement.getAnchor().getName());
                guiGraphics.drawString(font, anchor, width - font.width(anchor),height / 2,0xFFFFFF);
            }
        }
        if(selectedElement != null){
            selectedElement.renderAnchorLine(guiGraphics, pt);
        }



        MutableComponent move = Component.translatable("shelmarow_hud.config.change_pos");
        guiGraphics.drawString(font, move, width - font.width(move),height / 2 + 2 * font.lineHeight,0xFFFFFF);
        MutableComponent change = Component.translatable("shelmarow_hud.config.change_anchor");
        guiGraphics.drawString(font, change, width - font.width(change),height / 2 + 3 * font.lineHeight,0xFFFFFF);
        MutableComponent scale = Component.translatable("shelmarow_hud.config.change_scale");
        guiGraphics.drawString(font, scale, width - font.width(scale),height / 2 + 4 * font.lineHeight,0xFFFFFF);

        super.render(guiGraphics, mx, my, pt);
    }

    public void applyChange(){
        for (HUDElement hudElement : MainHUDRenderer.getInstance().getElements().values()) {
            hudElement.setConfig();
        }
        MainHUDRenderer.getInstance().reflashElements();
    }

    @Override
    public boolean mouseScrolled(double pMouseX, double pMouseY, double pDelta) {
        for(HUDElement hudElement : MainHUDRenderer.getInstance().getElements().values()) {
            if(hudElement.isMouseHovered((float) pMouseX, (float) pMouseY)){
                hudElement.setScale(hudElement.getScale() +( pDelta > 0 ? 0.05F : -0.05F));
                break;
            }
        }
        return super.mouseScrolled(pMouseX, pMouseY, pDelta);
    }

    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        for (HUDElement hudElement : MainHUDRenderer.getInstance().getElements().values()) {
            if(hudElement.isMouseHovered((float) pMouseX, (float) pMouseY)){
                if(pButton == 0){
                    selectedElement = hudElement;
                }
                else if(pButton == 1){
                    hudElement.changeAnchor();
                    if (minecraft != null) {
                        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    }
                }
                break;
            }
        }
        return super.mouseClicked(pMouseX, pMouseY, pButton);
    }

    @Override
    public boolean mouseDragged(double pMouseX, double pMouseY, int pButton, double pDragX, double pDragY) {
        if(this.selectedElement != null){
            selectedElement.setX(selectedElement.getX() + (float) pDragX);
            selectedElement.setY(selectedElement.getY() + (float) pDragY);
        }
        return super.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY);
    }

    @Override
    public boolean mouseReleased(double pMouseX, double pMouseY, int pButton) {
        if(selectedElement != null){
            selectedElement = null;
        }
        return super.mouseReleased(pMouseX, pMouseY, pButton);
    }


    @Override
    public void onClose() {
        MainHUDRenderer.getInstance().reflashElements();
        if(minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
