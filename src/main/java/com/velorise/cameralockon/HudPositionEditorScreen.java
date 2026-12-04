package com.velorise.cameralockon;

//? if >=26.3 {
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;
//?} elif >=1.21.11 {
//import net.minecraft.client.input.MouseButtonEvent;
//?} else {
//?}
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.BiConsumer;

/**
 * Direct manipulation editor for the normalized Target HUD position.
 * Drag the bright HUD card. Clicking the dimmed area applies and exits.
 */
public class HudPositionEditorScreen extends Screen {
    private final Screen parentScreen;
    private final LockOnHudRenderer.HudOptions hudOptions;
    private final BiConsumer<Double, Double> onApply;

    private double anchorX;
    private double anchorY;
    private boolean dragging;
    private double dragOffsetX;
    private double dragOffsetY;

    private int hudLeft;
    private int hudTop;
    private int hudWidth;
    private int hudHeight;

    public HudPositionEditorScreen(
            Screen parentScreen,
            double initialAnchorX,
            double initialAnchorY,
            LockOnHudRenderer.HudOptions hudOptions,
            BiConsumer<Double, Double> onApply
    ) {
        super(Component.literal("Adjust Target HUD"));
        this.parentScreen = parentScreen;
        this.anchorX = Mth.clamp(initialAnchorX, 0.0D, 1.0D);
        this.anchorY = Mth.clamp(initialAnchorY, 0.0D, 1.0D);
        this.hudOptions = hudOptions;
        this.onApply = onApply;
    }

    @Override
//? if >=26.4 {
//    public void extractBackground(GuiGraphicsExtractor graphics) {
//        super.extractBackground(graphics);
//?} elif >=1.21.1 {
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
//?} else {
//    public void renderBackground(GuiGraphics graphics) {
//        super.renderBackground(graphics);
//?}
        graphics.fill(0, 0, this.width, this.height, 0xA6000000);
    }

    @Override
//? if >=26.4 {
//    public void extractRenderState(GuiGraphicsExtractor graphics) {
//        int mouseX = graphics.mouseX();
//        int mouseY = graphics.mouseY();
//        float partialTick = graphics.partialTicks();
//?} else {
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
//?}
        // In >=1.21.11, Screen.renderWithTooltipAndSubtitles renders background prior to render().
//? if >=1.21.1 && <1.21.11 {
//        this.renderBackground(graphics, mouseX, mouseY, partialTick);
//?} elif <1.21.1 {
//        this.renderBackground(graphics);
//?}
        updateHudBounds();

        graphics.centeredText(
                this.font,
                "Drag the HUD to move it",
                this.width / 2,
                12,
                0xFFFFFFFF
        );
        graphics.centeredText(
                this.font,
                "Click outside the HUD or press Esc to apply and exit",
                this.width / 2,
                this.height - 18,
                0xFFD0D0D0
        );

        boolean hovered = isInsideHud(mouseX, mouseY);
        int outline = this.dragging ? 0xFFFFFFFF : hovered ? 0xFFE8FFFF : 0xFF76DDE8;
        graphics.fill(
                this.hudLeft - 3,
                this.hudTop - 3,
                this.hudLeft + this.hudWidth + 3,
                this.hudTop - 1,
                outline
        );
        graphics.fill(
                this.hudLeft - 3,
                this.hudTop + this.hudHeight + 1,
                this.hudLeft + this.hudWidth + 3,
                this.hudTop + this.hudHeight + 3,
                outline
        );
        graphics.fill(
                this.hudLeft - 3,
                this.hudTop - 1,
                this.hudLeft - 1,
                this.hudTop + this.hudHeight + 1,
                outline
        );
        graphics.fill(
                this.hudLeft + this.hudWidth + 1,
                this.hudTop - 1,
                this.hudLeft + this.hudWidth + 3,
                this.hudTop + this.hudHeight + 1,
                outline
        );

//? if >=1.21.11 {
                LockOnHudRenderer.renderPreviewCard(
//?} else {
//        graphics.pose().pushPose();
//        graphics.pose().translate(0.0F, 0.0F, 500.0F);
//        LockOnHudRenderer.renderPreviewCard(
//?}
                graphics,
                this.font,
                this.hudLeft,
                this.hudTop,
                this.hudOptions
        );
