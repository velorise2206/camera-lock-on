package com.velorise.cameralockon;

//? if >=26.3 {
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Util;
//?} elif >=1.21.11 {
//import net.minecraft.client.input.MouseButtonEvent;
//import net.minecraft.util.Util;
//?} elif >=1.21.1 {
//import net.minecraft.Util;
//?} else {
//import com.mojang.math.Axis;
//import net.minecraft.Util;
//?}
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.11 {
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//?} else {
//import net.minecraft.client.gui.screens.inventory.InventoryScreen;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
//? if >=26.2 {
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
//?} else {
//import net.minecraft.world.entity.EntityType;
//?}
import net.minecraft.world.entity.LivingEntity;
//? if >=1.21.1 {
import org.joml.Quaternionf;
import org.joml.Vector3f;
//?} else {
//?}

import java.util.Locale;

/**
 * Direct per-entity aim editor. The X is positioned over a visual hitbox around
 * the selected model. Left-drag moves the aim point; right-drag rotates the
 * preview freely. A saved per-entity override always has priority over the
 * global preset. The cross is rendered as a top-layer overlay.
 */
public final class EntityAimPointScreen extends Screen {
    private static final int PANEL_WIDTH = 326;
    private static final int PANEL_HEIGHT = 266;
    private static final int PREVIEW_WIDTH = 210;
    private static final int PREVIEW_HEIGHT = 142;

    private final Screen parentScreen;
    private final String entityId;
    private final Runnable onChanged;

    private double aimX;
    private double aimY;
    private boolean allowGroupAimOffset;
    private LivingEntity previewEntity;

    private int previewLeft;
    private int previewTop;
    private boolean draggingPoint;
    private boolean draggingModel;
    private double lastMouseX;
    private double lastMouseY;
    private float previewYaw;
    private float previewPitch;
    private long manualRotationUntilMillis;
    private long lastPreviewFrameMillis;
//? if >=1.21.11 {
    private boolean loggedPreviewError;
//?} else {
//?}

    public EntityAimPointScreen(Screen parentScreen, String entityId, Runnable onChanged) {
        super(Component.literal("Entity Aim Point"));
        this.parentScreen = parentScreen;
        this.entityId = entityId == null ? "" : entityId;
        this.onChanged = onChanged == null ? () -> { } : onChanged;

        EntityAimPointStore.Entry entry = EntityAimPointStore.get(this.entityId);
        if (entry != null) {
            this.aimX = entry.horizontal();
            this.aimY = entry.vertical();
            this.allowGroupAimOffset = entry.allowGroupAimOffset();
        } else {
            CameraLockOnConfig.AimPreset preset = CameraLockOnConfig.AimPreset.fromConfig(
                    CameraLockOnConfig.AIM_PRESET.get()
            );
            this.aimX = preset == CameraLockOnConfig.AimPreset.CUSTOM
                    ? CameraLockOnConfig.AIM_POINT_X.get()
                    : preset.getX();
            this.aimY = preset == CameraLockOnConfig.AimPreset.CUSTOM
                    ? CameraLockOnConfig.AIM_POINT_Y.get()
                    : preset.getY();
            this.allowGroupAimOffset = false;
        }
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        this.previewLeft = left + (PANEL_WIDTH - PREVIEW_WIDTH) / 2;
        this.previewTop = top + 58;
//? if >=1.21.11 {
        this.loggedPreviewError = false;
//?} else {
//?}
        this.previewEntity = createPreviewEntity();
        this.lastPreviewFrameMillis = Util.getMillis();

        Button groupOffset = Button.builder(
                        Component.literal("Allow Group Aim Offset: " + onOff(this.allowGroupAimOffset)),
                        button -> {
                            this.allowGroupAimOffset = !this.allowGroupAimOffset;
                            rebuildWidgets();
                        }
                )
                .bounds(left + 45, top + 207, 236, 18)
                .build();
        groupOffset.setTooltip(Tooltip.create(Component.literal(
                "OFF keeps this exact entity aim point. ON lets Sweep Assist shift it toward a nearby group."
        )));
        this.addRenderableWidget(groupOffset);

        this.addRenderableWidget(Button.builder(Component.literal("Save Override"), button -> {
                    EntityAimPointStore.put(
                            this.entityId,
                            this.aimX,
                            this.aimY,
                            this.allowGroupAimOffset
                    );
                    this.onChanged.run();
                    returnToParent();
                })
                .bounds(left + 8, top + 236, 100, 18)
                .build());

        Button global = Button.builder(Component.literal("Use Global"), button -> {
                    EntityAimPointStore.remove(this.entityId);
                    this.onChanged.run();
                    returnToParent();
                })
                .bounds(left + 113, top + 236, 100, 18)
                .build();
        global.setTooltip(Tooltip.create(Component.literal(
                "Remove this override so the entity uses the global preset or global custom point."
        )));
        this.addRenderableWidget(global);

        this.addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> returnToParent())
                .bounds(left + 218, top + 236, 100, 18)
                .build());
    }

    private LivingEntity createPreviewEntity() {
        if (this.minecraft == null || this.minecraft.level == null) {
            return null;
        }
        Identifier id = Identifier.tryParse(this.entityId);
        if (id == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            return null;
        }
//? if >=1.21.11 {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id).map(net.minecraft.core.Holder.Reference::value).orElse(null);
//?} else {
//        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id);
//?}
        if (type == EntityTypes.PLAYER) {
            return null;
        }
        try {
//? if >=1.21.11 {
            Entity entity = type.create(this.minecraft.level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            if (entity instanceof LivingEntity living) {
                living.setId(-1);
                if (this.minecraft.player != null) {
                    double px = this.minecraft.player.getX();
                    double py = this.minecraft.player.getY();
                    double pz = this.minecraft.player.getZ();
                    living.setPos(px, py, pz);
                    living.xo = px;
                    living.yo = py;
                    living.zo = pz;
                    living.xOld = px;
                    living.yOld = py;
                    living.zOld = pz;
                }
                return living;
            }
            return null;
//?} else {
//            Entity entity = type.create(this.minecraft.level);
//            return entity instanceof LivingEntity living ? living : null;
//?}
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    protected void rebuildWidgets() {
        this.clearWidgets();
        this.init();
    }

    @Override
//? if >=1.21.11 {
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
//?} else {
//    public boolean mouseClicked(double mouseX, double mouseY, int button) {
//?}
        if (isInsidePreview(mouseX, mouseY)) {
//? if >=26.3 {
            if (button == InputConstants.MOUSE_BUTTON_LEFT) {
//?} else {
//            if (button == 0) {
//?}
                this.draggingPoint = true;
                updateAimPoint(mouseX, mouseY);
                return true;
            }
//? if >=26.3 {
            if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
//?} else {
//            if (button == 1) {
//?}
                this.draggingModel = true;
                this.lastMouseX = mouseX;
                this.lastMouseY = mouseY;
                return true;
            }
        }
//? if >=1.21.11 {
        return super.mouseClicked(event, doubleClick);
//?} else {
//        return super.mouseClicked(mouseX, mouseY, button);
//?}
    }

    @Override
//? if >=26.3 {
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button == InputConstants.MOUSE_BUTTON_LEFT && this.draggingPoint) {
//?} elif >=1.21.11 {
//    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
//        double mouseX = event.x();
//        double mouseY = event.y();
//        int button = event.button();
//        if (button == 0 && this.draggingPoint) {
//?} else {
//    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
//        if (button == 0 && this.draggingPoint) {
//?}
            updateAimPoint(mouseX, mouseY);
            return true;
        }
