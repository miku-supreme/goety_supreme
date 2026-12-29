package cn.blockforge.generated.goetysupreme.model;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import cn.blockforge.generated.goetysupreme.entity.PrisonGolem;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.renderer.GolemClip;

/**
 * 监狱傀儡翻新后的模型。
 *
 * <p>骨架层级按基类 {@link AbstractGolemServantModel} 的名字摆放
 * （upper_body / head / left_arm / right_arm / left_leg / right_leg），
 * 这样行走、冲锋、攻击之间的衔接全部复用基类
 * 现成的 applyScaled / blendWalkingLegs / clipTick，不另写一套。</p>
 */
public final class PrisonGolemModel extends AbstractGolemServantModel<PrisonGolem> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "prison_golem"), "main");

    /** 原动画「走路」1.0 秒 = 20 tick。 */
    private static final float WALK_LENGTH = 20.0F;

    /** 原动画「冲锋」0.75 秒 = 15 tick。 */
    private static final float CHARGE_LENGTH = 15.0F;

    public PrisonGolemModel(ModelPart root) {
        super(root);
        parts=root.getAllParts().toArray(ModelPart[]::new);
    }

    final ModelPart[] parts;
    final org.joml.Vector3f keyframeBuffer=new org.joml.Vector3f();
    final java.util.Map<String,ModelPart> actionBones=new java.util.HashMap<>();
    private final java.util.Map<PrisonGolem,Blend> history=new java.util.WeakHashMap<>();
    // 同 WitherWarlordModel 的四刻全身过渡，缓存数组按实体隔离，同一帧重复绘制不推进。
    private static final class Blend {
        int mode;
        float last=Float.NEGATIVE_INFINITY, start=Float.NEGATIVE_INFINITY;
        final float[] previous, from;
        Blend(int n){previous=new float[n*6];from=new float[n*6];}
    }

    private void blend(PrisonGolem entity,int mode,float age){
        Blend state=history.computeIfAbsent(entity,key->new Blend(parts.length));
        if(age<state.last || age-state.last>4)state.start=Float.NEGATIVE_INFINITY;
        else if(state.mode!=mode){
            System.arraycopy(state.previous,0,state.from,0,state.previous.length);
            state.start=age;
        }
        float t=Math.min(1,(age-state.start)/4F);
        t=t*t*(3-2*t);
        float[] f=state.from,p=state.previous;
        int i=0;
        for(var part:parts){
            if(t<1){
                part.x=f[i]+(part.x-f[i])*t;part.y=f[i+1]+(part.y-f[i+1])*t;part.z=f[i+2]+(part.z-f[i+2])*t;
                part.xRot=angle(f[i+3],part.xRot,t);part.yRot=angle(f[i+4],part.yRot,t);part.zRot=angle(f[i+5],part.zRot,t);
            }
            p[i++]=part.x;p[i++]=part.y;p[i++]=part.z;p[i++]=part.xRot;p[i++]=part.yRot;p[i++]=part.zRot;
        }
        state.mode=mode;state.last=age;
    }
    private static float angle(float from,float to,float fraction){
        return from+net.minecraft.util.Mth.wrapDegrees((to-from)*net.minecraft.util.Mth.RAD_TO_DEG)*net.minecraft.util.Mth.DEG_TO_RAD*fraction;
    }

    @Override public void setupAnim(PrisonGolem entity, float swing, float amount, float age, float yaw, float pitch) {
        int action = entity.prisonAction();
        int mode;
        if (action < 0) {
            mode=-1;
            PrisonActions.apply(this, PrisonActions.WAKE, entity.actionAge(age)/20F);
        } else if (action > 0) {
            mode=1;
            PrisonActions.apply(this, PrisonActions.DEPLOY, entity.actionAge(age)/20F);
        } else if (entity.isCharging() && !entity.isAttackAnimating()) {
            mode=2;
            float phase = net.minecraft.util.Mth.frac(swing / (2F * (float)Math.PI));
            PrisonActions.apply(this, PrisonActions.CHARGE, phase * CHARGE_LENGTH / 20F);
        } else {
            mode=entity.isAttackAnimating()?3+entity.getAttackAnimation():0;
            super.setupAnim(entity,swing,amount,age,yaw,pitch);
        }
        blend(entity,mode,age);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 原模型外层 "body"(0,-7,0) + "上半身"(0,14,0) 合并为 (0,7,0)，
        // 与基类 upper_body 的 PartPose 一致，体形位置不变。
        PartDefinition upper = root.addOrReplaceChild("upper_body", CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-9.0F, -16.0F, -6.0F, 18.0F, 12.0F, 11.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 85).addBox(-9.0F, -16.0F, -6.0F, 18.0F, 12.0F, 11.0F, new CubeDeformation(0.3F))
                        .texOffs(2, 4).addBox(-6.0F, -13.3F, -6.4F, 2.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 70).addBox(-4.5F, -4.0F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.5F)),
                PartPose.offset(0.0F, 7.0F, 0.0F));

        upper.addOrReplaceChild("cube_r1", CubeListBuilder.create()
                        .texOffs(2, 2).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-5.0F, -13.0F, -6.5F, 0.0F, 0.0F, 0.7854F));

        upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(60, 21).addBox(-4.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(80, 21).addBox(-4.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F, new CubeDeformation(0.3F)),
                PartPose.offset(-9.0F, -14.0F, 0.0F));

        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(60, 58).addBox(0.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(80, 21).mirror().addBox(0.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F,
                                new CubeDeformation(0.3F)).mirror(false),
                PartPose.offset(9.0F, -14.0F, 0.0F));

        upper.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -11.0F, -5.5F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(24, 0).addBox(-1.0F, -4.0F, -7.5F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 18).addBox(-4.0F, -6.0F, -5.5F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.3F))
                        .texOffs(82, 2).addBox(-4.0F, -11.0F, -5.5F, 8.0F, 11.0F, 8.0F, new CubeDeformation(0.5F)),
                PartPose.offset(0.0F, -15.0F, -2.0F));

        // 腿也是 body(0,-7,0) 里的子节点，同样合并成世界坐标。
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(37, 0).addBox(-3.5F, -3.0F, -3.0F, 6.0F, 16.0F, 5.0F),
                PartPose.offset(-4.0F, 11.0F, 0.0F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(60, 0).mirror()
                        .addBox(-3.5F, -3.0F, -3.0F, 6.0F, 16.0F, 5.0F).mirror(false),
                PartPose.offset(5.0F, 11.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public float walkLengthTicks() {
        return WALK_LENGTH;
    }

    @Override
    public float chargeLengthTicks() {
        return CHARGE_LENGTH;
    }

    /** 监狱傀儡没有火球动画，基类分支要求实现，走横扫即可。 */
    @Override
    public GolemClip fireballClip() {
        return sweepClip();
    }

    /** 中英文彩蛋名都忽略大小写和首尾空格。 */
    public static boolean isProForm(PrisonGolem golem) {
        Component name = golem.getCustomName();
        String value = name == null ? "" : name.getString().trim();
        return "pro prison golem".equalsIgnoreCase(value) || "监狱傀儡pro".equalsIgnoreCase(value);
    }


    private static final class Frame {
        final float tick;
        final float x;
        final float y;
        final float z;

        Frame(float tick, float x, float y, float z) {
            this.tick = tick;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static Frame[] frames(float... flat) {
        Frame[] out = new Frame[flat.length / 4];
        for (int i = 0; i < out.length; i++) {
            out[i] = new Frame(flat[i * 4], flat[i * 4 + 1], flat[i * 4 + 2], flat[i * 4 + 3]);
        }
        return out;
    }

    private static void rot(GolemClip clip, String bone, Frame[] rot) {
        GolemClip.Bone b = clip.track().bone(bone);
        for (Frame f : rot) {
            b.frame(f.tick, f.x, f.y, f.z, 0.0F, 0.0F, 0.0F, true);
        }
    }

    private static void rotOff(GolemClip clip, String bone, Frame[] rot, Frame[] off) {
        GolemClip.Bone b = clip.track().bone(bone);
        // 旋转和位移的关键帧时间点不一定一致（Blockbench 里可以分别打帧），
        // 以前用 min(长度) 配对，会把较长通道尾部的帧整个丢掉
        // —— 下砸动画的「手臂回 0」正好是这种尾部帧，导致手臂卡在砸下姿势（用户 2026-11-24）。
        // 改成按时间点并集合并，缺失的那一通道用线性插值补。
        java.util.TreeSet<Float> ticks = new java.util.TreeSet<>();
        for (Frame f : rot) {
            ticks.add(f.tick);
        }
        for (Frame f : off) {
            ticks.add(f.tick);
        }
        for (float tick : ticks) {
            float[] r = sampleChannel(rot, tick);
            float[] o = sampleChannel(off, tick);
            b.frame(tick, r[0], r[1], r[2], o[0], o[1], o[2], true);
        }
    }

    /** 取某个时间点上的三轴值；超出范围取端点，中间线性插值。 */
    private static float[] sampleChannel(Frame[] frames, float tick) {
        if (frames.length == 0) {
            return new float[] {0.0F, 0.0F, 0.0F};
        }
        if (frames.length == 1 || tick <= frames[0].tick) {
            return new float[] {frames[0].x, frames[0].y, frames[0].z};
        }
        Frame last = frames[frames.length - 1];
        if (tick >= last.tick) {
            return new float[] {last.x, last.y, last.z};
        }
        for (int i = 0; i < frames.length - 1; i++) {
            Frame a = frames[i];
            Frame b2 = frames[i + 1];
            if (tick >= a.tick && tick <= b2.tick) {
                float span = b2.tick - a.tick;
                float u = span <= 0.0F ? 0.0F : (tick - a.tick) / span;
                return new float[] {
                        a.x + (b2.x - a.x) * u,
                        a.y + (b2.y - a.y) * u,
                        a.z + (b2.z - a.z) * u};
            }
        }
        return new float[] {last.x, last.y, last.z};
    }

    /** 原动画「走路」，1.0 秒 = 20 tick，loop=True。 */
    public GolemClip walkClip() { return Cycles.WALK; }
    private static final class Cycles {
        // 轨道采样只写目标 ModelPart，不能每帧重建全部关键帧并重新合并时间点。
        static final GolemClip WALK=makeWalk(), CHARGE=makeCharge(), SWEEP=makeSweep(), SMASH=makeSmash();
    }
    private static GolemClip makeWalk() {
        GolemClip clip = new GolemClip(20);
        rotOff(clip, "head",
                frames(0F, 0F, 5F, 0F, 10F, 0F, -7.5F, 0F, 20F, 0F, 5F, 0F),
                frames(0F, 0F, 0F, 0F));
        rotOff(clip, "right_arm",
                frames(0F, -15F, 0F, 0F, 10F, 15F, 0F, 0F, 20F, -15F, 0F, 0F),
                frames(0F, 0F, 0F, -1F, 10F, 0F, 0F, 1F, 20F, 0F, 0F, -1F));
        rotOff(clip, "left_arm",
                frames(0F, 15F, 0F, 0F, 10F, -15F, 0F, 0F, 20F, 15F, 0F, 0F),
                frames(0F, 0F, 0F, 1F, 10F, 0F, 0F, -1F, 20F, 0F, 0F, 1F));
        rotOff(clip, "left_leg",
                frames(0F, 5F, 0F, 0F, 5F, 7.5F, 0F, 0F, 10F, -5F, 0F, 0F, 20F, 5F, 0F, 0F),
                frames(0F, 0F, 0F, 3F, 5F, 0F, 3F, 0F, 10F, 0F, 0F, -3F, 20F, 0F, 0F, 3F));
        rotOff(clip, "right_leg",
                frames(0F, -5F, 0F, 0F, 10F, 5F, 0F, 0F, 15F, 7.5F, 0F, 0F, 20F, -5F, 0F, 0F),
                frames(0F, 0F, 0F, -3F, 10F, 0F, 0F, 3F, 15F, 0F, 3F, 0F, 20F, 0F, 0F, -3F));
        rotOff(clip, "upper_body",
                frames(0F, 0F, -7.5F, 0F, 10F, 0F, 7.5F, 0F, 20F, 0F, -7.5F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 0F, 8.334F, 0F, -1F, 0F, 10F, 0F, 0F, 0F, 15F, 0F, 1F, 0F, 18.334F, 0F, -1F, 0F, 20F, 0F, 0F, 0F));
        return clip;
    }

    /** 原动画「冲锋」，0.75 秒 = 15 tick，loop=True。 */
    public GolemClip chargeClip() { return Cycles.CHARGE; }
    private static GolemClip makeCharge() {
        GolemClip clip = new GolemClip(15);
        rotOff(clip, "head",
                frames(0F, -5F, 0F, 0F, 4.166F, -11.3701F, 4.912F, -0.9349F, 7.5F, -5F, 0F, 0F, 11.666F, -11.3701F, -4.912F, 0.9349F, 15F, -5F, 0F, 0F),
                frames(0F, 0F, -1F, -1F, 15F, 0F, -1F, -1F));
        rotOff(clip, "right_arm",
                frames(0F, -7.5095F, -0.2178F, 4.9952F, 4.166F, -12.5095F, -0.2178F, 4.9952F, 7.5F, 1.1193F, -0.2178F, 4.9952F, 11.666F, 4.7979F, -0.2178F, 4.9952F, 15F, -7.5095F, -0.2178F, 4.9952F),
                frames(0F, 0F, 0F, 0F, 4.166F, 0F, 0F, -1F, 7.5F, 0F, 0F, 0F, 11.666F, 0F, 0.12F, 1.12F, 15F, 0F, 0F, 0F));
        rotOff(clip, "left_arm",
                frames(0F, 2.4905F, 0.2178F, -4.9952F, 4.166F, 6.9097F, 0.167F, -3.8303F, 7.5F, 1.9097F, 0.167F, -3.8303F, 11.666F, -13.316F, -0.0444F, -4.7908F, 15F, 2.4905F, 0.2178F, -4.9952F),
                frames(0F, 0F, 0F, 0F, 4.166F, 0F, 0F, 1F, 7.5F, 0F, 0F, 0F, 11.666F, 0F, 0.12F, -1.12F, 15F, 0F, 0F, 0F));
        rotOff(clip, "left_leg",
                frames(0F, 0F, 0F, 0F, 2.5F, 10F, 0F, 0F, 4.166F, 20F, 0F, 0F, 7.5F, 12.5F, 0F, 0F, 10F, -2.5F, 0F, 0F, 11.666F, 0F, 0F, 0F, 15F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 1F, 2.5F, 0F, 0F, 2F, 4.166F, 0F, 1F, 2F, 7.5F, 0F, 1F, -2F, 10F, 0F, 1F, -3F, 11.666F, 0F, 0F, -3F, 15F, 0F, 0F, 1F));
        rotOff(clip, "right_leg",
                frames(0F, 7.5F, 0F, 0F, 2.5F, -2.5F, 0F, 0F, 4.166F, 0F, 0F, 0F, 7.5F, 2.5F, 0F, 0F, 10F, 7.5F, 0F, 0F, 11.666F, 12.5F, 0F, 0F, 15F, 12.5F, 0F, 0F),
                frames(0F, 0F, 1F, -2F, 2.5F, 0F, 1F, -3F, 4.166F, 0F, 0F, -3F, 7.5F, 0F, 0F, 1F, 10F, 0F, 0F, 2F, 11.666F, 0F, 1F, 2F, 15F, 0F, 1F, -2F));
        rotOff(clip, "upper_body",
                frames(0F, 7.5F, 0F, 0F, 4.166F, 10.75F, -5F, 0F, 7.5F, 7.5F, 0F, 0F, 11.666F, 10.75F, 5F, 0F, 15F, 7.5F, 0F, 0F),
                frames(0F, 0F, 1F, 0F, 4.166F, 0F, -1F, 0F, 7.5F, 0F, 1F, 0F, 11.666F, 0F, -1F, 0F, 15F, 0F, 1F, 0F));
        return clip;
    }

    /** 原动画「横扫攻击」，1.25 秒 = 25 tick，loop=False。 */
    public GolemClip sweepClip() { return Cycles.SWEEP; }
    private static GolemClip makeSweep() {
        GolemClip clip = new GolemClip(25);
        rotOff(clip, "head",
                frames(0F, 0F, 0F, 0F, 6.666F, 24.2296F, -5.9045F, 4.231F, 10F, 20.2486F, -16.1712F, 2.9161F, 12.5F, -5.4437F, -6.7654F, 6.3858F, 19.166F, 3.9458F, -26.4317F, 2.8828F, 25F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 25F, 0F, 0F, 0F));
        rotOff(clip, "right_arm",
                frames(0F, 0F, 0F, 0F, 6.666F, -55.2187F, -46.0733F, 5.2105F, 10F, -115.3187F, -50.2469F, 51.7951F, 12.5F, -93.3146F, -15.1757F, 67.0165F, 14.166F, 8.8627F, -0.3592F, 69.3845F, 20F, 16.9392F, 29.0475F, 33.7098F, 25F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 6.666F, 0F, -2F, -3F, 10F, 0F, -1F, -5F, 12.5F, -1F, -1F, -3F, 14.166F, -1F, -1F, 2F, 20F, 0F, -3F, 3F, 25F, 0F, 0F, 0F));
        rotOff(clip, "left_arm",
                frames(0F, 0F, 0F, 0F, 6.666F, 5.1149F, -16.1303F, -21.7252F, 10F, -8.165F, -9.5042F, -27.9847F, 12.5F, 8.1681F, -8.3619F, -20.4809F, 14.166F, -21.6248F, 3.2563F, -25.1052F, 20F, -7.9848F, 12.4116F, -15.7178F, 25F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 6.666F, 0F, 0F, 1F, 10F, 0F, -1F, 2F, 14.166F, 0F, 0F, -1F, 20F, 0F, 0F, -2F, 25F, 0F, 0F, 0F));
        rotOff(clip, "left_leg",
                frames(0F, 0F, 0F, 0F, 6.666F, 5F, 0F, 0F, 10F, -2.5F, 0F, 0F, 12.5F, -10F, 0F, 0F, 14.166F, -2.5F, 0F, 0F, 19.166F, 9.1192F, -0.2488F, 0.0207F, 25F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 6.666F, 0F, 0F, -4F, 10F, 0F, -1F, -4F, 12.5F, 0F, -1F, -2F, 14.166F, 0F, 0F, 4F, 19.166F, 0F, 0.07F, 3.59F, 21.666F, 0F, 1.05F, 2.09F, 25F, 0F, 0F, 0F));
        rotOff(clip, "right_leg",
                frames(0F, 0F, 0F, 0F, 6.666F, 5F, -7.5F, 0F, 10F, 7.8189F, -7.1667F, -2.4981F, 12.5F, 5.3189F, -7.1667F, -2.4981F, 14.166F, 7.8189F, -7.1667F, -2.4981F, 19.166F, -3.0478F, -3.9275F, -1.369F, 23.334F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 6.666F, 0F, 0F, 1F, 10F, 0F, 0F, 3F, 12.5F, 0F, 0F, 2F, 14.166F, 0F, 0F, -2F, 19.166F, 0F, 0F, -2.36F, 23.334F, 0F, 0F, 0F));
        rotOff(clip, "upper_body",
                frames(0F, 0F, 0F, 0F, 6.666F, 12.5F, -20F, 7.5F, 10F, 16.1381F, -39.7122F, 8.478F, 12.5F, 24.0621F, -8.8825F, 4.4172F, 14.166F, 4.9575F, 27.6444F, -7.1001F, 20F, -5.4617F, 35.1131F, -7.9036F, 25F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 6.666F, 0F, -1F, -1F, 10F, 0F, 0F, 0F, 12.5F, 0F, -2F, -1F, 14.166F, 0F, -1F, 0F, 20F, 0F, 0F, 1F, 25F, 0F, 0F, 0F));
        return clip;
    }

    /** 原动画「下砸攻击」，1.8333 秒 = 37 tick，loop=False。 */
    public GolemClip smashClip() { return Cycles.SMASH; }
    private static GolemClip makeSmash() {
        GolemClip clip = new GolemClip(37);
        rotOff(clip, "head",
                frames(0F, 0F, 0F, 0F, 5F, -2.5F, 0F, 0F, 15F, -12.5F, 0F, 0F, 18.334F, -25F, 0F, 0F, 20F, -30F, 0F, 0F, 21.666F, 32.5F, 0F, 0F, 25F, 20F, 0F, 0F, 30F, -2.5F, 0F, 0F, 36.666F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 36.666F, 0F, 0F, 0F));
        rotOff(clip, "right_arm",
                frames(0F, 0F, 0F, 0F, 5F, -152.5F, 0F, 0F, 12.5F, -197.8521F, 1.3193F, -2.3601F, 15F, -203.6623F, 8.3108F, 18.256F, 18.334F, -205.8069F, 9.3072F, 20.5763F, 20F, -185.8265F, -3.1873F, 20.2093F, 21.666F, -80.0484F, -22.9152F, 16.8155F, 25F, -79.3527F, -22.8198F, 14.6991F, 30F, -57.3236F, -15.4429F, 16.1327F, 36.666F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 0F, 15F, 0F, 1F, 2F, 18.334F, 0F, 2F, 3F, 20F, 0F, 2F, 0F, 21.666F, 0F, -3F, -5F, 25F, 0F, -3F, -3F, 30F, 0F, -4F, -4F, 36.666F, 0F, 0F, 0F));
        rotOff(clip, "left_arm",
                frames(0F, 0F, 0F, 0F, 5F, -152.5F, 0F, 0F, 12.5F, -197.7815F, -2.0842F, -0.021F, 15F, -203.6624F, -8.3108F, -18.256F, 18.334F, -205.807F, -9.3072F, -20.5763F, 20F, -185.8266F, 3.1873F, -20.2093F, 21.666F, -80.0485F, 22.9152F, -16.8155F, 25F, -79.3528F, 22.8198F, -14.6991F, 30F, -57.3237F, 15.4429F, -16.1327F, 36.666F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 0F, 15F, 0F, 1F, 2F, 18.334F, 0F, 2F, 3F, 20F, 0F, 2F, 0F, 21.666F, 0F, -3F, -5F, 25F, 0F, -2F, -3F, 30F, 0F, -3F, -4F, 36.666F, 0F, 0F, 0F));
        rotOff(clip, "left_leg",
                frames(0F, 0F, 0F, 0F, 5F, 5F, 0F, 0F, 15F, -22.5F, 0F, 0F, 18.334F, -30F, 0F, 0F, 20F, -12.5F, 0F, 0F, 21.666F, 2.5F, 0F, 0F, 25F, -5F, 0F, 0F, 36.666F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 2F, -2F, 15F, 0F, 5F, -4F, 18.334F, 0F, 6F, -5F, 20F, 0F, 1F, -6F, 21.666F, 0F, -1F, -8F, 25F, 0F, -1F, -7F, 30F, 0F, 0F, -4F, 36.666F, 0F, 0F, 0F));
        rotOff(clip, "right_leg",
                frames(0F, 0F, 0F, 0F, 5F, 0F, 0F, 0F, 15F, 5F, 0F, 0F, 18.334F, 7.5F, 0F, 0F, 20F, 22.5F, 0F, 0F, 21.666F, 52.5F, 0F, 0F, 25F, 65F, 0F, 0F, 30F, 32.5F, 0F, 0F, 35.834F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 0F, 1F, 15F, 0F, 0F, 2F, 18.334F, 0F, 0F, 2F, 20F, 0F, -1F, 3F, 21.666F, 0F, -4F, 1F, 25F, 0F, -6F, -2F, 30F, 0F, -1F, 0F, 33.334F, 0F, 1.74F, 0.14F, 35.834F, 0F, 0F, 0F));
        rotOff(clip, "upper_body",
                frames(0F, 0F, 0F, 0F, 5F, -10F, 0F, 0F, 15F, -20F, 0F, 0F, 18.334F, -22.5F, 0F, 0F, 20F, 7.5F, 0F, 0F, 21.666F, 45F, 0F, 0F, 25F, 42.5F, 0F, 0F, 30F, 27.5F, 0F, 0F, 36.666F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 1F, 15F, 0F, 1F, 1F, 18.334F, 0F, 1F, 1F, 20F, 0F, -1F, 0F, 21.666F, 0F, -6F, -2F, 25F, 0F, -5F, -3F, 30F, 0F, -2F, -1F, 36.666F, 0F, 0F, 0F));
        return clip;
    }
}
