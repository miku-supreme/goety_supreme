package cn.blockforge.generated.goetysupreme.renderer;

import cn.blockforge.generated.goetysupreme.renderer.GolemClip;
import cn.blockforge.generated.goetysupreme.renderer.GolemClips;

/** 监狱傀儡翻新后的动画（由 prison.java 的 AnimationDefinition 转成 GolemClip 帧表）。 */
public final class PrisonGolemClips {

    private PrisonGolemClips() {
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
        int n = Math.min(rot.length, off.length);
        for (int i = 0; i < n; i++) {
            b.frame(rot[i].tick, rot[i].x, rot[i].y, rot[i].z,
                    off[i].x, off[i].y, off[i].z, true);
        }
    }

    /** 原动画「走路」，1.0 秒 = 20 tick，loop=True。 */
    public static GolemClip walk() {
        GolemClip clip = new GolemClip(20);
        rotOff(clip, "Head",
                frames(0F, 0F, 5F, 0F, 10F, 0F, -7.5F, 0F, 20F, 0F, 5F, 0F),
                frames(0F, 0F, 0F, 0F));
        rotOff(clip, "arm0",
                frames(0F, -15F, 0F, 0F, 10F, 15F, 0F, 0F, 20F, -15F, 0F, 0F),
                frames(0F, 0F, 0F, -1F, 10F, 0F, 0F, 1F, 20F, 0F, 0F, -1F));
        rotOff(clip, "arm1",
                frames(0F, 15F, 0F, 0F, 10F, -15F, 0F, 0F, 20F, 15F, 0F, 0F),
                frames(0F, 0F, 0F, 1F, 10F, 0F, 0F, -1F, 20F, 0F, 0F, 1F));
        rotOff(clip, "leg0",
                frames(0F, 5F, 0F, 0F, 5F, 7.5F, 0F, 0F, 10F, -5F, 0F, 0F, 20F, 5F, 0F, 0F),
                frames(0F, 0F, 0F, 3F, 5F, 0F, 3F, 0F, 10F, 0F, 0F, -3F, 20F, 0F, 0F, 3F));
        rotOff(clip, "leg1",
                frames(0F, -5F, 0F, 0F, 10F, 5F, 0F, 0F, 15F, 7.5F, 0F, 0F, 20F, -5F, 0F, 0F),
                frames(0F, 0F, 0F, -3F, 10F, 0F, 0F, 3F, 15F, 0F, 3F, 0F, 20F, 0F, 0F, -3F));
        rotOff(clip, "上半身",
                frames(0F, 0F, -7.5F, 0F, 10F, 0F, 7.5F, 0F, 20F, 0F, -7.5F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 0F, 8.334F, 0F, -1F, 0F, 10F, 0F, 0F, 0F, 15F, 0F, 1F, 0F, 18.334F, 0F, -1F, 0F, 20F, 0F, 0F, 0F));
        return clip;
    }

    /** 原动画「冲锋」，0.75 秒 = 15 tick，loop=True。 */
    public static GolemClip charge() {
        GolemClip clip = new GolemClip(15);
        rotOff(clip, "Head",
                frames(0F, -5F, 0F, 0F, 4.166F, -11.3701F, 4.912F, -0.9349F, 7.5F, -5F, 0F, 0F, 11.666F, -11.3701F, -4.912F, 0.9349F, 15F, -5F, 0F, 0F),
                frames(0F, 0F, -1F, -1F, 15F, 0F, -1F, -1F));
        rotOff(clip, "arm0",
                frames(0F, -7.5095F, -0.2178F, 4.9952F, 4.166F, -12.5095F, -0.2178F, 4.9952F, 7.5F, 1.1193F, -0.2178F, 4.9952F, 11.666F, 4.7979F, -0.2178F, 4.9952F, 15F, -7.5095F, -0.2178F, 4.9952F),
                frames(0F, 0F, 0F, 0F, 4.166F, 0F, 0F, -1F, 7.5F, 0F, 0F, 0F, 11.666F, 0F, 0.12F, 1.12F, 15F, 0F, 0F, 0F));
        rotOff(clip, "arm1",
                frames(0F, 2.4905F, 0.2178F, -4.9952F, 4.166F, 6.9097F, 0.167F, -3.8303F, 7.5F, 1.9097F, 0.167F, -3.8303F, 11.666F, -13.316F, -0.0444F, -4.7908F, 15F, 2.4905F, 0.2178F, -4.9952F),
                frames(0F, 0F, 0F, 0F, 4.166F, 0F, 0F, 1F, 7.5F, 0F, 0F, 0F, 11.666F, 0F, 0.12F, -1.12F, 15F, 0F, 0F, 0F));
        rotOff(clip, "leg0",
                frames(0F, 0F, 0F, 0F, 2.5F, 10F, 0F, 0F, 4.166F, 20F, 0F, 0F, 7.5F, 12.5F, 0F, 0F, 10F, -2.5F, 0F, 0F, 11.666F, 0F, 0F, 0F, 15F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 1F, 2.5F, 0F, 0F, 2F, 4.166F, 0F, 1F, 2F, 7.5F, 0F, 1F, -2F, 10F, 0F, 1F, -3F, 11.666F, 0F, 0F, -3F, 15F, 0F, 0F, 1F));
        rotOff(clip, "leg1",
                frames(0F, 7.5F, 0F, 0F, 2.5F, -2.5F, 0F, 0F, 4.166F, 0F, 0F, 0F, 7.5F, 2.5F, 0F, 0F, 10F, 7.5F, 0F, 0F, 11.666F, 12.5F, 0F, 0F, 15F, 12.5F, 0F, 0F),
                frames(0F, 0F, 1F, -2F, 2.5F, 0F, 1F, -3F, 4.166F, 0F, 0F, -3F, 7.5F, 0F, 0F, 1F, 10F, 0F, 0F, 2F, 11.666F, 0F, 1F, 2F, 15F, 0F, 1F, -2F));
        rotOff(clip, "上半身",
                frames(0F, 7.5F, 0F, 0F, 4.166F, 10.75F, -5F, 0F, 7.5F, 7.5F, 0F, 0F, 11.666F, 10.75F, 5F, 0F, 15F, 7.5F, 0F, 0F),
                frames(0F, 0F, 1F, 0F, 4.166F, 0F, -1F, 0F, 7.5F, 0F, 1F, 0F, 11.666F, 0F, -1F, 0F, 15F, 0F, 1F, 0F));
        return clip;
    }

