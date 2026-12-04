//? if fabric && >=1.21.11 && <=26.3 {
package com.velorise.cameralockon;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Path;
import java.util.Map;

public final class PlatformBridge {
    private PlatformBridge() {}

    public static Path configDirectory() {
        return FabricLoader.getInstance().getConfigDir().resolve(CameraLockOn.MODID);
    }

    public static boolean canSwordSweep(ItemStack stack) {
        return stack.is(ItemTags.SWORDS);
    }

    public static void collectMultipartSubEntities(LivingEntity target, Map<Entity, String> parts) {
        // Fabric vanilla multipart entities are handled directly via EnderDragonPart in MultipartDamageBoxResolver.
    }

    public static boolean isLoaderPartEntity(Entity part) {
        return part.getClass().getSimpleName().contains("PartEntity");
    }
}
//?} elif fabric && >=1.20.1 && <=1.21.1 {
//package com.velorise.cameralockon;
//
//import net.fabricmc.loader.api.FabricLoader;
//import net.minecraft.world.item.SwordItem;
//import net.minecraft.world.entity.Entity;
//import net.minecraft.world.entity.LivingEntity;
//import net.minecraft.world.item.ItemStack;
//
//import java.nio.file.Path;
//import java.util.Map;
//
//public final class PlatformBridge {
//    private PlatformBridge() {}
//
//    public static Path configDirectory() {
//        return FabricLoader.getInstance().getConfigDir().resolve(CameraLockOn.MODID);
//    }
//
//    public static boolean canSwordSweep(ItemStack stack) {
//        return stack.getItem() instanceof SwordItem;
//    }
//
//    public static void collectMultipartSubEntities(LivingEntity target, Map<Entity, String> parts) {
//        // Fabric vanilla multipart entities are handled directly via EnderDragonPart in MultipartDamageBoxResolver.
//    }
//
//    public static boolean isLoaderPartEntity(Entity part) {
//        return part.getClass().getSimpleName().contains("PartEntity");
//    }
//}
//?} elif neoforge && >=1.21.11 && <=26.3 {
//package com.velorise.cameralockon;
//
//import net.minecraft.tags.ItemTags;
//import net.minecraft.world.entity.Entity;
//import net.minecraft.world.entity.LivingEntity;
//import net.minecraft.world.item.ItemStack;
//import net.neoforged.fml.loading.FMLPaths;
//import net.neoforged.neoforge.entity.PartEntity;
//
//import java.nio.file.Path;
//import java.util.Map;
//
//public final class PlatformBridge {
//    private PlatformBridge() {}
//
//    public static Path configDirectory() {
//        return FMLPaths.CONFIGDIR.get().resolve(CameraLockOn.MODID);
//    }
//
//    public static boolean canSwordSweep(ItemStack stack) {
//        return stack.is(ItemTags.SWORDS);
//    }
//
//    public static void collectMultipartSubEntities(LivingEntity target, Map<Entity, String> parts) {
//        if (target.isMultipartEntity()) {
//            PartEntity<?>[] loaderParts = target.getParts();
//            if (loaderParts != null) {
//                for (int i = 0; i < loaderParts.length; i++) {
//                    parts.putIfAbsent(loaderParts[i], "multipart_part_" + i);
//                }
//            }
//        }
//    }
//
//    public static boolean isLoaderPartEntity(Entity part) {
//        return part instanceof PartEntity<?>;
//    }
//}
//?} elif neoforge && >=1.21.1 && <=1.21.1 {
//package com.velorise.cameralockon;
//
//import net.neoforged.neoforge.common.ItemAbilities;
//import net.minecraft.world.entity.Entity;
//import net.minecraft.world.entity.LivingEntity;
//import net.minecraft.world.item.ItemStack;
//import net.neoforged.fml.loading.FMLPaths;
//import net.neoforged.neoforge.entity.PartEntity;
//
//import java.nio.file.Path;
//import java.util.Map;
//
//public final class PlatformBridge {
//    private PlatformBridge() {}
//
//    public static Path configDirectory() {
//        return FMLPaths.CONFIGDIR.get().resolve(CameraLockOn.MODID);
//    }
//
//    public static boolean canSwordSweep(ItemStack stack) {
//        return stack.canPerformAction(ItemAbilities.SWORD_SWEEP);
//    }
//
//    public static void collectMultipartSubEntities(LivingEntity target, Map<Entity, String> parts) {
//        if (target.isMultipartEntity()) {
//            PartEntity<?>[] loaderParts = target.getParts();
//            if (loaderParts != null) {
//                for (int i = 0; i < loaderParts.length; i++) {
//                    parts.putIfAbsent(loaderParts[i], "multipart_part_" + i);
//                }
//            }
//        }
//    }
//
//    public static boolean isLoaderPartEntity(Entity part) {
//        return part instanceof PartEntity<?>;
//    }
//}
//?} elif forge && >=1.21.11 && <=26.3 {
//package com.velorise.cameralockon;
//
//import net.minecraft.tags.ItemTags;
//import net.minecraft.world.entity.Entity;
//import net.minecraft.world.entity.LivingEntity;
//import net.minecraft.world.item.ItemStack;
//import net.minecraftforge.entity.PartEntity;
//import net.minecraftforge.fml.loading.FMLPaths;
//
//import java.nio.file.Path;
//import java.util.Map;
//
//public final class PlatformBridge {
//    private PlatformBridge() {}
//
//    public static Path configDirectory() {
//        return FMLPaths.CONFIGDIR.get().resolve(CameraLockOn.MODID);
//    }
//
//    public static boolean canSwordSweep(ItemStack stack) {
//        return stack.is(ItemTags.SWORDS);
//    }
//
//    public static void collectMultipartSubEntities(LivingEntity target, Map<Entity, String> parts) {
//        if (target.isMultipartEntity()) {
//            PartEntity<?>[] loaderParts = target.getParts();
//            if (loaderParts != null) {
//                for (int i = 0; i < loaderParts.length; i++) {
//                    parts.putIfAbsent(loaderParts[i], "multipart_part_" + i);
//                }
//            }
//        }
//    }
//
//    public static boolean isLoaderPartEntity(Entity part) {
//        return part instanceof PartEntity<?>;
//    }
//}
//?} elif forge && >=1.20.1 && <=1.21.1 {
//package com.velorise.cameralockon;
//
//import net.minecraftforge.common.ToolActions;
//import net.minecraft.world.entity.Entity;
//import net.minecraft.world.entity.LivingEntity;
//import net.minecraft.world.item.ItemStack;
//import net.minecraftforge.entity.PartEntity;
//import net.minecraftforge.fml.loading.FMLPaths;
//
//import java.nio.file.Path;
//import java.util.Map;
//
//public final class PlatformBridge {
//    private PlatformBridge() {}
//
//    public static Path configDirectory() {
//        return FMLPaths.CONFIGDIR.get().resolve(CameraLockOn.MODID);
//    }
//
//    public static boolean canSwordSweep(ItemStack stack) {
//        return stack.canPerformAction(ToolActions.SWORD_SWEEP);
//    }
//
//    public static void collectMultipartSubEntities(LivingEntity target, Map<Entity, String> parts) {
//        if (target.isMultipartEntity()) {
//            PartEntity<?>[] loaderParts = target.getParts();
//            if (loaderParts != null) {
//                for (int i = 0; i < loaderParts.length; i++) {
//                    parts.putIfAbsent(loaderParts[i], "multipart_part_" + i);
//                }
//            }
//        }
//    }
//
//    public static boolean isLoaderPartEntity(Entity part) {
//        return part instanceof PartEntity<?>;
//    }
//}
//?}
