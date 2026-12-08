package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.renderer.GolemClip;
import cn.blockforge.generated.goetysupreme.entity.AbstractGolemServant;
import cn.blockforge.generated.goetysupreme.model.AbominableSnowGolemModel;

public final class SnowGolemClips {

    public static final float IDLE_LENGTH = 60.0F;

    public static final float WALK_LENGTH = 15.0F;

    private SnowGolemClips() {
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
        rot(clip, bone, rot, false);
    }

    private static void rotSmooth(GolemClip clip, String bone, Frame[] rot) {
        rot(clip, bone, rot, true);
    }

    private static void rot(GolemClip clip, String bone, Frame[] rot, boolean smooth) {
        GolemClip.Bone b = clip.track().bone(bone);
        for (Frame f : rot) {
            b.frame(f.tick, f.x, f.y, f.z, 0.0F, 0.0F, 0.0F, smooth);
        }
    }

    private static void rotOff(GolemClip clip, String bone, Frame[] rot, Frame[] off) {
        rotOff(clip, bone, rot, off, false);
    }

    private static void rotOffSmooth(GolemClip clip, String bone, Frame[] rot, Frame[] off) {
        rotOff(clip, bone, rot, off, true);
    }

    private static void rotOff(GolemClip clip, String bone, Frame[] rot, Frame[] off, boolean smooth) {
        GolemClip.Bone b = clip.track().bone(bone);
        int n = Math.min(rot.length, off.length);
        for (int i = 0; i < n; i++) {
            b.frame(rot[i].tick, rot[i].x, rot[i].y, rot[i].z,
                    off[i].x, off[i].y, off[i].z, smooth);
        }
    }

    public static GolemClip idle() {
        GolemClip clip = new GolemClip(60);
        rotSmooth(clip, "head", frames(0F, 0F, 0F, 0F, 15F, 0F, -4F, 0F, 30F, 0F, 0F, 0F, 45F, 0F, 4F, 0F, 60F, 0F, 0F, 0F));
        rotSmooth(clip, "left_arm", frames(0F, 0.7788F, 0F, 0F, 15F, 1.8421F, 0F, 0F, 30F, -0.7788F, 0F, 0F, 45F, -1.8421F, 0F, 0F, 60F, 0.7788F, 0F, 0F));
        rotSmooth(clip, "right_arm", frames(0F, 0F, 0F, 0F, 15F, 2F, 0F, 0F, 30F, 0F, 0F, 0F, 45F, -2F, 0F, 0F, 60F, 0F, 0F, 0F));
        return clip;
    }

