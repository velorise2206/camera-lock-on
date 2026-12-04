package com.velorise.cameralockon;
//? if >=26.2 {

//? if >=26.3 {
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
//?} else {
//?}
import com.mojang.blaze3d.vertex.VertexConsumer;
//? if >=26.3 {
//? if >=26.4 {
//import com.mojang.renderpearl.api.GpuFormat;
//import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
//?}
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.GpuTextureView;
//?} else {
//?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.StagedVertexBuffer;
//? if >=26.3 {
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
//?} else {
//?}
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

//? if >=26.3 {
import java.util.Optional;
import java.util.OptionalDouble;
//?} else {
//?}
import java.util.function.Consumer;

final class LineRenderHelper {
//? if >=26.4 {
//    private static final RenderPassLayout PASS_LAYOUT_COLOR_DEPTH =
//            RenderPassLayout.simple("camera_lockon_lines", GpuFormat.RGBA8_UNORM, 1, GpuFormat.D32_FLOAT);
//    private static final RenderPassLayout PASS_LAYOUT_COLOR_ONLY =
//            RenderPassLayout.simple("camera_lockon_lines", GpuFormat.RGBA8_UNORM, 1);
//?}
    private LineRenderHelper() {}

    static void drawLines(Minecraft minecraft, Consumer<VertexConsumer> drawer) {
        RenderType renderType = RenderTypes.lines();
        StagedVertexBuffer staged = minecraft.gameRenderer.renderBuffers().stagedVertexBuffer();
        StagedVertexBuffer.Draw draw = staged.appendDraw(renderType.format(), renderType.primitiveTopology());
        VertexConsumer consumer = staged.getVertexBuilder(draw);
        drawer.accept(consumer);
        staged.upload();
        try {
            StagedVertexBuffer.ExecuteInfo executeInfo = staged.getExecuteInfo(draw);
//? if >=26.3 {
            if (executeInfo == null) return;
            RenderTarget target = minecraft.gameRenderer.mainRenderTarget();
            GpuTextureView colorView = target.getColorTextureView();
            if (colorView == null) return;
            GpuTextureView depthView = target.getDepthTextureView();
            PreparedRenderType prepared = renderType.prepare();
//? if >=26.4 {
//            RenderPassLayout passLayout = depthView != null ? PASS_LAYOUT_COLOR_DEPTH : PASS_LAYOUT_COLOR_ONLY;
//            try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
//                    () -> "camera_lockon_lines", passLayout, colorView, Optional.empty(), depthView, OptionalDouble.empty())) {
//?} else {
            try (RenderPass pass = depthView != null
                    ? RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                            () -> "camera_lockon_lines", colorView, Optional.empty(), depthView, OptionalDouble.empty())
                    : RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                            () -> "camera_lockon_lines", colorView, Optional.empty())) {
//?}
                prepared.drawFromBuffer(executeInfo, pass);
//?} else {
//            if (executeInfo != null) {
//                renderType.prepare().drawFromBuffer(executeInfo);
//?}
            }
        } finally {
            staged.endDraw();
        }
    }
}
//?}