    /** 原动画「横扫攻击」，1.25 秒 = 25 tick，loop=False。 */
    public static GolemClip sweep() {
        GolemClip clip = new GolemClip(25);
        rotOff(clip, "Head",
                frames(0F, 0F, 0F, 0F, 6.666F, 24.2296F, -5.9045F, 4.231F, 10F, 20.2486F, -16.1712F, 2.9161F, 12.5F, -5.4437F, -6.7654F, 6.3858F, 19.166F, 3.9458F, -26.4317F, 2.8828F, 25F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 25F, 0F, 0F, 0F));
        rotOff(clip, "arm0",
                frames(0F, 0F, 0F, 0F, 6.666F, -55.2187F, -46.0733F, 5.2105F, 10F, -115.3187F, -50.2469F, 51.7951F, 12.5F, -93.3146F, -15.1757F, 67.0165F, 14.166F, 8.8627F, -0.3592F, 69.3845F, 20F, 16.9392F, 29.0475F, 33.7098F, 25F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 6.666F, 0F, -2F, -3F, 10F, 0F, -1F, -5F, 12.5F, -1F, -1F, -3F, 14.166F, -1F, -1F, 2F, 20F, 0F, -3F, 3F, 25F, 0F, 0F, 0F));
        rotOff(clip, "arm1",
                frames(0F, 0F, 0F, 0F, 6.666F, 5.1149F, -16.1303F, -21.7252F, 10F, -8.165F, -9.5042F, -27.9847F, 12.5F, 8.1681F, -8.3619F, -20.4809F, 14.166F, -21.6248F, 3.2563F, -25.1052F, 20F, -7.9848F, 12.4116F, -15.7178F, 25F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 6.666F, 0F, 0F, 1F, 10F, 0F, -1F, 2F, 14.166F, 0F, 0F, -1F, 20F, 0F, 0F, -2F, 25F, 0F, 0F, 0F));
        rotOff(clip, "leg0",
                frames(0F, 0F, 0F, 0F, 6.666F, 5F, 0F, 0F, 10F, -2.5F, 0F, 0F, 12.5F, -10F, 0F, 0F, 14.166F, -2.5F, 0F, 0F, 19.166F, 9.1192F, -0.2488F, 0.0207F, 25F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 6.666F, 0F, 0F, -4F, 10F, 0F, -1F, -4F, 12.5F, 0F, -1F, -2F, 14.166F, 0F, 0F, 4F, 19.166F, 0F, 0.07F, 3.59F, 21.666F, 0F, 1.05F, 2.09F, 25F, 0F, 0F, 0F));
        rotOff(clip, "leg1",
                frames(0F, 0F, 0F, 0F, 6.666F, 5F, -7.5F, 0F, 10F, 7.8189F, -7.1667F, -2.4981F, 12.5F, 5.3189F, -7.1667F, -2.4981F, 14.166F, 7.8189F, -7.1667F, -2.4981F, 19.166F, -3.0478F, -3.9275F, -1.369F, 23.334F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 6.666F, 0F, 0F, 1F, 10F, 0F, 0F, 3F, 12.5F, 0F, 0F, 2F, 14.166F, 0F, 0F, -2F, 19.166F, 0F, 0F, -2.36F, 23.334F, 0F, 0F, 0F));
        rotOff(clip, "上半身",
                frames(0F, 0F, 0F, 0F, 6.666F, 12.5F, -20F, 7.5F, 10F, 16.1381F, -39.7122F, 8.478F, 12.5F, 24.0621F, -8.8825F, 4.4172F, 14.166F, 4.9575F, 27.6444F, -7.1001F, 20F, -5.4617F, 35.1131F, -7.9036F, 25F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 6.666F, 0F, -1F, -1F, 10F, 0F, 0F, 0F, 12.5F, 0F, -2F, -1F, 14.166F, 0F, -1F, 0F, 20F, 0F, 0F, 1F, 25F, 0F, 0F, 0F));
        return clip;
    }