    public static GolemClip walk() {
        GolemClip clip = new GolemClip(15);
        rotSmooth(clip, "head", frames(0F, -5F, 0F, 0F, 4.166F, -11.33F, 0F, 0F, 7.5F, -5F, 0F, 0F, 11.666F, -11.33F, 0F, 0F, 15F, -5F, 0F, 0F));
        // 走路手臂的 z 轴清零：作者 BB 里没有内收，±4.9952/-3.8303/-4.5733 是导出时多出来的
        rotSmooth(clip, "right_arm", frames(0F, 2.4905F, 0.2178F, 0F, 4.166F, 6.9097F, 0.167F, 0F, 7.5F, 1.9097F, 0.167F, 0F, 11.666F, -10.8371F, 0.1994F, 0F, 15F, 2.4905F, 0.2178F, 0F));
        rotSmooth(clip, "left_arm", frames(0F, -7.5095F, -0.2178F, 0F, 4.166F, -12.5095F, -0.2178F, 0F, 7.5F, 1.1193F, -0.2178F, 0F, 11.666F, 4.7979F, -0.2178F, 0F, 15F, -7.5095F, -0.2178F, 0F));
        rotOffSmooth(clip, "right_leg", frames(0F, 2.5F, 0F, 0F, 2.5F, -2.5F, 0F, 0F, 4.166F, 0F, 0F, 0F, 7.5F, 2.5F, 0F, 0F, 10F, 5F, 0F, 0F, 11.666F, 10F, 0F, 0F, 15F, 2.5F, 0F, 0F),
                frames(0F, 0F, 1F, -2F, 2.5F, 0F, 1F, -3F, 4.166F, 0F, 0F, -3F, 7.5F, 0F, 0F, 1F, 10F, 0F, 0F, 2F, 11.666F, 0F, 1F, 2F, 15F, 0F, 1F, -2F));
        rotOffSmooth(clip, "left_leg", frames(0F, 0F, 0F, 0F, 2.5F, 5F, 0F, 0F, 4.166F, 10F, 0F, 0F, 7.5F, 7.5F, 0F, 0F, 10F, -2.5F, 0F, 0F, 11.666F, 0F, 0F, 0F, 15F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 1F, 2.5F, 0F, 0F, 2F, 4.166F, 0F, 1F, 2F, 7.5F, 0F, 1F, -2F, 10F, 0F, 1F, -3F, 11.666F, 0F, 0F, -3F, 15F, 0F, 0F, 1F));
        rotOffSmooth(clip, "upper_body", frames(0F, 7.5F, 0F, 0F, 4.166F, 10.75F, 0F, 0F, 7.5F, 7.5F, 0F, 0F, 11.666F, 10.75F, 0F, 0F, 15F, 7.5F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 4.166F, 0F, -1F, 0F, 7.5F, 0F, 0F, 0F, 11.666F, 0F, -1F, 0F, 15F, 0F, 0F, 0F));
        return clip;
    }

    public static GolemClip attack() {
        GolemClip clip = new GolemClip(38.334F);
        rotSmooth(clip, "head", frames(0F, 0F, 0F, 0F, 5F, 17.5F, 0F, 0F, 13.334F, -10F, 0F, 0F, 15F, 35F, 0F, 0F, 20F, 17.5F, 0F, 0F, 25.834F, -2.4372F, -4.768F, -1.507F, 31.666F, 9.5871F, 2.4866F, 12.0216F, 38.334F, 0F, 0F, 0F));
        rotOffSmooth(clip, "right_arm", frames(0F, 0F, 0F, 0F, 5F, -127.5F, 0F, 0F, 8.334F, -187.5F, 0F, 0F, 10.834F, -222.5F, 0F, 0F, 13.334F, -227.5F, 0F, 0F, 15F, -87.4571F, 7.4713F, 0.6574F, 20F, -97.2742F, 5.5523F, 2.2702F, 25.834F, -77.2742F, 5.5523F, 2.2702F, 31.666F, -34.7742F, 5.5523F, 2.2702F, 38.334F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 0F, 8.334F, 0F, 2.143F, 1.143F, 10.834F, 0F, 3F, 2F, 13.334F, 0F, 3F, -4F, 15F, 0F, -1F, -4F, 20F, 0F, -2F, -2F, 25.834F, 0F, -5F, -1F, 31.666F, 0F, -5F, -2F, 38.334F, 0F, 0F, 0F));
        rotOffSmooth(clip, "left_arm", frames(0F, 0F, 0F, 0F, 5F, -125F, 0F, 0F, 8.334F, -177.5F, 0F, 0F, 10.834F, -202.5F, 0F, 0F, 13.334F, -215F, 0F, 0F, 15F, -87.5F, -15F, 0F, 20F, -84.5375F, -9.3992F, -2.5635F, 25.834F, -57.0375F, -9.3992F, -2.5635F, 31.666F, -19.5375F, -9.3992F, -2.5635F, 38.334F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 0F, 8.334F, 0F, 1.5715F, 1.143F, 10.834F, 0F, 2F, 2F, 13.334F, 0F, 3F, -4F, 15F, 0F, -1F, -4F, 20F, 0F, -1F, -1F, 25.834F, 0F, -3F, -1F, 31.666F, 0F, -2F, 1F, 38.334F, 0F, 0F, 0F));
        rotOffSmooth(clip, "right_leg", frames(0F, 0F, 0F, 0F, 5F, 2.5F, 0F, 0F, 10.834F, 7.5F, 0F, 0F, 13.334F, 25F, 0F, 0F, 15F, 55F, 0F, 0F, 20F, 40F, 0F, 0F, 25.834F, 15F, 0F, 0F, 31.666F, -2.5F, 0F, 0F, 38.334F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 0F, 1F, 10.834F, 0F, 0F, 2F, 13.334F, 0F, 0F, 1F, 15F, 0F, -4F, -3F, 20F, 0F, -3F, 0F, 25.834F, 0F, 0F, 2F, 31.666F, 0F, 0.2F, 3.22F, 38.334F, 0F, 0F, 0F));
        rotOffSmooth(clip, "left_leg", frames(0F, 0F, 0F, 0F, 5F, -2.5F, 0F, 0F, 10.834F, -25F, 0F, 0F, 13.334F, -7.5F, 0F, 0F, 15F, 2.5F, 0F, 0F, 20F, -5F, 0F, 0F, 25.834F, -2.5F, 0F, 0F, 31.666F, -15F, 0F, 0F, 38.334F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 3F, -5F, 10.834F, 0F, 6F, -3F, 13.334F, 0F, 0F, -7F, 15F, 0F, -1F, -8F, 20F, 0F, -1F, -6F, 25.834F, 0F, 0F, -5F, 31.666F, 0F, 0F, -2F, 35F, 0F, 2F, -0.81F, 38.334F, 0F, 0F, 0F));
        rotOffSmooth(clip, "upper_body", frames(0F, 0F, 0F, 0F, 5F, -10.3937F, -6.941F, 3.7891F, 10.834F, -26.1873F, -7.0155F, 9.4191F, 13.334F, 14.8964F, 1.6216F, 0.3962F, 15F, 54.9697F, 9.6767F, 6.9125F, 20F, 50.1077F, 5.9105F, 5.2562F, 25.834F, 40.1077F, 5.9105F, 5.2562F, 31.666F, 10.2729F, -10.4674F, 5.0719F, 38.334F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 0F, 0F, 10.834F, 0F, 0F, 0F, 13.334F, 0F, -1F, -2F, 15F, 0F, -2F, -3F, 20F, 0F, -4F, 0F, 25.834F, 0F, 0F, 0F, 31.666F, 0F, 0F, 0F, 38.334F, 0F, 0F, 0F));
        return clip;
    }