//? if >=26.3 {
        if (button == InputConstants.MOUSE_BUTTON_RIGHT && this.draggingModel) {
//?} else {
//        if (button == 1 && this.draggingModel) {
//?}
            this.previewYaw += (float) (mouseX - this.lastMouseX) * 0.85F;
            this.previewPitch = 0.0F;
            this.manualRotationUntilMillis = Util.getMillis() + 4500L;
            this.lastMouseX = mouseX;
            this.lastMouseY = mouseY;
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
        if (button == InputConstants.MOUSE_BUTTON_LEFT && this.draggingPoint) {
//?} elif >=1.21.11 {
//    public boolean mouseReleased(MouseButtonEvent event) {
//        double mouseX = event.x();
//        double mouseY = event.y();
//        int button = event.button();
//        if (button == 0 && this.draggingPoint) {
//?} else {
//    public boolean mouseReleased(double mouseX, double mouseY, int button) {
//        if (button == 0 && this.draggingPoint) {
//?}
            updateAimPoint(mouseX, mouseY);
            this.draggingPoint = false;
            return true;
        }
//? if >=26.3 {
        if (button == InputConstants.MOUSE_BUTTON_RIGHT && this.draggingModel) {
//?} else {
//        if (button == 1 && this.draggingModel) {
//?}
            this.draggingModel = false;
            return true;
        }
//? if >=1.21.11 {
        return super.mouseReleased(event);
//?} else {
//        return super.mouseReleased(mouseX, mouseY, button);
//?}
    }

    private boolean isInsidePreview(double mouseX, double mouseY) {
        return mouseX >= this.previewLeft
                && mouseX <= this.previewLeft + PREVIEW_WIDTH
                && mouseY >= this.previewTop
                && mouseY <= this.previewTop + PREVIEW_HEIGHT;
    }

    private void updateAimPoint(double mouseX, double mouseY) {
        double nx = Mth.clamp((mouseX - this.previewLeft) / PREVIEW_WIDTH, 0.0D, 1.0D);
        double ny = Mth.clamp((mouseY - this.previewTop) / PREVIEW_HEIGHT, 0.0D, 1.0D);
        this.aimX = nx * 2.0D - 1.0D;
        this.aimY = 1.0D - ny;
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
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        AimPointConfigScreen.drawPanel(graphics, left, top, PANEL_WIDTH, PANEL_HEIGHT);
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
        // In >=1.21.11, Screen.renderWithTooltipAndSubtitles renders background prior to render(); setColor removed in 1.21.4.
//? if >=1.21.1 && <1.21.11 {
//        this.renderBackground(graphics, mouseX, mouseY, partialTick);
//        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
//?} elif <1.21.1 {
//        this.renderBackground(graphics);
//        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
//?}
//? if >=26.4 {
//        super.extractRenderState(graphics);
//?} else {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
//?}

        int top = (this.height - PANEL_HEIGHT) / 2;
        String name = TargetingRules.getEntityDisplayName(this.entityId);
        graphics.centeredText(this.font, "Aim Point: " + name, this.width / 2, top + 10, 0xFFFFFFFF);
        graphics.centeredText(
                this.font,
                this.font.plainSubstrByWidth(this.entityId, PANEL_WIDTH - 28),
                this.width / 2,
                top + 23,
                0xFFB5B5B5
        );
        graphics.centeredText(
                this.font,
                "Left-drag X   •   Right-drag model",
                this.width / 2,
                top + 34,
                0xFFD0D0D0
        );
        graphics.centeredText(
                this.font,
                "This entity override takes priority over the global aim point",
                this.width / 2,
                top + 44,
                0xFF9FDCE6
        );

        drawPreview(graphics);
        renderPreviewEntity(graphics);

//? if >=1.21.11 {
//?} else {
//        graphics.pose().pushPose();
//        graphics.pose().translate(0.0F, 0.0F, 1000.0F);
//?}
        drawAimCross(graphics);
//? if >=1.21.11 {
//?} else {
//        graphics.pose().popPose();
//?}

        String coordinates = String.format(
                Locale.ROOT,
                "Horizontal %.2f   •   Vertical %.2f",
                this.aimX,
                this.aimY
        );
        graphics.centeredText(this.font, coordinates, this.width / 2, top + 183, 0xFFFFFFFF);
    }

    private void drawPreview(GuiGraphicsExtractor graphics) {
        int right = this.previewLeft + PREVIEW_WIDTH;
        int bottom = this.previewTop + PREVIEW_HEIGHT;
        graphics.fill(this.previewLeft - 2, this.previewTop - 2, right + 2, bottom + 2, 0xFF777777);
        graphics.fill(this.previewLeft, this.previewTop, right, bottom, 0xFF202020);
        graphics.fill(this.previewLeft + 7, this.previewTop + 7, right - 7, bottom - 7, 0xFF2A2A2A);

        int centerX = this.previewLeft + PREVIEW_WIDTH / 2;
        int centerY = this.previewTop + PREVIEW_HEIGHT / 2;
        graphics.fill(centerX, this.previewTop + 7, centerX + 1, bottom - 7, 0xFF494949);
        graphics.fill(this.previewLeft + 7, centerY, right - 7, centerY + 1, 0xFF494949);
    }

    private void renderPreviewEntity(GuiGraphicsExtractor graphics) {
        if (this.previewEntity == null) {
            graphics.centeredText(
                    this.font,
                    "Preview unavailable",
                    this.previewLeft + PREVIEW_WIDTH / 2,
                    this.previewTop + PREVIEW_HEIGHT / 2 - 4,
                    0xFFFFA0A0
            );
            return;
        }

        long now = Util.getMillis();
        if (this.lastPreviewFrameMillis == 0L) {
            this.lastPreviewFrameMillis = now;
        }
        long elapsedMillis = Math.min(100L, Math.max(0L, now - this.lastPreviewFrameMillis));
        this.lastPreviewFrameMillis = now;
        if (!this.draggingModel && now >= this.manualRotationUntilMillis) {
            this.previewYaw += elapsedMillis * 0.030F;
        }
        this.previewPitch = 0.0F;

        try {
            float maxDimension = Math.max(this.previewEntity.getBbWidth(), this.previewEntity.getBbHeight());
            int scale = maxDimension <= 0.0F
                    ? 34
                    : Math.max(10, Math.min(42, (int) (58.0F / maxDimension)));

            float bodyYaw = Mth.wrapDegrees(180.0F + this.previewYaw);
            this.previewEntity.setYRot(bodyYaw);
            this.previewEntity.yRotO = bodyYaw;
            this.previewEntity.yBodyRot = bodyYaw;
            this.previewEntity.yBodyRotO = bodyYaw;
            this.previewEntity.yHeadRot = bodyYaw;
            this.previewEntity.yHeadRotO = bodyYaw;
            this.previewEntity.setXRot(0.0F);
            this.previewEntity.xRotO = 0.0F;
//? if >=26.1 {

            EntityRenderDispatcher dispatcher = this.minecraft.getEntityRenderDispatcher();
            @SuppressWarnings("unchecked")
            EntityRenderer<? super LivingEntity, EntityRenderState> renderer =
                    (EntityRenderer<? super LivingEntity, EntityRenderState>) dispatcher.getRenderer(this.previewEntity);
            EntityRenderState state = renderer.createRenderState(this.previewEntity, 1.0F);
            state.lightCoords = 15728880;
            state.shadowRadius = 0.0F;
            if (state.shadowPieces != null) {
                try {
                    state.shadowPieces.clear();
                } catch (UnsupportedOperationException ignored) {
                }
            }
            state.outlineColor = 0;
            if (state instanceof LivingEntityRenderState livingState) {
                livingState.bodyRot = bodyYaw;
                livingState.yRot = 0.0F;
                livingState.xRot = 0.0F;
                if (livingState.scale > 0.0F) {
                    livingState.boundingBoxWidth /= livingState.scale;
                    livingState.boundingBoxHeight /= livingState.scale;
                }
                livingState.scale = 1.0F;
            }
            Vector3f translation = new Vector3f(0.0F, state.boundingBoxHeight / 2.0F, 0.0F);
            Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI);
            Quaternionf cameraOrientation = new Quaternionf();

            graphics.entity(
                    state,
                    (float) scale,
                    translation,
                    pose,
                    cameraOrientation,
                    this.previewLeft,
                    this.previewTop,
                    this.previewLeft + PREVIEW_WIDTH,
                    this.previewTop + PREVIEW_HEIGHT
//?} elif >=1.21.11 {
//
//            EntityRenderDispatcher dispatcher = this.minecraft.getEntityRenderDispatcher();
//            @SuppressWarnings("unchecked")
//            EntityRenderer<? super LivingEntity, EntityRenderState> renderer =
//                    (EntityRenderer<? super LivingEntity, EntityRenderState>) dispatcher.getRenderer(this.previewEntity);
//            EntityRenderState state = renderer.createRenderState(this.previewEntity, 1.0F);
//            state.lightCoords = 15728880;
//            state.shadowRadius = 0.0F;
//            if (state.shadowPieces != null) {
//                try {
//                    state.shadowPieces.clear();
//                } catch (UnsupportedOperationException ignored) {
//                }
//            }
//            state.outlineColor = 0;
//            if (state instanceof LivingEntityRenderState livingState) {
//                livingState.bodyRot = bodyYaw;
//                livingState.yRot = 0.0F;
//                livingState.xRot = 0.0F;
//                if (livingState.scale > 0.0F) {
//                    livingState.boundingBoxWidth /= livingState.scale;
//                    livingState.boundingBoxHeight /= livingState.scale;
//                }
//                livingState.scale = 1.0F;
//            }
//            Vector3f translation = new Vector3f(0.0F, state.boundingBoxHeight / 2.0F, 0.0F);
//            Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI);
//            Quaternionf cameraOrientation = new Quaternionf();
//
//            graphics.submitEntityRenderState(
//                    state,
//                    (float) scale,
//                    translation,
//                    pose,
//                    cameraOrientation,
//                    this.previewLeft,
//                    this.previewTop,
//                    this.previewLeft + PREVIEW_WIDTH,
//                    this.previewTop + PREVIEW_HEIGHT
//?} elif >=1.21.1 {
//
//            float entityScale = Math.max(0.001F, this.previewEntity.getScale());
//            Vector3f translation = new Vector3f(
//                    0.0F,
//                    this.previewEntity.getBbHeight() / 2.0F,
//                    0.0F
//            );
//            Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI);
//            InventoryScreen.renderEntityInInventory(
//                    graphics,
//                    this.previewLeft + PREVIEW_WIDTH / 2.0F,
//                    this.previewTop + 62.0F,
//                    scale / entityScale,
//                    translation,
//                    pose,
//                    null,
//                    this.previewEntity
//?} else {
//            InventoryScreen.renderEntityInInventory(
//                    graphics,
//                    this.previewLeft + PREVIEW_WIDTH / 2,
//                    this.previewTop + 62,
//                    scale,
//                    Axis.ZP.rotationDegrees(180.0F),
//                    Axis.XP.rotationDegrees(0.0F),
//                    this.previewEntity
//?}
            );
//? if >=1.21.11 {
        } catch (Throwable error) {
            if (!this.loggedPreviewError) {
                this.loggedPreviewError = true;
                System.err.println("[Camera Lock-On] Entity preview renderer failed: " + error);
                error.printStackTrace();
            }
//?} else {
//        } catch (Throwable ignored) {
//?}
            graphics.centeredText(
                    this.font,
                    "Renderer unavailable",
                    this.previewLeft + PREVIEW_WIDTH / 2,
                    this.previewTop + PREVIEW_HEIGHT / 2 - 4,
                    0xFFFFA0A0
            );
        }
    }

    private void drawAimCross(GuiGraphicsExtractor graphics) {
        int x = this.previewLeft
                + (int) Math.round((this.aimX + 1.0D) * 0.5D * PREVIEW_WIDTH);
        int y = this.previewTop
                + (int) Math.round((1.0D - this.aimY) * PREVIEW_HEIGHT);
        x = Mth.clamp(x, this.previewLeft, this.previewLeft + PREVIEW_WIDTH);
        y = Mth.clamp(y, this.previewTop, this.previewTop + PREVIEW_HEIGHT);
        AimPointConfigScreen.drawCross(graphics, x, y);
    }

    private static String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }

    private void returnToParent() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parentScreen);
        }
    }

    @Override
    public void onClose() {
        returnToParent();
    }
}
