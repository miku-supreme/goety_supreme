package com.Polarice3.Goety.utils;

import net.minecraft.world.phys.Vec3;

public class TrailEffect {

    public TrailEffect(float width, float length) {
    }

    public void update(Vec3 pos) {
    }

    public void prepareRender(Vec3 pos, float partialTicks) {
    }

    public float getWidth() {
        return 0.0F;
    }

    @FunctionalInterface
    public interface TrailOffsetFunction {
        TrailOffsetFunction FACE_CAMERA = (look, camXRot, camYRot, tangent) -> tangent.cross(look);

        Vec3 calculateTrailOffset(Vec3 look, float camXRot, float camYRot, Vec3 tangent);
    }
}