    public static GolemClip throwSnowball() {
        GolemClip clip = new GolemClip(63);
        rot(clip, "upper_body", frames(0F, 0F, 0F, 0F, 3.3334F, -12.5F, 0F, 0F, 5.8334F, 0F, 0F, 0F, 19.1666F, 0F, 0F, 0F, 21.6666F, -7.5F, 0F, 0F, 25F, 0F, 0F, 0F, 50F, 0F, 3600F, 0F));
        rot(clip, "head", frames(0F, 0F, 0F, 0F, 53.3334F, 0F, 0F, 0F, 55F, 0F, 27.5F, 0F, 56.6666F, 0F, -25F, 0F, 58.3334F, 0F, 27.5F, 0F, 60F, 0F, -25F, 0F, 62.5F, 0F, 0F, 0F));
        rot(clip, "left_arm", frames(0F, 0F, 0F, 0F, 5F, -47.5F, 0F, 0F, 10F, -47.5F, 0F, 0F, 13.3334F, -46.1453F, 12.809F, 12.025F, 15F, -46.1453F, 12.809F, 12.025F, 16.6666F, -44.6849F, 18.1548F, 17.4861F, 18.3334F, -46.5093F, 11.0006F, 10.2608F, 20F, -44.6849F, 18.1548F, 17.4861F, 21.6666F, -46.5093F, 11.0006F, 10.2608F, 25F, 0F, -90F, -90F, 49.1666F, 0F, -90F, -90F, 51.6666F, 0F, 0F, 0F));
        rot(clip, "right_arm", frames(0F, 0F, 0F, 0F, 5F, -47.5F, 0F, 0F, 10F, -47.5F, 0F, 0F, 13.3334F, -45.7211F, -14.6055F, -13.8146F, 15F, -45.7211F, -14.6055F, -13.8146F, 16.6666F, -46.8147F, -9.1822F, -8.5182F, 18.3334F, -44.0685F, -19.9034F, -19.3762F, 20F, -46.8147F, -9.1822F, -8.5182F, 21.6666F, -44.0685F, -19.9034F, -19.3762F, 25F, 55.6944F, 85.7776F, 143.1523F, 49.1666F, 55.6944F, 85.7776F, 143.1523F, 51.6666F, 0F, 0F, 0F));
        return clip;
    }

