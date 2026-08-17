package com.mlgmagichoodini.animania.client.rendering;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ModelPose {

    private final Map<String, PartData> originalPose = new HashMap<>();
    private final Map<String, PartData> modelPose = new HashMap<>();
    private final Set<Field> originalFields = new HashSet<>();
    private final EntityModel<?> originalModel;

    private float poseStartTime = 0;
    private float originalStartTime = 0;

    public ModelPose(EntityModel<?> original, EntityModel<?> pose) {
        this.originalModel = original;

        try {
            Field[] fields = original.getClass().getDeclaredFields();
            for (Field f : fields) {
                f.setAccessible(true);
                if (ModelPart.class.isAssignableFrom(f.getType())) {
                    originalFields.add(f);
                    ModelPart part = (ModelPart) f.get(original);
                    originalPose.put(f.getName(), PartData.from(part));
                }
            }

            fields = pose.getClass().getDeclaredFields();
            for (Field f : fields) {
                f.setAccessible(true);
                if (ModelPart.class.isAssignableFrom(f.getType())) {
                    ModelPart part = (ModelPart) f.get(pose);
                    modelPose.put(f.getName(), PartData.from(part));
                }
            }
        } catch (Exception ignored) {}
    }

    public void transitionToPose(float totalAnimateTime, float passedTime) {
        if (originalStartTime != 0) originalStartTime = 0;
        if (poseStartTime == 0) poseStartTime = passedTime;

        float slide = totalAnimateTime <= 0 ? 1 : (passedTime - poseStartTime) / totalAnimateTime;
        slide = Math.min(slide, 1);

        applyTransition(modelPose, originalPose, slide);
    }

    public void transitionToNormal(float totalAnimateTime, float passedTime) {
        if (poseStartTime != 0) poseStartTime = 0;
        if (originalStartTime == 0) originalStartTime = passedTime;

        float slide = totalAnimateTime <= 0 ? 1 : (passedTime - originalStartTime) / totalAnimateTime;
        slide = Math.min(slide, 1);

        applyTransition(originalPose, modelPose, slide); // note: swapped from/to vs transitionToPose
    }

    private void applyTransition(Map<String, PartData> from, Map<String, PartData> to, float slide) {
        try {
            for (Field f : originalFields) {
                if (from.containsKey(f.getName()) && to.containsKey(f.getName())) {
                    ModelPart part = (ModelPart) f.get(originalModel);
                    PartData fromData = from.get(f.getName());
                    PartData toData = to.get(f.getName());

                    part.x = Mth.clampedLerp(fromData.x, toData.x, slide);
                    part.y = Mth.clampedLerp(fromData.y, toData.y, slide);
                    part.z = Mth.clampedLerp(fromData.z, toData.z, slide);

                    part.xRot = lerpRotation(fromData.xRot, toData.xRot, slide);
                    part.yRot = lerpRotation(fromData.yRot, toData.yRot, slide);
                    part.zRot = lerpRotation(fromData.zRot, toData.zRot, slide);

                    part.visible = !toData.hidden;
                }
            }
        } catch (Exception ignored) {}
    }

    private float lerpRotation(float from, float to, float slide) {
        double mul = 180 / Math.PI;
        double fromDeg = (from * mul) % 180 + 180;
        double toDeg   = (to   * mul) % 180 + 180;
        double lerped  = Mth.clampedLerp(fromDeg, toDeg, slide) - 180;
        return (float) (lerped / mul);
    }

    private static class PartData {
        final float x, y, z;
        final float xRot, yRot, zRot;
        final boolean hidden;

        PartData(float x, float y, float z, float xRot, float yRot, float zRot, boolean hidden) {
            this.x = x; this.y = y; this.z = z;
            this.xRot = xRot; this.yRot = yRot; this.zRot = zRot;
            this.hidden = hidden;
        }

        static PartData from(ModelPart part) {
            return new PartData(part.x, part.y, part.z, part.xRot, part.yRot, part.zRot, !part.visible);
        }
    }
}