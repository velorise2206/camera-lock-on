package com.velorise.cameralockon;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CameraLockOnConfigTest {

    @Test
    void saveAndReloadPreservesConfiguredValues(@TempDir Path tempDir) {
        Path cfg = tempDir.resolve("camera_lockon.json");
        CameraLockOnConfig.initialize(cfg);

        CameraLockOnConfig.LOCK_ON_RANGE.set(42.5D);
        CameraLockOnConfig.SMART_LOCK.set(false);
        CameraLockOnConfig.HUD_SCALE.set(1.25D);
        CameraLockOnConfig.HUD_OFFSET_X.set(18);
        CameraLockOnConfig.PROJECTILE_ASSIST_MODE.set(CameraLockOnConfig.ProjectileAssistMode.CAMERA.name());
        CameraLockOnConfig.CLIENT_SPEC.save();

        // Mutate in-memory then reload from disk
        CameraLockOnConfig.LOCK_ON_RANGE.set(10.0D);
        CameraLockOnConfig.SMART_LOCK.set(true);
        CameraLockOnConfig.CLIENT_SPEC.load();

        assertEquals(42.5D, CameraLockOnConfig.LOCK_ON_RANGE.get(), 1e-6);
        assertFalse(CameraLockOnConfig.SMART_LOCK.get());
        assertEquals(1.25D, CameraLockOnConfig.HUD_SCALE.get(), 1e-6);
        assertEquals(18, CameraLockOnConfig.HUD_OFFSET_X.get());
        assertEquals(CameraLockOnConfig.ProjectileAssistMode.CAMERA,
                CameraLockOnConfig.ProjectileAssistMode.fromConfig(CameraLockOnConfig.PROJECTILE_ASSIST_MODE.get()));
    }

    @Test
    void corruptedJsonFallsBackToDefaultsSafely(@TempDir Path tempDir) throws Exception {
        Path cfg = tempDir.resolve("corrupted.json");
        Files.writeString(cfg, "{ invalid json ::: [", StandardCharsets.UTF_8);

        assertDoesNotThrow(() -> CameraLockOnConfig.initialize(cfg));
        assertEquals(CameraLockOnConfig.DEFAULT_LOCK_ON_RANGE, CameraLockOnConfig.LOCK_ON_RANGE.get(), 1e-6);
        assertEquals(CameraLockOnConfig.DEFAULT_SMART_LOCK, CameraLockOnConfig.SMART_LOCK.get());
    }

    @Test
    void enumParsingAndCyclingHandleInvalidValuesGracefully() {
        assertEquals(CameraLockOnConfig.DEFAULT_LINE_OF_SIGHT_MODE,
                CameraLockOnConfig.LineOfSightMode.fromConfig("NOT_A_MODE"));
        assertEquals(CameraLockOnConfig.DEFAULT_AIM_PRESET,
                CameraLockOnConfig.AimPreset.fromConfig(null));
        assertEquals(CameraLockOnConfig.DEFAULT_HUD_STYLE,
                CameraLockOnConfig.HudStyle.fromConfig(""));

        CameraLockOnConfig.HudStyle start = CameraLockOnConfig.HudStyle.COMPACT;
        CameraLockOnConfig.HudStyle cursor = start;
        for (int i = 0; i < CameraLockOnConfig.HudStyle.values().length; i++) {
            cursor = cursor.next();
        }
        assertEquals(start, cursor, "HudStyle.next() should wrap cleanly back to start");
    }
}