    public static GolemClip spinLoop() {
        GolemClip clip = new GolemClip(25);
        rot(clip, "upper_body", frames(0F, 0F, 0F, 0F, 25F, 0F, 3600F, 0F));
        rot(clip, "left_arm", frames(0F, 0F, -90F, -90F, 25F, 0F, -90F, -90F));
        rot(clip, "right_arm", frames(0F, 55.6944F, 85.7776F, 143.1523F, 25F, 55.6944F, 85.7776F, 143.1523F));
        rot(clip, "head", frames(0F, 0F, 0F, 0F, 25F, 0F, 0F, 0F));
        return clip;
    }

    public static GolemClip snowballFinish() {
        GolemClip clip = new GolemClip(13);
        rot(clip, "upper_body", frames(0F, 0F, 0F, 0F, 13F, 0F, 0F, 0F));
        rot(clip, "head", frames(0F, 0F, 0F, 0F, 3.3334F, 0F, 27.5F, 0F,
                5F, 0F, -25F, 0F, 6.6666F, 0F, 27.5F, 0F,
                8.3334F, 0F, -25F, 0F, 10F, 0F, 0F, 0F, 13F, 0F, 0F, 0F));
        rot(clip, "left_arm", frames(0F, 0F, -90F, -90F, 13F, 0F, 0F, 0F));
        rot(clip, "right_arm", frames(0F, 55.6944F, 85.7776F, 143.1523F, 13F, 0F, 0F, 0F));
        return clip;
    }

