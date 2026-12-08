package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.IfritClone;
import cn.blockforge.generated.goetysupreme.model.IfritCloneModel;
import cn.blockforge.generated.goetysupreme.util.Ifrit;
import com.Polarice3.Goety.client.render.ModRenderType;
import com.Polarice3.Goety.utils.ModelPartPose;
import com.Polarice3.Goety.utils.ModelSnapshot;
import com.Polarice3.Goety.utils.ModelUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 分身专用的残影渲染，照 {@link ClientIfritAfterimage} 1:1 改写。
 *
 * <p>区别只有两点：模型类型换成 {@link IfritCloneModel}，贴图仍用分身本体那张。
 * 触发条件和本体一致 —— {@code entity.isDodging()}，而 {@link IfritClone} 在出生和消失时
 * 会把 {@code fadeTicks} 置正，所以出现/消失都会自动带虚影。
 */
@OnlyIn(Dist.CLIENT)
public final class ClientIfritCloneAfterimage {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "textures/entity/ifrit/ifrit.png");

    private static final RenderType AFTERIMAGE = ModRenderType.entityTranslucentNoDepth(TEXTURE);

    private static final float INTERVAL = 1.0F;
    private static final float LIFESPAN = 5.0F;
    private static final int MAX_SNAPSHOTS = 32;
    private static final float MAX_ALPHA = 0.55F;

    private static final Map<Integer, Trail> TRAILS = new HashMap<>();

    private static final List<String> PART_NAMES = List.of(
            "root", "hip", "body", "shoulders", "neck", "head",
            "left_eye", "right_eye", "left_arm", "right_arm",
            "left_claw", "right_claw", "left_leg", "right_leg",
            "cape_left", "cape_right");

    private static final class Trail {
        final List<Pair<Vec3, ModelSnapshot>> snapshots = new ArrayList<>();
        float lastTick;
    }

    private ClientIfritCloneAfterimage() {
    }

    public static void render(IfritClone entity, IfritCloneModel mainModel, IfritCloneModel shadowModel,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTick) {
        // 时间基准必须和 renderOrphans 一致，否则两边算出的「过期」判断会对不上：
        // 实体路径用 tickCount、全局路径用 level.getGameTime()，快照 timestamp 记的是前者，
        // 全局路径拿后者去减 → 差了几万刻 → 每一帧都判定过期、拖尾全被删光。
        float age = entity.level().getGameTime() + partialTick;
        Trail trail = TRAILS.computeIfAbsent(entity.getId(), key -> new Trail());
        if (TRAILS.size() > 256) {
            TRAILS.clear();
            trail = TRAILS.computeIfAbsent(entity.getId(), key -> new Trail());
        }

        double x = Mth.lerp(partialTick, entity.xOld, entity.getX());
        double y = Mth.lerp(partialTick, entity.yOld, entity.getY());
        double z = Mth.lerp(partialTick, entity.zOld, entity.getZ());

        if (entity.isDodging() && !entity.isInvisible() && entity.deathTime <= 0
                && (trail.snapshots.isEmpty() || age - trail.lastTick > INTERVAL)) {
            float yaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
            Map<String, ModelPartPose> poses = ModelUtil.saveModelSnapshot(PART_NAMES,
                    name -> Optional.ofNullable(mainModel.part(name)));
            trail.snapshots.add(0, Pair.of(new Vec3(x, y, z), new ModelSnapshot(0.0F, yaw, age, poses)));
            trail.lastTick = age;
        }

        trail.snapshots.removeIf(pair -> age - pair.getSecond().timestamp() > LIFESPAN);
        while (trail.snapshots.size() > MAX_SNAPSHOTS) {
            trail.snapshots.remove(trail.snapshots.size() - 1);
        }
        if (trail.snapshots.isEmpty()) {
            return;
        }

        for (Pair<Vec3, ModelSnapshot> pair : trail.snapshots) {
            Vec3 at = pair.getFirst();
            ModelSnapshot snapshot = pair.getSecond();
            float alpha = (1.0F - Mth.clamp(age - snapshot.timestamp(), 0.0F, LIFESPAN) / LIFESPAN)
                    * MAX_ALPHA;
            if (alpha <= 0.0F) {
                continue;
            }
            ModelUtil.loadPoseFromSnapshot(snapshot.poses(),
                    name -> Optional.ofNullable(shadowModel.part(name)));
            poseStack.pushPose();
            poseStack.translate(at.x - x, at.y - y, at.z - z);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - snapshot.yRot()));
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0D, -1.501D, 0.0D);
            VertexConsumer consumer = buffer.getBuffer(AFTERIMAGE);
            shadowModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                    1.0F, 1.0F, 1.0F, alpha);
            poseStack.popPose();
        }
    }

    /**
     * 全局残影渲染：不依赖实体是否还活着。
     *
     * <p>舞会分身离场时是「本体直接消失、残影留在原地淡出」，而实体一旦 discard，
     * 渲染器就不会再被调用，普通路径画不出来了。这里提供一个独立入口，
     * 由 {@code RenderLevelStageEvent} 每帧调用，把所有还没过期的快照画完。
     *
     * <p>坐标是快照里存的绝对世界坐标，{@code poseStack} 由事件给的是世界原点，
     * 所以这里直接平移到 at 即可（不像实体路径那样要减去实体当前位置）。
     */
    public static void renderOrphans(IfritCloneModel shadowModel, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight, float age) {
        if (shadowModel == null || TRAILS.isEmpty()) {
            return;
        }
        java.util.Iterator<Map.Entry<Integer, Trail>> it = TRAILS.entrySet().iterator();
        while (it.hasNext()) {
            Trail trail = it.next().getValue();
            trail.snapshots.removeIf(pair -> age - pair.getSecond().timestamp() > LIFESPAN);
            if (trail.snapshots.isEmpty()) {
                it.remove();
                continue;
            }
            for (Pair<Vec3, ModelSnapshot> pair : trail.snapshots) {
                Vec3 at = pair.getFirst();
                ModelSnapshot snapshot = pair.getSecond();
                float alpha = (1.0F - Mth.clamp(age - snapshot.timestamp(), 0.0F, LIFESPAN) / LIFESPAN)
                        * MAX_ALPHA;
                if (alpha <= 0.0F) {
                    continue;
                }
                ModelUtil.loadPoseFromSnapshot(snapshot.poses(),
                        name -> Optional.of(shadowModel.part(name)));
                poseStack.pushPose();
                poseStack.translate(at.x, at.y, at.z);
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - snapshot.yRot()));
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                poseStack.translate(0.0D, -1.501D, 0.0D);
                VertexConsumer consumer = buffer.getBuffer(AFTERIMAGE);
                shadowModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                        1.0F, 1.0F, 1.0F, alpha);
                poseStack.popPose();
            }
        }
    }

    /** 某个实体是否还有未过期的残影（全局渲染用，避免重复画活着的实体）。 */
    public static boolean hasOrphan(int entityId) {
        Trail trail = TRAILS.get(entityId);
        return trail != null && !trail.snapshots.isEmpty();
    }

    /** 把某个实体的残影从表里摘掉（实体还活着时由它自己的渲染路径负责画）。 */
    public static void dropTrail(int entityId) {
        TRAILS.remove(entityId);
    }

    public static void invalidate() {
        TRAILS.clear();
    }
}