//? if <1.21.11 {
//        graphics.pose().popPose();
//?}
        if (hovered && !this.dragging) {
            graphics.centeredText(
                    this.font,
                    "Drag to move",
                    this.hudLeft + this.hudWidth / 2,
                    Math.max(2, this.hudTop - 13),
                    0xFFFFFFFF
            );
        }
    }

    @Override
//? if >=26.3 {
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button != InputConstants.MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(event, doubleClick);
//?} elif >=1.21.11 {
//    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
//        double mouseX = event.x();
//        double mouseY = event.y();
//        int button = event.button();
//        if (button != 0) {
//            return super.mouseClicked(event, doubleClick);
//?} else {
//    public boolean mouseClicked(double mouseX, double mouseY, int button) {
//        if (button != 0) {
//            return super.mouseClicked(mouseX, mouseY, button);
//?}
        }

        updateHudBounds();
        if (isInsideHud(mouseX, mouseY)) {
            this.dragging = true;
            this.dragOffsetX = mouseX - this.hudLeft;
            this.dragOffsetY = mouseY - this.hudTop;
            return true;
        }

        applyAndClose();
        return true;
    }

    @Override
//? if >=26.3 {
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button == InputConstants.MOUSE_BUTTON_LEFT && this.dragging) {
//?} elif >=1.21.11 {
//    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
//        double mouseX = event.x();
//        double mouseY = event.y();
//        int button = event.button();
//        if (button == 0 && this.dragging) {
//?} else {
//    public boolean mouseDragged(
//            double mouseX,
//            double mouseY,
//            int button,
//            double dragX,
//            double dragY
//    ) {
//        if (button == 0 && this.dragging) {
//?}
            updateAnchorFromMouse(mouseX, mouseY);
            return true;
        }
//? if >=1.21.11 {
        return super.mouseDragged(event, dragX, dragY);
//?} else {
//        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
//?}
    }

    @Override
//? if >=26.3 {
    public boolean mouseReleased(MouseButtonEvent event) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button == InputConstants.MOUSE_BUTTON_LEFT && this.dragging) {
//?} elif >=1.21.11 {
//    public boolean mouseReleased(MouseButtonEvent event) {
//        double mouseX = event.x();
//        double mouseY = event.y();
//        int button = event.button();
//        if (button == 0 && this.dragging) {
//?} else {
//    public boolean mouseReleased(double mouseX, double mouseY, int button) {
//        if (button == 0 && this.dragging) {
//?}
            updateAnchorFromMouse(mouseX, mouseY);
            this.dragging = false;
            return true;
        }
//? if >=1.21.11 {
        return super.mouseReleased(event);
//?} else {
//        return super.mouseReleased(mouseX, mouseY, button);
//?}
    }

    private void updateAnchorFromMouse(double mouseX, double mouseY) {
        int availableX = Math.max(0, this.width - this.hudWidth);
        int availableY = Math.max(0, this.height - this.hudHeight);

        double desiredLeft = Mth.clamp(mouseX - this.dragOffsetX, 0.0D, availableX);
        double desiredTop = Mth.clamp(mouseY - this.dragOffsetY, 0.0D, availableY);

        this.anchorX = availableX == 0 ? 0.0D : desiredLeft / availableX;
        this.anchorY = availableY == 0 ? 0.0D : desiredTop / availableY;
        updateHudBounds();
    }

    private void updateHudBounds() {
        LockOnHudRenderer.HudCardSize unscaled =
                LockOnHudRenderer.measurePreviewCard(this.font, this.hudOptions);
        this.hudWidth = Math.max(1, Math.round(unscaled.width() * this.hudOptions.scale()));
        this.hudHeight = Math.max(1, Math.round(unscaled.height() * this.hudOptions.scale()));

        int[] position = LockOnHudRenderer.calculateAnchoredPosition(
                this.width,
                this.height,
                this.hudWidth,
                this.hudHeight,
                this.anchorX,
                this.anchorY
        );
        this.hudLeft = position[0];
        this.hudTop = position[1];
    }

    private boolean isInsideHud(double mouseX, double mouseY) {
        return mouseX >= this.hudLeft
                && mouseX <= this.hudLeft + this.hudWidth
                && mouseY >= this.hudTop
                && mouseY <= this.hudTop + this.hudHeight;
    }

    private void applyAndClose() {
        this.onApply.accept(this.anchorX, this.anchorY);
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parentScreen);
        }
    }

    @Override
    public void onClose() {
        applyAndClose();
    }
}