    public static GolemClip throwBlock() {
        GolemClip clip = new GolemClip(50);
        rotSmooth(clip, "head", frames(0F, 0F, 0F, 0F, 5F, -15F, 0F, 0F, 9.166F, 5F, 0F, 0F, 15.834F, 22.5F, 0F, 0F, 20F, -17.5F, 0F, 0F, 22.5F, -37.5F, 0F, 0F, 30F, 7.5F, 0F, 0F, 32.5F, -7.5F, 0F, 0F, 34.166F, 25F, 0F, 0F, 38.334F, 30F, 0F, 0F, 45F, 5F, 0F, 0F, 50F, 0F, 0F, 0F));
        rotOffSmooth(clip, "right_arm", frames(0F, 0F, 0F, 0F, 5F, -135.6871F, -8.8035F, 8.9092F, 9.166F, -45F, 0F, 0F, 15.834F, -44.7539F, 5.2957F, 5.3184F, 20F, -17.2501F, 2.9931F, 9.5458F, 22.5F, -219.5687F, -6.4086F, -7.6926F, 30F, -232.0755F, -7.9185F, -6.1268F, 32.5F, -237.1013F, -8.4215F, -5.4121F, 34.166F, -90F, 0F, 0F, 38.334F, -65F, 0F, 0F, 45F, -17.5F, 0F, 0F, 50F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 0F, 9.166F, 0F, -2F, -2F, 15.834F, 0F, -1F, -1F, 20F, 0F, -1F, -3F, 22.5F, 0F, 3F, 0F, 30F, 0F, 1F, 1F, 32.5F, 0F, 0F, -1F, 34.166F, 0F, -2F, -4F, 38.334F, 0F, -3F, -5F, 45F, 0F, -1F, -3F, 50F, 0F, 0F, 0F));
        rotOffSmooth(clip, "left_arm", frames(0F, 0F, 0F, 0F, 5F, -133.1853F, 9.1822F, -8.5181F, 9.166F, -50F, 0F, 0F, 15.834F, -44.7539F, -5.2957F, -5.3184F, 20F, -17.3594F, -2.2494F, -7.1565F, 22.5F, -222.3912F, 3.3756F, 3.6906F, 30F, -231.8341F, 9.8874F, 7.6862F, 32.5F, -231.5365F, 11.8491F, 9.2644F, 34.166F, -77.5F, 0F, 0F, 38.334F, -65F, 0F, 0F, 45F, -20F, 0F, 0F, 50F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 0F, 9.166F, 0F, -2F, -2F, 15.834F, 0F, -1F, -1F, 20F, 0F, -1F, -3F, 22.5F, 0F, 2F, 0F, 30F, 0F, 0F, 1F, 32.5F, 0F, 0F, 0F, 34.166F, 0F, -2F, -4F, 38.334F, 0F, -3.79F, -4.93F, 45F, 0F, -1F, -3F, 50F, 0F, 0F, 0F));
        rotOffSmooth(clip, "right_leg", frames(0F, 0F, 0F, 0F, 5F, -7.5F, 0F, 0F, 9.166F, 0F, 0F, 0F, 15.834F, 2.5F, 0F, 0F, 20F, 5F, 0F, 0F, 22.5F, -45F, 0F, 0F, 30F, -32.5F, 0F, 0F, 32.5F, -17.5F, 0F, 0F, 34.166F, 9.8968F, 1.4248F, -0.0844F, 38.334F, -5.1032F, 1.4248F, -0.0844F, 50F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 2F, -2F, 9.166F, 0F, 0F, -3F, 15.834F, 0F, 0F, -4F, 20F, 0F, 0F, -4F, 22.5F, 0F, 3F, -1F, 30F, 0F, 3F, 1F, 32.5F, 0F, 2F, -5F, 34.166F, 0F, -1F, -8F, 38.334F, 0F, -1F, -5F, 45F, 0F, 0F, -3F, 50F, 0F, 0F, 0F));
        rotOffSmooth(clip, "left_leg", frames(0F, 0F, 0F, 0F, 5F, 5F, 0F, 0F, 9.166F, 12.5F, 0F, 0F, 15.834F, 10F, 0F, 0F, 20F, 15F, 0F, 0F, 22.5F, 0F, 0F, 0F, 32.5F, 20F, 0F, 0F, 34.166F, 62.5F, 0F, 0F, 38.334F, 34.9415F, 1.3359F, 0.0965F, 45F, 9.9415F, 1.3359F, 0.0965F, 50F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 0F, 1F, 9.166F, 0F, -1F, 2F, 15.834F, 0F, 0F, 2F, 20F, 0F, 0F, 1F, 22.5F, 0F, 0F, 3F, 32.5F, 0F, 0F, 2F, 34.166F, 0F, 0F, 0F, 38.334F, 0F, 0F, -1F, 45F, 0F, 0F, 0F, 50F, 0F, 0F, 0F));
        rotOffSmooth(clip, "upper_body", frames(0F, 0F, 0F, 0F, 5F, -2.5F, 0F, 0F, 9.166F, 40F, 0F, 0F, 15.834F, 47.5F, 0F, 0F, 20F, 25F, 0F, 0F, 22.5F, -12.5F, 0F, 0F, 30F, -25F, 0F, 0F, 34.166F, 45F, 0F, 0F, 38.334F, 37.5F, 0F, 0F, 45F, 17.5F, 0F, 0F, 50F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 0F, 0F, 9.166F, 0F, -1F, -1F, 15.834F, 0F, 0F, 0F, 20F, 0F, -1F, -1F, 22.5F, 0F, 1F, 1F, 30F, 0F, 0F, 2F, 32.5F, 0F, -1F, -1F, 34.166F, 0F, -2F, -3F, 38.334F, 0F, -3F, -1F, 45F, 0F, -1F, 0F, 50F, 0F, 0F, 0F));
        return clip;
    }

