package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import cn.blockforge.generated.goetysupreme.renderer.LightningBoltBeamRenderer;

public class LightningBoltBeamRenderer<T extends AbstractHurtingProjectile> extends EntityRenderer<T> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "jerotes", "textures/entity/beam/ray.png");

    private static final int COLOR_I = 0x3296ff;
    private static final int COLOR_II = 0x8ac2ff;

    private static final int STRANDS = 5;

    private static final int SEGMENTS_BASE = 10;
    private static final int SEGMENTS_RANDOM_BOUND = 4;
    private static final int MAX_SEGMENTS = SEGMENTS_BASE + SEGMENTS_RANDOM_BOUND - 1;
    private static final int MAX_POINTS = MAX_SEGMENTS + 1;

    private static final float STRAND_HALF_WIDTH = 0.006F;

    private static final RandomSource STRAND_RANDOM = RandomSource.create(0L);
    private static final RandomSource COLOR_RANDOM = RandomSource.create(0L);

    private final double[] startAnchors = new double[STRANDS * 3];
    private final double[] endAnchors = new double[STRANDS * 3];
    private final double[] points = new double[MAX_POINTS * 3];

    private final int maxLife;
    private final float beamScale;

    public LightningBoltBeamRenderer(EntityRendererProvider.Context context, int maxLife, float beamScale) {
        super(context);
        this.maxLife = Math.max(1, maxLife);
        this.beamScale = beamScale;
    }

    @Override
    public int getBlockLightLevel(T entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        float life = entity.tickCount + partialTick;
        float half = this.maxLife / 2.0F;
        float fade = 1.0F - Mth.clamp((life - half) / half, 0.0F, 1.0F);
        if (fade > 0.01F) {
            this.renderBeam(entity, partialTick, life, fade, poseStack, buffer);
        }
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private void renderBeam(T entity, float partialTick, float life, float fade,
            PoseStack poseStack, MultiBufferSource buffer) {
        Vec3 motion = entity.getDeltaMovement();
        double forwardX;
        double forwardY;
        double forwardZ;
        if (motion.lengthSqr() > 1.0E-6D) {
            double motionLength = Math.sqrt(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z);
            if (motionLength < 1.0E-4D) {
                forwardX = 0.0D;
                forwardY = 0.0D;
                forwardZ = 0.0D;
            } else {
                forwardX = motion.x / motionLength;
                forwardY = motion.y / motionLength;
                forwardZ = motion.z / motionLength;
            }
        } else {
            forwardX = 0.0D;
            forwardY = 0.0D;
            forwardZ = 1.0D;
        }
        double startLocalX = -forwardX;
        double startLocalY = -forwardY - 0.15D;
        double startLocalZ = -forwardZ;
        double endLocalX = forwardX * 1.4D;
        double endLocalY = forwardY * 1.4D + 0.15D;
        double endLocalZ = forwardZ * 1.4D;

        float amplitude = 0.8F * fade * this.beamScale;
        int timeSeed = entity.tickCount / 2;
        int uuidHash = entity.getUUID().hashCode();
        int segments = SEGMENTS_BASE + entity.level().getRandom().nextInt(SEGMENTS_RANDOM_BOUND);
        int lineAlpha = (int) (230.0F * fade);

        for (int i = 0; i < STRANDS; ++i) {
            double angle = (i * 2) * Math.PI / 5.0D + timeSeed * 0.02D + uuidHash * 0.001D;
            double radius = 0.2D + 0.08D * Math.sin(timeSeed * 0.03D + i * 1.7D + uuidHash * 5.0E-4D);
            double endAngle = angle + 1.2D + uuidHash * 5.0E-4D;
            int index = i * 3;
            this.startAnchors[index] = startLocalX + radius * Math.cos(angle);
            this.startAnchors[index + 1] = startLocalY
                    + radius * 0.3D * Math.sin(angle * 1.3D + uuidHash * 0.001D);
            this.startAnchors[index + 2] = startLocalZ + radius * Math.sin(angle);
            this.endAnchors[index] = endLocalX + radius * Math.cos(endAngle);
            this.endAnchors[index + 1] = endLocalY
                    + radius * 0.3D * Math.sin(angle * 1.3D + 0.8D + uuidHash * 0.001D);
            this.endAnchors[index + 2] = endLocalZ + radius * Math.sin(endAngle);
        }

        VertexConsumer consumer = buffer.getBuffer(RenderType.lightning());
        Matrix4f matrix = poseStack.last().pose();

        for (int strand = 0; strand < STRANDS; ++strand) {
            int anchorIndex = (strand % 5) * 3;
            double startX = this.startAnchors[anchorIndex];
            double startY = this.startAnchors[anchorIndex + 1];
            double startZ = this.startAnchors[anchorIndex + 2];
            double endX = this.endAnchors[anchorIndex];
            double endY = this.endAnchors[anchorIndex + 1];
            double endZ = this.endAnchors[anchorIndex + 2];
            long seed = (long) uuidHash + (long) timeSeed * 137L + (long) segments * 31L + (long) strand * 7L;
            STRAND_RANDOM.setSeed(seed);

            int pointCount = 0;
            this.points[pointCount * 3] = startX;
            this.points[pointCount * 3 + 1] = startY;
            this.points[pointCount * 3 + 2] = startZ;
            ++pointCount;
            for (int i = 1; i < segments; ++i) {
                float t = (float) i / (float) segments;
                double baseX = Mth.lerp(t, startX, endX);
                double baseY = Mth.lerp(t, startY, endY);
                double baseZ = Mth.lerp(t, startZ, endZ);
                float envelope = (float) Math.sin(Math.PI * t);
                double noiseX = (STRAND_RANDOM.nextDouble() - 0.5D) * 2.0D * amplitude * envelope;
                double noiseY = (STRAND_RANDOM.nextDouble() - 0.5D) * 1.8D * amplitude * envelope;
                double noiseZ = (STRAND_RANDOM.nextDouble() - 0.5D) * 2.0D * amplitude * envelope;
                double timeOffset = timeSeed * 0.02D;
                double wave1 = Math.sin(t * 18.0D + strand * 1.7D + timeOffset + uuidHash * 3.0E-4D)
                        * 0.35D * amplitude * envelope;
                double wave2 = Math.cos(t * 15.0D + strand * 2.3D + timeOffset * 1.2D + uuidHash * 4.0E-4D)
                        * 0.35D * amplitude * envelope;
                double wave3 = Math.sin(t * 20.0D + strand * 3.1D + timeOffset * 0.8D + uuidHash * 2.0E-4D)
                        * 0.3D * amplitude * envelope;
                this.points[pointCount * 3] = baseX + (noiseX + wave1);
                this.points[pointCount * 3 + 1] = baseY + (noiseY + wave2 * 0.6D);
                this.points[pointCount * 3 + 2] = baseZ + (noiseZ + wave3);
                ++pointCount;
            }
            this.points[pointCount * 3] = endX;
            this.points[pointCount * 3 + 1] = endY;
            this.points[pointCount * 3 + 2] = endZ;
            ++pointCount;

            COLOR_RANDOM.setSeed((long) strand * 137L + (long) timeSeed * 7L);
            float shift = COLOR_RANDOM.nextFloat();
            int r = Mth.clamp((int) (channel(COLOR_I, 16) * shift + channel(COLOR_II, 16) * (1.5F - shift)), 0, 255);
            int g = Mth.clamp((int) (channel(COLOR_I, 8) * shift + channel(COLOR_II, 8) * (1.5F - shift)), 0, 255);
            int b = Mth.clamp((int) (channel(COLOR_I, 0) * shift + channel(COLOR_II, 0) * (1.5F - shift)), 0, 255);
            float brightFactor = 0.7F + 0.3F * (strand % 3) / 2.0F;
            r = (int) (r * brightFactor);
            g = (int) (g * brightFactor);
            b = (int) (b * brightFactor);

            for (int segIdx = 0; segIdx < pointCount - 1; ++segIdx) {
                this.renderSegment(consumer, matrix, this.points, segIdx * 3, (segIdx + 1) * 3,
                        STRAND_HALF_WIDTH * 6.0F, r, g, b, (int) (lineAlpha * 0.2F));
                this.renderSegment(consumer, matrix, this.points, segIdx * 3, (segIdx + 1) * 3,
                        STRAND_HALF_WIDTH, r, g, b, lineAlpha);
            }
        }
    }

    private void renderSegment(VertexConsumer consumer, org.joml.Matrix4f matrix, double[] pts,
            int from, int to, float halfWidth, int r, int g, int b, int alpha) {
        double p0x = pts[from];
        double p0y = pts[from + 1];
        double p0z = pts[from + 2];
        double p1x = pts[to];
        double p1y = pts[to + 1];
        double p1z = pts[to + 2];
        double dirX = p1x - p0x;
        double dirY = p1y - p0y;
        double dirZ = p1z - p0z;
        double dirLengthSqr = dirX * dirX + dirY * dirY + dirZ * dirZ;
        if (dirLengthSqr < 1.0E-10D) {
            return;
        }
        double dirLength = Math.sqrt(dirLengthSqr);
        if (dirLength < 1.0E-4D) {
            dirX = 0.0D;
            dirY = 0.0D;
            dirZ = 0.0D;
        } else {
            dirX /= dirLength;
            dirY /= dirLength;
            dirZ /= dirLength;
        }
        double sideAX = -dirZ;
        double sideAY = 0.0D;
        double sideAZ = dirX;
        if (sideAX * sideAX + sideAY * sideAY + sideAZ * sideAZ < 1.0E-6D) {
            sideAX = 1.0D;
            sideAY = 0.0D;
            sideAZ = 0.0D;
        }
        double sideALength = Math.sqrt(sideAX * sideAX + sideAY * sideAY + sideAZ * sideAZ);
        if (sideALength < 1.0E-4D) {
            sideAX = 0.0D;
            sideAY = 0.0D;
            sideAZ = 0.0D;
        } else {
            sideAX /= sideALength;
            sideAY /= sideALength;
            sideAZ /= sideALength;
        }
        double sideBX = dirY * sideAZ - dirZ * sideAY;
        double sideBY = dirZ * sideAX - dirX * sideAZ;
        double sideBZ = dirX * sideAY - dirY * sideAX;
        double sideBLength = Math.sqrt(sideBX * sideBX + sideBY * sideBY + sideBZ * sideBZ);
        if (sideBLength < 1.0E-4D) {
            sideBX = 0.0D;
            sideBY = 0.0D;
            sideBZ = 0.0D;
        } else {
            sideBX /= sideBLength;
            sideBY /= sideBLength;
            sideBZ /= sideBLength;
        }
        this.renderQuad(consumer, matrix, pts, from, to, sideAX, sideAY, sideAZ,
                halfWidth, r, g, b, alpha);
        this.renderQuad(consumer, matrix, pts, from, to, sideBX, sideBY, sideBZ,
                halfWidth, r, g, b, alpha);
    }

    private void renderQuad(VertexConsumer consumer, org.joml.Matrix4f matrix, double[] pts,
            int from, int to, double sideX, double sideY, double sideZ, float halfWidth,
            int r, int g, int b, int alpha) {
        double scaleX = sideX * halfWidth;
        double scaleY = sideY * halfWidth;
        double scaleZ = sideZ * halfWidth;
        double a0x = pts[from] - scaleX;
        double a0y = pts[from + 1] - scaleY;
        double a0z = pts[from + 2] - scaleZ;
        double b0x = pts[from] + scaleX;
        double b0y = pts[from + 1] + scaleY;
        double b0z = pts[from + 2] + scaleZ;
        double a1x = pts[to] - scaleX;
        double a1y = pts[to + 1] - scaleY;
        double a1z = pts[to + 2] - scaleZ;
        double b1x = pts[to] + scaleX;
        double b1y = pts[to + 1] + scaleY;
        double b1z = pts[to + 2] + scaleZ;
        consumer.vertex(matrix, (float) a0x, (float) a0y, (float) a0z).color(r, g, b, alpha).endVertex();
        consumer.vertex(matrix, (float) b0x, (float) b0y, (float) b0z).color(r, g, b, alpha).endVertex();
        consumer.vertex(matrix, (float) b1x, (float) b1y, (float) b1z).color(r, g, b, alpha).endVertex();
        consumer.vertex(matrix, (float) a1x, (float) a1y, (float) a1z).color(r, g, b, alpha).endVertex();
    }

    private static int channel(int color, int shift) {
        return color >> shift & 0xFF;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return TEXTURE;
    }
}
