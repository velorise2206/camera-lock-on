//? if fabric && >=26.3 {
package com.velorise.cameralockon;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

/** Fabric 26.3 client entry point. */
public final class CameraLockOn implements ClientModInitializer {
    public static final String MODID = "camera_lockon";

    @Override
    public void onInitializeClient() {
        CameraLockOnConfig.initialize(
                PlatformBridge.configDirectory().resolve("camera_lockon-client.json")
        );

        KeyMapping[] mappings = new KeyMapping[] {
                LockOnController.LOCK_ON_KEY,
                LockOnController.SWITCH_TARGET_KEY,
                LockOnController.SWITCH_TARGET_PREVIOUS_KEY,
                LockOnController.PIN_TARGET_TYPE_KEY,
                LockOnController.OPEN_CONFIG_KEY,
                LockOnController.TOGGLE_AUTO_LOCK_KEY,
                LockOnController.TOGGLE_SMART_LOCK_KEY,
                LockOnController.TOGGLE_HOSTILE_ONLY_KEY,
                LockOnController.TOGGLE_HUD_KEY,
                LockOnController.CYCLE_TARGET_PRIORITY_KEY,
                LockOnController.CYCLE_SWITCH_MODE_KEY,
                LockOnController.CLEAR_PIN_KEY,
                LockOnController.CYCLE_CAMERA_POSITION_KEY,
                LockOnController.TOGGLE_AUTO_RELEASE_BOW_KEY,
                LockOnController.TOGGLE_AUTO_RECHARGE_BOW_KEY,
                LockOnController.CYCLE_PROJECTILE_ASSIST_KEY,
                LockOnController.CAMERA_X_DECREASE_KEY,
                LockOnController.CAMERA_X_INCREASE_KEY,
                LockOnController.CAMERA_Y_DECREASE_KEY,
                LockOnController.CAMERA_Y_INCREASE_KEY,
                LockOnController.CAMERA_Z_DECREASE_KEY,
                LockOnController.CAMERA_Z_INCREASE_KEY
        };
        for (KeyMapping mapping : mappings) {
            KeyMappingHelper.registerKeyMapping(mapping);
        }

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            TargetCycleController.clientTick();
            LockOnController.clientTick();
            TargetOutlineController.tick();
        });

        //? if >=26.4 {
        //HudElementRegistry.attachElementAfter(
        //        VanillaHudElements.CHAT,
        //        Identifier.fromNamespaceAndPath(MODID, "hud"),
        //        LockOnHudRenderer::render
        //);
        //?} else {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MODID, "hud"),
                (graphics, tickCounter) -> LockOnHudRenderer.render(graphics)
        );
        //?}

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (level.isClientSide() && entity instanceof LivingEntity living) {
                LockOnController.onEntityAttacked(living);
            }
            return InteractionResult.PASS;
        });
    }
}
//?} elif fabric && >=26.2 && <=26.2 {
//package com.velorise.cameralockon;
//
//import net.fabricmc.api.ClientModInitializer;
//import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
//import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
//import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
//import net.minecraft.client.KeyMapping;
//import net.minecraft.resources.Identifier;
//import net.minecraft.world.InteractionResult;
//import net.minecraft.world.entity.LivingEntity;
//
///** Fabric 26.2 client entry point. */
//public final class CameraLockOn implements ClientModInitializer {
//    public static final String MODID = "camera_lockon";
//
//    @Override
//    public void onInitializeClient() {
//        CameraLockOnConfig.initialize(
//                PlatformBridge.configDirectory().resolve("camera_lockon-client.json")
//        );
//
//        KeyMapping[] mappings = new KeyMapping[] {
//                LockOnController.LOCK_ON_KEY,
//                LockOnController.SWITCH_TARGET_KEY,
//                LockOnController.SWITCH_TARGET_PREVIOUS_KEY,
//                LockOnController.PIN_TARGET_TYPE_KEY,
//                LockOnController.OPEN_CONFIG_KEY,
//                LockOnController.TOGGLE_AUTO_LOCK_KEY,
//                LockOnController.TOGGLE_SMART_LOCK_KEY,
//                LockOnController.TOGGLE_HOSTILE_ONLY_KEY,
//                LockOnController.TOGGLE_HUD_KEY,
//                LockOnController.CYCLE_TARGET_PRIORITY_KEY,
//                LockOnController.CYCLE_SWITCH_MODE_KEY,
//                LockOnController.CLEAR_PIN_KEY,
//                LockOnController.CYCLE_CAMERA_POSITION_KEY,
//                LockOnController.TOGGLE_AUTO_RELEASE_BOW_KEY,
//                LockOnController.TOGGLE_AUTO_RECHARGE_BOW_KEY,
//                LockOnController.CYCLE_PROJECTILE_ASSIST_KEY,
//                LockOnController.CAMERA_X_DECREASE_KEY,
//                LockOnController.CAMERA_X_INCREASE_KEY,
//                LockOnController.CAMERA_Y_DECREASE_KEY,
//                LockOnController.CAMERA_Y_INCREASE_KEY,
//                LockOnController.CAMERA_Z_DECREASE_KEY,
//                LockOnController.CAMERA_Z_INCREASE_KEY
//        };
//        for (KeyMapping mapping : mappings) {
//            KeyMappingHelper.registerKeyMapping(mapping);
//        }
//
//        ClientTickEvents.END_CLIENT_TICK.register(client -> {
//            TargetCycleController.clientTick();
//            LockOnController.clientTick();
//            TargetOutlineController.tick();
//        });
//
//        HudElementRegistry.attachElementAfter(
//                VanillaHudElements.CHAT,
//                Identifier.fromNamespaceAndPath(MODID, "hud"),
//                (graphics, tickCounter) -> LockOnHudRenderer.render(graphics)
//        );
//
//        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
//            if (level.isClientSide() && entity instanceof LivingEntity living) {
//                LockOnController.onEntityAttacked(living);
//            }
//            return InteractionResult.PASS;
//        });
//    }
//}
//?} elif fabric && >=26.1 && <=26.1 {
//package com.velorise.cameralockon;
//
//import net.fabricmc.api.ClientModInitializer;
//import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
//import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
//import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
//import net.minecraft.client.KeyMapping;
//import net.minecraft.resources.Identifier;
//import net.minecraft.world.InteractionResult;
//import net.minecraft.world.entity.LivingEntity;
//
///** Fabric 26.1.2 client entry point. */
//public final class CameraLockOn implements ClientModInitializer {
//    public static final String MODID = "camera_lockon";
//
//    @Override
//    public void onInitializeClient() {
//        CameraLockOnConfig.initialize(
//                PlatformBridge.configDirectory().resolve("camera_lockon-client.json")
//        );
//
//        KeyMapping[] mappings = new KeyMapping[] {
//                LockOnController.LOCK_ON_KEY,
//                LockOnController.SWITCH_TARGET_KEY,
//                LockOnController.SWITCH_TARGET_PREVIOUS_KEY,
//                LockOnController.PIN_TARGET_TYPE_KEY,
//                LockOnController.OPEN_CONFIG_KEY,
//                LockOnController.TOGGLE_AUTO_LOCK_KEY,
//                LockOnController.TOGGLE_SMART_LOCK_KEY,
//                LockOnController.TOGGLE_HOSTILE_ONLY_KEY,
//                LockOnController.TOGGLE_HUD_KEY,
//                LockOnController.CYCLE_TARGET_PRIORITY_KEY,
//                LockOnController.CYCLE_SWITCH_MODE_KEY,
//                LockOnController.CLEAR_PIN_KEY,
//                LockOnController.CYCLE_CAMERA_POSITION_KEY,
//                LockOnController.TOGGLE_AUTO_RELEASE_BOW_KEY,
//                LockOnController.TOGGLE_AUTO_RECHARGE_BOW_KEY,
//                LockOnController.CYCLE_PROJECTILE_ASSIST_KEY,
//                LockOnController.CAMERA_X_DECREASE_KEY,
//                LockOnController.CAMERA_X_INCREASE_KEY,
//                LockOnController.CAMERA_Y_DECREASE_KEY,
//                LockOnController.CAMERA_Y_INCREASE_KEY,
//                LockOnController.CAMERA_Z_DECREASE_KEY,
//                LockOnController.CAMERA_Z_INCREASE_KEY
//        };
//        for (KeyMapping mapping : mappings) {
//            KeyMappingHelper.registerKeyMapping(mapping);
//        }
//
//        ClientTickEvents.END_CLIENT_TICK.register(client -> {
//            TargetCycleController.clientTick();
//            LockOnController.clientTick();
//            TargetOutlineController.tick();
//        });
//
//        HudElementRegistry.attachElementAfter(
//                VanillaHudElements.CHAT,
//                Identifier.fromNamespaceAndPath(MODID, "hud"),
//                (graphics, tickCounter) -> LockOnHudRenderer.render(graphics)
//        );
//
//        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
//            if (level.isClientSide() && entity instanceof LivingEntity living) {
//                LockOnController.onEntityAttacked(living);
//            }
//            return InteractionResult.PASS;
//        });
//    }
//}
//?} elif fabric && >=1.21.11 && <=1.21.11 {
//package com.velorise.cameralockon;
//
//import com.mojang.blaze3d.vertex.PoseStack;
//import net.fabricmc.api.ClientModInitializer;
//import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
//import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
//import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
//import net.minecraft.client.Camera;
//import net.minecraft.client.Minecraft;
//import net.minecraft.client.KeyMapping;
//import net.minecraft.world.InteractionResult;
//import net.minecraft.world.entity.LivingEntity;
//
///** Fabric 1.21.11 client entry point. */
//public final class CameraLockOn implements ClientModInitializer {
//    public static final String MODID = "camera_lockon";
//
//    @Override
//    public void onInitializeClient() {
//        CameraLockOnConfig.initialize(
//                PlatformBridge.configDirectory().resolve("camera_lockon-client.json")
//        );
//
//        registerKeyMappings();
//
//        // Cycle mode must consume Tab before the normal Smart switch handler.
//        ClientTickEvents.END_CLIENT_TICK.register(client -> {
//            TargetCycleController.clientTick();
//            LockOnController.clientTick();
//            TargetOutlineController.tick();
//        });
//
//        HudRenderCallback.EVENT.register((graphics, tickCounter) ->
//                LockOnHudRenderer.render(graphics)
//        );
//
//        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
//            PoseStack poseStack = context.matrices();
//            if (poseStack != null) {
//                Minecraft mc = Minecraft.getInstance();
//                Camera camera = mc.gameRenderer.getMainCamera();
//                float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
//                LockOnController.renderReticle(poseStack, camera, partialTick);
//                ThirdPersonAimRayRenderer.render(poseStack, camera, partialTick);
//                ProjectileTrajectoryRenderer.render(poseStack, camera, partialTick);
//            }
//        });
//
//        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
//            if (level.isClientSide() && entity instanceof LivingEntity living) {
//                LockOnController.onEntityAttacked(living);
//            }
//            return InteractionResult.PASS;
//        });
//    }
//
//    private static void registerKeyMappings() {
//        KeyMapping[] mappings = {
//                LockOnController.LOCK_ON_KEY,
//                LockOnController.SWITCH_TARGET_KEY,
//                LockOnController.SWITCH_TARGET_PREVIOUS_KEY,
//                LockOnController.PIN_TARGET_TYPE_KEY,
//                LockOnController.OPEN_CONFIG_KEY,
//                LockOnController.TOGGLE_AUTO_LOCK_KEY,
//                LockOnController.TOGGLE_SMART_LOCK_KEY,
//                LockOnController.TOGGLE_HOSTILE_ONLY_KEY,
//                LockOnController.TOGGLE_HUD_KEY,
//                LockOnController.CYCLE_TARGET_PRIORITY_KEY,
//                LockOnController.CYCLE_SWITCH_MODE_KEY,
//                LockOnController.CLEAR_PIN_KEY,
//                LockOnController.CYCLE_CAMERA_POSITION_KEY,
//                LockOnController.TOGGLE_AUTO_RELEASE_BOW_KEY,
//                LockOnController.TOGGLE_AUTO_RECHARGE_BOW_KEY,
//                LockOnController.CYCLE_PROJECTILE_ASSIST_KEY,
//                LockOnController.CAMERA_X_DECREASE_KEY,
//                LockOnController.CAMERA_X_INCREASE_KEY,
//                LockOnController.CAMERA_Y_DECREASE_KEY,
//                LockOnController.CAMERA_Y_INCREASE_KEY,
//                LockOnController.CAMERA_Z_DECREASE_KEY,
//                LockOnController.CAMERA_Z_INCREASE_KEY
//        };
//        for (KeyMapping mapping : mappings) {
//            KeyBindingHelper.registerKeyBinding(mapping);
//        }
//    }
//}
//?} elif fabric && >=1.21.1 && <=1.21.1 {
//package com.velorise.cameralockon;
//
//import com.mojang.blaze3d.vertex.PoseStack;
//import net.fabricmc.api.ClientModInitializer;
//import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
//import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
//import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
//import net.minecraft.client.KeyMapping;
//import net.minecraft.world.InteractionResult;
//import net.minecraft.world.entity.LivingEntity;
//
///** Fabric 1.21.1 client entry point. */
//public final class CameraLockOn implements ClientModInitializer {
//    public static final String MODID = "camera_lockon";
//
//    @Override
//    public void onInitializeClient() {
//        CameraLockOnConfig.initialize(
//                PlatformBridge.configDirectory().resolve("camera_lockon-client.json")
//        );
//
//        registerKeyMappings();
//
//        // Cycle mode must consume Tab before the normal Smart switch handler.
//        ClientTickEvents.END_CLIENT_TICK.register(client -> {
//            TargetCycleController.clientTick();
//            LockOnController.clientTick();
//            TargetOutlineController.tick();
//        });
//
//        HudRenderCallback.EVENT.register((graphics, tickCounter) ->
//                LockOnHudRenderer.render(graphics)
//        );
//
//        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
//            PoseStack poseStack = context.matrixStack();
//            if (poseStack != null) {
//                float partialTick = context.tickCounter().getGameTimeDeltaPartialTick(true);
//                LockOnController.renderReticle(poseStack, context.camera(), partialTick);
//                ThirdPersonAimRayRenderer.render(poseStack, context.camera(), partialTick);
//                ProjectileTrajectoryRenderer.render(poseStack, context.camera(), partialTick);
//            }
//        });
//
//        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
//            if (level.isClientSide() && entity instanceof LivingEntity living) {
//                LockOnController.onEntityAttacked(living);
//            }
//            return InteractionResult.PASS;
//        });
//    }
//
//    private static void registerKeyMappings() {
//        KeyMapping[] mappings = {
//                LockOnController.LOCK_ON_KEY,
//                LockOnController.SWITCH_TARGET_KEY,
//                LockOnController.SWITCH_TARGET_PREVIOUS_KEY,
//                LockOnController.PIN_TARGET_TYPE_KEY,
//                LockOnController.OPEN_CONFIG_KEY,
//                LockOnController.TOGGLE_AUTO_LOCK_KEY,
//                LockOnController.TOGGLE_SMART_LOCK_KEY,
//                LockOnController.TOGGLE_HOSTILE_ONLY_KEY,
//                LockOnController.TOGGLE_HUD_KEY,
//                LockOnController.CYCLE_TARGET_PRIORITY_KEY,
//                LockOnController.CYCLE_SWITCH_MODE_KEY,
//                LockOnController.CLEAR_PIN_KEY,
//                LockOnController.CYCLE_CAMERA_POSITION_KEY,
//                LockOnController.TOGGLE_AUTO_RELEASE_BOW_KEY,
//                LockOnController.TOGGLE_AUTO_RECHARGE_BOW_KEY,
//                LockOnController.CYCLE_PROJECTILE_ASSIST_KEY,
//                LockOnController.CAMERA_X_DECREASE_KEY,
//                LockOnController.CAMERA_X_INCREASE_KEY,
//                LockOnController.CAMERA_Y_DECREASE_KEY,
//                LockOnController.CAMERA_Y_INCREASE_KEY,
//                LockOnController.CAMERA_Z_DECREASE_KEY,
//                LockOnController.CAMERA_Z_INCREASE_KEY
//        };
//        for (KeyMapping mapping : mappings) {
//            KeyBindingHelper.registerKeyBinding(mapping);
//        }
//    }
//}
//?} elif fabric && >=1.20.1 && <=1.20.1 {
//package com.velorise.cameralockon;
//
//import com.mojang.blaze3d.vertex.PoseStack;
//import net.fabricmc.api.ClientModInitializer;
//import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
//import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
//import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
//import net.minecraft.client.KeyMapping;
//import net.minecraft.world.InteractionResult;
//import net.minecraft.world.entity.LivingEntity;
//
///** Fabric 1.20.1 client entry point. */
//public final class CameraLockOn implements ClientModInitializer {
//    public static final String MODID = "camera_lockon";
//
//    @Override
//    public void onInitializeClient() {
//        CameraLockOnConfig.initialize(
//                PlatformBridge.configDirectory().resolve("camera_lockon-client.json")
//        );
//
//        registerKeyMappings();
//
//        // Cycle mode must consume Tab before the normal Smart switch handler.
//        ClientTickEvents.END_CLIENT_TICK.register(client -> {
//            TargetCycleController.clientTick();
//            LockOnController.clientTick();
//            TargetOutlineController.tick();
//        });
//
//        HudRenderCallback.EVENT.register((graphics, partialTick) ->
//                LockOnHudRenderer.render(graphics)
//        );
//
//        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
//            PoseStack poseStack = context.matrixStack();
//            if (poseStack != null) {
//                float partialTick = context.tickDelta();
//                LockOnController.renderReticle(poseStack, context.camera(), partialTick);
//                ThirdPersonAimRayRenderer.render(poseStack, context.camera(), partialTick);
//                ProjectileTrajectoryRenderer.render(poseStack, context.camera(), partialTick);
//            }
//        });
//
//        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
//            if (level.isClientSide() && entity instanceof LivingEntity living) {
//                LockOnController.onEntityAttacked(living);
//            }
//            return InteractionResult.PASS;
//        });
//    }
//
//    private static void registerKeyMappings() {
//        KeyMapping[] mappings = {
//                LockOnController.LOCK_ON_KEY,
//                LockOnController.SWITCH_TARGET_KEY,
//                LockOnController.SWITCH_TARGET_PREVIOUS_KEY,
//                LockOnController.PIN_TARGET_TYPE_KEY,
//                LockOnController.OPEN_CONFIG_KEY,
//                LockOnController.TOGGLE_AUTO_LOCK_KEY,
//                LockOnController.TOGGLE_SMART_LOCK_KEY,
//                LockOnController.TOGGLE_HOSTILE_ONLY_KEY,
//                LockOnController.TOGGLE_HUD_KEY,
//                LockOnController.CYCLE_TARGET_PRIORITY_KEY,
//                LockOnController.CYCLE_SWITCH_MODE_KEY,
//                LockOnController.CLEAR_PIN_KEY,
//                LockOnController.CYCLE_CAMERA_POSITION_KEY,
//                LockOnController.TOGGLE_AUTO_RELEASE_BOW_KEY,
//                LockOnController.TOGGLE_AUTO_RECHARGE_BOW_KEY,
//                LockOnController.CYCLE_PROJECTILE_ASSIST_KEY,
//                LockOnController.CAMERA_X_DECREASE_KEY,
//                LockOnController.CAMERA_X_INCREASE_KEY,
//                LockOnController.CAMERA_Y_DECREASE_KEY,
//                LockOnController.CAMERA_Y_INCREASE_KEY,
//                LockOnController.CAMERA_Z_DECREASE_KEY,
//                LockOnController.CAMERA_Z_INCREASE_KEY
//        };
//        for (KeyMapping mapping : mappings) {
//            KeyBindingHelper.registerKeyBinding(mapping);
//        }
//    }
//}
//?} elif neoforge && >=1.21.11 && <=26.3 {
//package com.velorise.cameralockon;
//
//import net.neoforged.api.distmarker.Dist;
//import net.neoforged.fml.ModContainer;
//import net.neoforged.fml.common.Mod;
//import net.neoforged.fml.loading.FMLEnvironment;
//import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//
//@Mod(CameraLockOn.MODID)
//public class CameraLockOn {
//    public static final String MODID = "camera_lockon";
//
//    public CameraLockOn(ModContainer modContainer) {
//        if (FMLEnvironment.getDist() == Dist.CLIENT) {
//            CameraLockOnConfig.initialize(
//                    PlatformBridge.configDirectory().resolve("camera_lockon-client.json")
//            );
//            modContainer.registerExtensionPoint(
//                    IConfigScreenFactory.class,
//                    (mc, parent) -> new LockOnConfigScreen(parent)
//            );
//        }
//    }
//}
//?} elif neoforge && >=1.21.1 && <=1.21.1 {
//package com.velorise.cameralockon;
//
//import net.neoforged.api.distmarker.Dist;
//import net.neoforged.fml.ModContainer;
//import net.neoforged.fml.common.Mod;
//import net.neoforged.fml.loading.FMLEnvironment;
//import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//
//@Mod(CameraLockOn.MODID)
//public class CameraLockOn {
//    public static final String MODID = "camera_lockon";
//
//    public CameraLockOn(ModContainer modContainer) {
//        if (FMLEnvironment.dist == Dist.CLIENT) {
//            CameraLockOnConfig.initialize(
//                    PlatformBridge.configDirectory().resolve("camera_lockon-client.json")
//            );
//            modContainer.registerExtensionPoint(
//                    IConfigScreenFactory.class,
//                    (mc, parent) -> new LockOnConfigScreen(parent)
//            );
//        }
//    }
//}
//?} elif forge && >=1.21.11 && <=26.3 {
//package com.velorise.cameralockon;
//
//import net.minecraftforge.api.distmarker.Dist;
//import net.minecraftforge.fml.common.Mod;
//import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
//import net.minecraftforge.fml.loading.FMLEnvironment;
//
//@Mod(CameraLockOn.MODID)
//public class CameraLockOn {
//    public static final String MODID = "camera_lockon";
//
//    public CameraLockOn(FMLJavaModLoadingContext context) {
//        if (FMLEnvironment.dist == Dist.CLIENT) {
//            CameraLockOnConfig.initialize(
//                    PlatformBridge.configDirectory().resolve("camera_lockon-client.json")
//            );
//            ForgeClientEvents.initClient(context);
//        }
//    }
//}
//?} elif forge && >=1.21.1 && <=1.21.1 {
//package com.velorise.cameralockon;
//
//import net.minecraftforge.api.distmarker.Dist;
//import net.minecraftforge.client.ConfigScreenHandler;
//import net.minecraftforge.fml.common.Mod;
//import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
//import net.minecraftforge.fml.loading.FMLEnvironment;
//
//@Mod(CameraLockOn.MODID)
//public class CameraLockOn {
//    public static final String MODID = "camera_lockon";
//
//    public CameraLockOn(FMLJavaModLoadingContext context) {
//        if (FMLEnvironment.dist == Dist.CLIENT) {
//            CameraLockOnConfig.initialize(
//                    PlatformBridge.configDirectory().resolve("camera_lockon-client.json")
//            );
//            context.registerExtensionPoint(
//                    ConfigScreenHandler.ConfigScreenFactory.class,
//                    () -> new ConfigScreenHandler.ConfigScreenFactory(
//                            (mc, parent) -> new LockOnConfigScreen(parent)
//                    )
//            );
//        }
//    }
//}
//?} elif forge && >=1.20.1 && <=1.20.1 {
//package com.velorise.cameralockon;
//
//import net.minecraftforge.api.distmarker.Dist;
//import net.minecraftforge.client.ConfigScreenHandler;
//import net.minecraftforge.fml.DistExecutor;
//import net.minecraftforge.fml.ModLoadingContext;
//import net.minecraftforge.fml.common.Mod;
//import net.minecraftforge.fml.loading.FMLPaths;
//
///** Forge 1.20.1 entry point. The mod contains no server-side gameplay logic. */
//@Mod(CameraLockOn.MODID)
//public final class CameraLockOn {
//    public static final String MODID = "camera_lockon";
//
//    public CameraLockOn() {
//        CameraLockOnConfig.initialize(
//                FMLPaths.CONFIGDIR.get()
//                        .resolve(MODID)
//                        .resolve("camera_lockon-client.json")
//        );
//
//        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientOnly::registerConfigScreen);
//    }
//
//    private static final class ClientOnly {
//        private ClientOnly() {
//        }
//
//        private static void registerConfigScreen() {
//            ModLoadingContext.get().registerExtensionPoint(
//                    ConfigScreenHandler.ConfigScreenFactory.class,
//                    () -> new ConfigScreenHandler.ConfigScreenFactory(LockOnConfigScreen::new)
//            );
//        }
//    }
//}
//?}