    public static GolemClip frostBreath() {
        GolemClip clip = new GolemClip(95);
        rotOff(clip, "upper_body", frames(0F, 0F, 0F, 0F, 10F, -40F, 0F, 0F, 15F, -40F, 0F, 0F, 20F, 40F, 0F, 0F, 20.8334F, 40.2244F, 0F, 0F, 21.6666F, 40.4487F, 0F, 0F, 22.5F, 40.6731F, 0F, 0F, 23.3334F, 40.8975F, 0F, 0F, 24.1666F, 41.1218F, 0F, 0F, 25F, 41.3462F, 0F, 0F, 25.8334F, 41.5705F, 0F, 0F, 26.6666F, 41.7949F, 0F, 0F, 27.5F, 42.0192F, 0F, 0F, 28.3334F, 42.2436F, 0F, 0F, 29.1666F, 42.4679F, 0F, 0F, 30F, 42.6923F, 0F, 0F, 30.8334F, 42.9167F, 0F, 0F, 31.6666F, 43.141F, 0F, 0F, 32.5F, 43.3654F, 0F, 0F, 33.3334F, 43.5898F, 0F, 0F, 34.1666F, 43.8141F, 0F, 0F, 35F, 44.0385F, 0F, 0F, 35.8334F, 44.2628F, 0F, 0F, 36.6666F, 44.4872F, 0F, 0F, 37.5F, 44.7115F, 0F, 0F, 38.3334F, 44.9359F, 0F, 0F, 39.1666F, 45.1602F, 0F, 0F, 40F, 45.3846F, 0F, 0F, 40.8334F, 45.609F, 0F, 0F, 41.6666F, 45.8333F, 0F, 0F, 42.5F, 46.0577F, 0F, 0F, 43.3334F, 46.2821F, 0F, 0F, 44.1666F, 46.5064F, 0F, 0F, 45F, 46.7308F, 0F, 0F, 45.8334F, 46.9551F, 0F, 0F, 46.6666F, 47.1795F, 0F, 0F, 47.5F, 47.4038F, 0F, 0F, 48.3334F, 47.6282F, 0F, 0F, 49.1666F, 47.8525F, 0F, 0F, 50F, 48.0769F, 0F, 0F, 50.8334F, 48.3013F, 0F, 0F, 51.6666F, 48.5256F, 0F, 0F, 52.5F, 48.75F, 0F, 0F, 53.3334F, 48.9744F, 0F, 0F, 54.1666F, 49.1987F, 0F, 0F, 55F, 49.4231F, 0F, 0F, 55.8334F, 49.6475F, 0F, 0F, 56.6666F, 49.8718F, 0F, 0F, 57.5F, 50.0962F, 0F, 0F, 58.3334F, 50.3205F, 0F, 0F, 59.1666F, 50.5449F, 0F, 0F, 60F, 50.7692F, 0F, 0F, 60.8334F, 50.9936F, 0F, 0F, 61.6666F, 51.2179F, 0F, 0F, 62.5F, 51.4423F, 0F, 0F, 63.3334F, 51.6667F, 0F, 0F, 64.1666F, 51.891F, 0F, 0F, 65F, 52.1154F, 0F, 0F, 65.8334F, 52.3398F, 0F, 0F, 66.6666F, 52.5641F, 0F, 0F, 67.5F, 52.7885F, 0F, 0F, 68.3334F, 53.0128F, 0F, 0F, 69.1666F, 53.2372F, 0F, 0F, 70F, 53.4615F, 0F, 0F, 70.8334F, 53.6859F, 0F, 0F, 71.6666F, 53.9102F, 0F, 0F, 72.5F, 54.1346F, 0F, 0F, 73.3334F, 54.359F, 0F, 0F, 74.1666F, 54.5833F, 0F, 0F, 75F, 54.8077F, 0F, 0F, 75.8334F, 55.0321F, 0F, 0F, 76.6666F, 55.2564F, 0F, 0F, 77.5F, 55.4808F, 0F, 0F, 78.3334F, 55.7051F, 0F, 0F, 79.1666F, 55.9295F, 0F, 0F, 80F, 56.1538F, 0F, 0F, 85F, 57.5F, 0F, 0F, 95F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 10F, 0F, 0F, 0F, 15F, 0F, 0F, 0F, 20F, 0F, 0F, 0F, 20.8334F, 0.5F, 0F, 0F, 21.6666F, -0.5F, 0F, 0F, 22.5F, 0.5F, 0F, 0F, 23.3334F, -0.5F, 0F, 0F, 24.1666F, 0.5F, 0F, 0F, 25F, -0.5F, 0F, 0F, 25.8334F, 0.5F, 0F, 0F, 26.6666F, -0.5F, 0F, 0F, 27.5F, 0.5F, 0F, 0F, 28.3334F, -0.5F, 0F, 0F, 29.1666F, 0.5F, 0F, 0F, 30F, -0.5F, 0F, 0F, 30.8334F, 0.5F, 0F, 0F, 31.6666F, -0.5F, 0F, 0F, 32.5F, 0.5F, 0F, 0F, 33.3334F, -0.5F, 0F, 0F, 34.1666F, 0F, 0F, 0F, 35F, 0.5F, 0F, 0F, 35.8334F, -0.5F, 0F, 0F, 36.6666F, 0.5F, 0F, 0F, 37.5F, -0.5F, 0F, 0F, 38.3334F, 0.5F, 0F, 0F, 39.1666F, -0.5F, 0F, 0F, 40F, 0.5F, 0F, 0F, 40.8334F, -0.5F, 0F, 0F, 41.6666F, 0.5F, 0F, 0F, 42.5F, -0.5F, 0F, 0F, 43.3334F, 0.5F, 0F, 0F, 44.1666F, -0.5F, 0F, 0F, 45F, 0.5F, 0F, 0F, 45.8334F, -0.5F, 0F, 0F, 46.6666F, 0.5F, 0F, 0F, 47.5F, -0.5F, 0F, 0F, 48.3334F, 0F, 0F, 0F, 49.1666F, 0.5F, 0F, 0F, 50F, -0.5F, 0F, 0F, 50.8334F, 0.5F, 0F, 0F, 51.6666F, -0.5F, 0F, 0F, 52.5F, 0F, 0F, 0F, 53.3334F, 0.5F, 0F, 0F, 54.1666F, -0.5F, 0F, 0F, 55F, 0.5F, 0F, 0F, 55.8334F, -0.5F, 0F, 0F, 56.6666F, 0.5F, 0F, 0F, 57.5F, -0.5F, 0F, 0F, 58.3334F, 0.5F, 0F, 0F, 59.1666F, -0.5F, 0F, 0F, 60F, 0.5F, 0F, 0F, 60.8334F, -0.5F, 0F, 0F, 61.6666F, 0.5F, 0F, 0F, 62.5F, -0.5F, 0F, 0F, 63.3334F, 0.5F, 0F, 0F, 64.1666F, -0.5F, 0F, 0F, 65F, 0.5F, 0F, 0F, 65.8334F, -0.5F, 0F, 0F, 66.6666F, 0F, 0F, 0F, 67.5F, 0.5F, 0F, 0F, 68.3334F, -0.5F, 0F, 0F, 69.1666F, 0.5F, 0F, 0F, 70F, -0.5F, 0F, 0F, 70.8334F, 0.5F, 0F, 0F, 71.6666F, -0.5F, 0F, 0F, 72.5F, 0.5F, 0F, 0F, 73.3334F, -0.5F, 0F, 0F, 74.1666F, 0.5F, 0F, 0F, 75F, -0.5F, 0F, 0F, 75.8334F, 0.5F, 0F, 0F, 76.6666F, -0.5F, 0F, 0F, 77.5F, 0.5F, 0F, 0F, 78.3334F, -0.5F, 0F, 0F, 79.1666F, 0.5F, 0F, 0F, 80F, -0.5F, 0F, 0F, 85F, -0.3333F, 0F, 0F, 95F, 0F, 0F, 0F));
        rot(clip, "head", frames(0F, 0F, 0F, 0F, 10F, -17.5F, 0F, 0F, 15F, -17.5F, 0F, 0F, 20F, -40F, 0F, 0F, 82.5F, -40F, 0F, 0F, 85F, 57.5F, 0F, 0F, 95F, 0F, 0F, 0F));
        rot(clip, "left_arm", frames(0F, 0F, 0F, 0F, 10F, -120F, 17.5F, 0F, 15F, -120F, 17.5F, 0F, 20F, 90F, -37.5F, -180F, 22.5F, 90F, -32.5F, -180F, 25F, 90F, -37.5F, -180F, 27.5F, 90F, -32.5F, -180F, 30F, 90F, -37.5F, -180F, 32.5F, 90F, -32.5F, -180F, 35F, 90F, -37.5F, -180F, 37.5F, 90F, -32.5F, -180F, 40F, 90F, -37.5F, -180F, 42.5F, 90F, -32.5F, -180F, 45F, 90F, -37.5F, -180F, 47.5F, 90F, -32.5F, -180F, 50F, 90F, -37.5F, -180F, 52.5F, 90F, -32.5F, -180F, 55F, 90F, -37.5F, -180F, 57.5F, 90F, -32.5F, -180F, 60F, 90F, -37.5F, -180F, 62.5F, 90F, -32.5F, -180F, 65F, 90F, -37.5F, -180F, 67.5F, 90F, -32.5F, -180F, 70F, 90F, -37.5F, -180F, 72.5F, 90F, -32.5F, -180F, 75F, 90F, -37.5F, -180F, 77.5F, 90F, -32.5F, -180F, 80F, 90F, -37.5F, -180F, 95F, 0F, 0F, 0F));
        rot(clip, "right_arm", frames(0F, 0F, 0F, 0F, 10F, -120F, -17.5F, 0F, 15F, -120F, -17.5F, 0F, 20F, 90F, 32.5F, 180F, 22.5F, 90F, 27.5F, 180F, 25F, 90F, 32.5F, 180F, 27.5F, 90F, 27.5F, 180F, 30F, 90F, 32.5F, 180F, 32.5F, 90F, 27.5F, 180F, 35F, 90F, 32.5F, 180F, 37.5F, 90F, 27.5F, 180F, 40F, 90F, 32.5F, 180F, 42.5F, 90F, 27.5F, 180F, 45F, 90F, 32.5F, 180F, 47.5F, 90F, 27.5F, 180F, 50F, 90F, 32.5F, 180F, 52.5F, 90F, 27.5F, 180F, 55F, 90F, 32.5F, 180F, 57.5F, 90F, 27.5F, 180F, 60F, 90F, 32.5F, 180F, 62.5F, 90F, 27.5F, 180F, 65F, 90F, 32.5F, 180F, 67.5F, 90F, 27.5F, 180F, 70F, 90F, 32.5F, 180F, 72.5F, 90F, 27.5F, 180F, 75F, 90F, 32.5F, 180F, 77.5F, 90F, 27.5F, 180F, 80F, 90F, 32.5F, 180F, 95F, 0F, 0F, 0F));
        rotOff(clip, "right_leg", frames(0F, 0F, 0F, 0F, 15F, 0F, 0F, 0F, 19.1666F, 0F, 0F, 0F, 79.1666F, 0F, 0F, 0F, 85F, 0F, 0F, 0F, 95F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 15F, 0F, 3F, -3F, 19.1666F, 0F, 0F, -6F, 79.1666F, 0F, 0F, -6F, 85F, 0F, 3F, -3.42F, 95F, 0F, 0F, 0F));
        return clip;
    }
}