    /** 原动画「下砸攻击」，1.8333 秒 = 37 tick，loop=False。 */
    public static GolemClip smash() {
        GolemClip clip = new GolemClip(37);
        rotOff(clip, "Head",
                frames(0F, 0F, 0F, 0F, 5F, -2.5F, 0F, 0F, 15F, -12.5F, 0F, 0F, 18.334F, -25F, 0F, 0F, 20F, -30F, 0F, 0F, 21.666F, 32.5F, 0F, 0F, 25F, 20F, 0F, 0F, 30F, -2.5F, 0F, 0F, 36.666F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 36.666F, 0F, 0F, 0F));
        rotOff(clip, "arm0",
                frames(0F, 0F, 0F, 0F, 5F, -152.5F, 0F, 0F, 12.5F, -197.8521F, 1.3193F, -2.3601F, 15F, -203.6623F, 8.3108F, 18.256F, 18.334F, -205.8069F, 9.3072F, 20.5763F, 20F, -185.8265F, -3.1873F, 20.2093F, 21.666F, -80.0484F, -22.9152F, 16.8155F, 25F, -79.3527F, -22.8198F, 14.6991F, 30F, -57.3236F, -15.4429F, 16.1327F, 36.666F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 0F, 15F, 0F, 1F, 2F, 18.334F, 0F, 2F, 3F, 20F, 0F, 2F, 0F, 21.666F, 0F, -3F, -5F, 25F, 0F, -3F, -3F, 30F, 0F, -4F, -4F, 36.666F, 0F, 0F, 0F));
        rotOff(clip, "arm1",
                frames(0F, 0F, 0F, 0F, 5F, -152.5F, 0F, 0F, 12.5F, -197.7815F, -2.0842F, -0.021F, 15F, -203.6624F, -8.3108F, -18.256F, 18.334F, -205.807F, -9.3072F, -20.5763F, 20F, -185.8266F, 3.1873F, -20.2093F, 21.666F, -80.0485F, 22.9152F, -16.8155F, 25F, -79.3528F, 22.8198F, -14.6991F, 30F, -57.3237F, 15.4429F, -16.1327F, 36.666F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 0F, 15F, 0F, 1F, 2F, 18.334F, 0F, 2F, 3F, 20F, 0F, 2F, 0F, 21.666F, 0F, -3F, -5F, 25F, 0F, -2F, -3F, 30F, 0F, -3F, -4F, 36.666F, 0F, 0F, 0F));
        rotOff(clip, "leg0",
                frames(0F, 0F, 0F, 0F, 5F, 5F, 0F, 0F, 15F, -22.5F, 0F, 0F, 18.334F, -30F, 0F, 0F, 20F, -12.5F, 0F, 0F, 21.666F, 2.5F, 0F, 0F, 25F, -5F, 0F, 0F, 36.666F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 2F, -2F, 15F, 0F, 5F, -4F, 18.334F, 0F, 6F, -5F, 20F, 0F, 1F, -6F, 21.666F, 0F, -1F, -8F, 25F, 0F, -1F, -7F, 30F, 0F, 0F, -4F, 36.666F, 0F, 0F, 0F));
        rotOff(clip, "leg1",
                frames(0F, 0F, 0F, 0F, 5F, 0F, 0F, 0F, 15F, 5F, 0F, 0F, 18.334F, 7.5F, 0F, 0F, 20F, 22.5F, 0F, 0F, 21.666F, 52.5F, 0F, 0F, 25F, 65F, 0F, 0F, 30F, 32.5F, 0F, 0F, 35.834F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 0F, 1F, 15F, 0F, 0F, 2F, 18.334F, 0F, 0F, 2F, 20F, 0F, -1F, 3F, 21.666F, 0F, -4F, 1F, 25F, 0F, -6F, -2F, 30F, 0F, -1F, 0F, 33.334F, 0F, 1.74F, 0.14F, 35.834F, 0F, 0F, 0F));
        rotOff(clip, "上半身",
                frames(0F, 0F, 0F, 0F, 5F, -10F, 0F, 0F, 15F, -20F, 0F, 0F, 18.334F, -22.5F, 0F, 0F, 20F, 7.5F, 0F, 0F, 21.666F, 45F, 0F, 0F, 25F, 42.5F, 0F, 0F, 30F, 27.5F, 0F, 0F, 36.666F, 0F, 0F, 0F),
                frames(0F, 0F, 0F, 0F, 5F, 0F, 1F, 1F, 15F, 0F, 1F, 1F, 18.334F, 0F, 1F, 1F, 20F, 0F, -1F, 0F, 21.666F, 0F, -6F, -2F, 25F, 0F, -5F, -3F, 30F, 0F, -2F, -1F, 36.666F, 0F, 0F, 0F));
        return clip;
    }

}
