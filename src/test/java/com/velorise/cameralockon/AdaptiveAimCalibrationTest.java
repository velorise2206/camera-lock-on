package com.velorise.cameralockon;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdaptiveAimCalibrationTest {

    @Test
    void applyWithoutSamplesReturnsInputUnchanged() {
        Vec3 eye = new Vec3(0.0, 64.0, 0.0);
        Vec3 target = new Vec3(12.0, 65.5, -8.0);
        Vec3 result = AdaptiveAimCalibration.apply(target, eye);
        assertNotNull(result);
        assertEquals(target.x, result.x, 1e-6);
        assertEquals(target.y, result.y, 1e-6);
        assertEquals(target.z, result.z, 1e-6);
    }

    @Test
    void applyHandlesZeroDistanceWithoutNaN() {
        Vec3 same = new Vec3(5.0, 70.0, 5.0);
        Vec3 result = AdaptiveAimCalibration.apply(same, same);
        assertNotNull(result);
        assertFalse(Double.isNaN(result.x) || Double.isNaN(result.y) || Double.isNaN(result.z));
    }
}
