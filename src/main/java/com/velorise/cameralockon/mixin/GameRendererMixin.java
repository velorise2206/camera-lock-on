//? if >=26.4 {
//package com.velorise.cameralockon.mixin;
//
//import com.mojang.blaze3d.systems.RenderSystem;
//import com.mojang.blaze3d.vertex.PoseStack;
//import com.velorise.cameralockon.LockOnController;
//import com.velorise.cameralockon.ProjectileTrajectoryRenderer;
//import com.velorise.cameralockon.ThirdPersonAimRayRenderer;
//import com.velorise.cameralockon.ThirdPersonCameraController;
//import net.minecraft.client.Camera;
//import net.minecraft.client.DeltaTracker;
//import net.minecraft.client.Minecraft;
//import net.minecraft.client.renderer.GameRenderer;
//import org.joml.Matrix4f;
//import org.joml.Matrix4fStack;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//import org.spongepowered.asm.mixin.injection.Inject;
//import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//
//@Mixin(GameRenderer.class)
//public abstract class GameRendererMixin {
//    @Inject(method = "update", at = @At("HEAD"))
//    private void cameraLockOn$updateCamera(DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
//        ThirdPersonCameraController.captureMouseLook();
//        LockOnController.updateCameraAngles();
//    }
//
//    @Inject(
//            method = "renderLevel",
//            at = @At(
//                    value = "INVOKE",
//                    target = "Lnet/minecraft/client/renderer/LevelRenderer;render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Z)V",
//                    shift = At.Shift.AFTER
//            )
//    )
//    private void cameraLockOn$renderWorldOverlays(CallbackInfo callbackInfo) {
//        Minecraft mc = Minecraft.getInstance();
//        if (mc.level == null || mc.player == null) return;
//        PoseStack poseStack = new PoseStack();
//        Camera camera = mc.gameRenderer.mainCamera();
//        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
//        Matrix4fStack mvStack = RenderSystem.getModelViewStack();
//        mvStack.pushMatrix();
//        mvStack.mul(camera.getViewRotationMatrix(new Matrix4f()));
//        try {
//            LockOnController.renderReticle(poseStack, camera, partialTick);
//            ThirdPersonAimRayRenderer.render(poseStack, camera, partialTick);
//            ProjectileTrajectoryRenderer.render(poseStack, camera, partialTick);
//        } finally {
//            mvStack.popMatrix();
//        }
//    }
//}
//?} elif =26.3 {
package com.velorise.cameralockon.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.velorise.cameralockon.LockOnController;
import com.velorise.cameralockon.ProjectileTrajectoryRenderer;
import com.velorise.cameralockon.ThirdPersonAimRayRenderer;
import com.velorise.cameralockon.ThirdPersonCameraController;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "update", at = @At("HEAD"))
    private void cameraLockOn$updateCamera(DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
        ThirdPersonCameraController.captureMouseLook();
        LockOnController.updateCameraAngles();
    }

    @Inject(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lorg/joml/Vector4f;ZZ)V",
                    shift = At.Shift.AFTER
            )
    )
    private void cameraLockOn$renderWorldOverlays(CallbackInfo callbackInfo) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        PoseStack poseStack = new PoseStack();
        Camera camera = mc.gameRenderer.mainCamera();
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Matrix4fStack mvStack = RenderSystem.getModelViewStack();
        mvStack.pushMatrix();
        mvStack.mul(camera.getViewRotationMatrix(new Matrix4f()));
        try {
            LockOnController.renderReticle(poseStack, camera, partialTick);
            ThirdPersonAimRayRenderer.render(poseStack, camera, partialTick);
            ProjectileTrajectoryRenderer.render(poseStack, camera, partialTick);
        } finally {
            mvStack.popMatrix();
        }
    }
}
//?} elif =26.2 {
//package com.velorise.cameralockon.mixin;
//
//import com.mojang.blaze3d.systems.RenderSystem;
//import com.mojang.blaze3d.vertex.PoseStack;
//import com.velorise.cameralockon.LockOnController;
//import com.velorise.cameralockon.ProjectileTrajectoryRenderer;
//import com.velorise.cameralockon.ThirdPersonAimRayRenderer;
//import com.velorise.cameralockon.ThirdPersonCameraController;
//import net.minecraft.client.Camera;
//import net.minecraft.client.DeltaTracker;
//import net.minecraft.client.Minecraft;
//import net.minecraft.client.renderer.GameRenderer;
//import org.joml.Matrix4f;
//import org.joml.Matrix4fStack;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//import org.spongepowered.asm.mixin.injection.Inject;
//import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//
//@Mixin(GameRenderer.class)
//public abstract class GameRendererMixin {
//    @Inject(method = "update", at = @At("HEAD"))
//    private void cameraLockOn$updateCamera(DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
//        ThirdPersonCameraController.captureMouseLook();
//        LockOnController.updateCameraAngles();
//    }
//
//    @Inject(
//            method = "renderLevel",
//            at = @At(
//                    value = "INVOKE",
//                    target = "Lnet/minecraft/client/renderer/LevelRenderer;render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lorg/joml/Matrix4fc;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
//                    shift = At.Shift.AFTER
//            )
//    )
//    private void cameraLockOn$renderWorldOverlays(DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
//        Minecraft mc = Minecraft.getInstance();
//        if (mc.level == null || mc.player == null) return;
//        PoseStack poseStack = new PoseStack();
//        Camera camera = mc.gameRenderer.mainCamera();
//        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
//        Matrix4fStack mvStack = RenderSystem.getModelViewStack();
//        mvStack.pushMatrix();
//        mvStack.mul(camera.getViewRotationMatrix(new Matrix4f()));
//        try {
//            LockOnController.renderReticle(poseStack, camera, partialTick);
//            ThirdPersonAimRayRenderer.render(poseStack, camera, partialTick);
//            ProjectileTrajectoryRenderer.render(poseStack, camera, partialTick);
//        } finally {
//            mvStack.popMatrix();
//        }
//    }
//}
//?} elif =26.1 {
//package com.velorise.cameralockon.mixin;
//
//import com.mojang.blaze3d.systems.RenderSystem;
//import com.mojang.blaze3d.vertex.PoseStack;
//import com.velorise.cameralockon.LockOnController;
//import com.velorise.cameralockon.ProjectileTrajectoryRenderer;
//import com.velorise.cameralockon.ThirdPersonAimRayRenderer;
//import com.velorise.cameralockon.ThirdPersonCameraController;
//import net.minecraft.client.Camera;
//import net.minecraft.client.DeltaTracker;
//import net.minecraft.client.Minecraft;
//import net.minecraft.client.renderer.GameRenderer;
//import org.joml.Matrix4f;
//import org.joml.Matrix4fStack;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//import org.spongepowered.asm.mixin.injection.Inject;
//import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//
//@Mixin(GameRenderer.class)
//public abstract class GameRendererMixin {
//    @Inject(method = "update", at = @At("HEAD"))
//    private void cameraLockOn$updateCamera(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo callbackInfo) {
//        ThirdPersonCameraController.captureMouseLook();
//        LockOnController.updateCameraAngles();
//    }
//
//    @Inject(
//            method = "renderLevel",
//            at = @At(
//                    value = "INVOKE",
//                    target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lorg/joml/Matrix4fc;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;ZLnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;)V",
//                    shift = At.Shift.AFTER
//            )
//    )
//    private void cameraLockOn$renderWorldOverlays(DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
//        Minecraft mc = Minecraft.getInstance();
//        if (mc.level == null || mc.player == null) return;
//        PoseStack poseStack = new PoseStack();
//        Camera camera = mc.gameRenderer.getMainCamera();
//        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
//        Matrix4fStack mvStack = RenderSystem.getModelViewStack();
//        mvStack.pushMatrix();
//        mvStack.mul(camera.getViewRotationMatrix(new Matrix4f()));
//        try {
//            LockOnController.renderReticle(poseStack, camera, partialTick);
//            ThirdPersonAimRayRenderer.render(poseStack, camera, partialTick);
//            ProjectileTrajectoryRenderer.render(poseStack, camera, partialTick);
//        } finally {
//            mvStack.popMatrix();
//        }
//    }
//}
//?} elif (fabric && =1.21.11) || (neoforge && =1.21.11) || =1.21.1 {
//package com.velorise.cameralockon.mixin;
//
//import com.velorise.cameralockon.LockOnController;
//import com.velorise.cameralockon.ThirdPersonCameraController;
//import net.minecraft.client.DeltaTracker;
//import net.minecraft.client.renderer.GameRenderer;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//import org.spongepowered.asm.mixin.injection.Inject;
//import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//
///** Captures free camera mouse input before player aim assistance is applied. */
//@Mixin(GameRenderer.class)
//public abstract class GameRendererMixin {
//    @Inject(method = "renderLevel", at = @At("HEAD"))
//    private void cameraLockOn$updateCamera(
//            DeltaTracker deltaTracker,
//            CallbackInfo callbackInfo
//    ) {
//        ThirdPersonCameraController.captureMouseLook();
//        LockOnController.updateCameraAngles();
//    }
//}
//?} elif (forge && =1.21.11) {
//package com.velorise.cameralockon.mixin;
//
//import com.mojang.blaze3d.systems.RenderSystem;
//import com.mojang.blaze3d.vertex.PoseStack;
//import com.velorise.cameralockon.LockOnController;
//import com.velorise.cameralockon.ProjectileTrajectoryRenderer;
//import com.velorise.cameralockon.ThirdPersonAimRayRenderer;
//import com.velorise.cameralockon.ThirdPersonCameraController;
//import net.minecraft.client.Camera;
//import net.minecraft.client.DeltaTracker;
//import net.minecraft.client.Minecraft;
//import net.minecraft.client.renderer.GameRenderer;
//import org.joml.Matrix4f;
//import org.joml.Matrix4fStack;
//import org.joml.Quaternionf;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//import org.spongepowered.asm.mixin.injection.Inject;
//import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//
//@Mixin(GameRenderer.class)
//public abstract class GameRendererMixin {
//    @Inject(method = "renderLevel", at = @At("HEAD"))
//    private void cameraLockOn$updateCamera(DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
//        ThirdPersonCameraController.captureMouseLook();
//        LockOnController.updateCameraAngles();
//    }
//
//    @Inject(
//            method = "renderLevel",
//            at = @At(
//                    value = "INVOKE",
//                    target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
//                    shift = At.Shift.AFTER
//            )
//    )
//    private void cameraLockOn$renderWorldOverlays(DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
//        Minecraft mc = Minecraft.getInstance();
//        if (mc.level == null || mc.player == null) return;
//        PoseStack poseStack = new PoseStack();
//        Camera camera = mc.gameRenderer.getMainCamera();
//        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
//        Matrix4fStack mvStack = RenderSystem.getModelViewStack();
//        mvStack.pushMatrix();
//        mvStack.mul(new Matrix4f().rotation(camera.rotation().conjugate(new Quaternionf())));
//        try {
//            LockOnController.renderReticle(poseStack, camera, partialTick);
//            ThirdPersonAimRayRenderer.render(poseStack, camera, partialTick);
//            ProjectileTrajectoryRenderer.render(poseStack, camera, partialTick);
//        } finally {
//            mvStack.popMatrix();
//        }
//    }
//}
//?} elif =1.20.1 {
//package com.velorise.cameralockon.mixin;
//
//import com.mojang.blaze3d.vertex.PoseStack;
//import com.velorise.cameralockon.LockOnController;
//import com.velorise.cameralockon.ThirdPersonCameraController;
//import net.minecraft.client.renderer.GameRenderer;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//import org.spongepowered.asm.mixin.injection.Inject;
//import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//
///** Captures free camera mouse input before player aim assistance is applied. */
//@Mixin(GameRenderer.class)
//public abstract class GameRendererMixin {
//    @Inject(method = "renderLevel", at = @At("HEAD"))
//    private void cameraLockOn$updateCamera(
//            float partialTick,
//            long finishTimeNano,
//            PoseStack poseStack,
//            CallbackInfo callbackInfo
//    ) {
//        ThirdPersonCameraController.captureMouseLook();
//        LockOnController.updateCameraAngles();
//    }
//}
//?}
