package cn.blockforge.generated.goetysupreme.ai;

/** 近战目标共用同一次挥击时间，不在切换目标、换装或起跳时清零。 */
public final class MeleeTiming {
    public static final double JUMP=0.42D;
    private long last=Long.MIN_VALUE;
    private boolean landedStrike;
    private boolean waitForDescent;
    public void takeOff(){waitForDescent=true;}
    public void landed(){waitForDescent=false;}
    public boolean waiting(){return waitForDescent;}
    public static int interval(double speed){
        return speed>0 && Double.isFinite(speed)?Math.max(1,(int)Math.ceil((float)(20D/speed))):Integer.MAX_VALUE;
    }
    public void swing(long now,boolean jump){last=now;landedStrike=jump;waitForDescent=false;}
    public int remaining(long now,int interval){
        if(interval==Integer.MAX_VALUE)return interval;
        return last==Long.MIN_VALUE?0:(int)Math.max(0L,interval-Math.max(0L,now-last));
    }
    public static int protection(int hurtTicks){return Math.max(0,hurtTicks-10);}
    // 先按当前速度移动，再扣重力并乘原版空气阻尼；第一次负位移后才可能暴击。
    public static int fallingAfter(double gravity,int limit){
        if(!(gravity>0))return -1;
        double dy=JUMP;
        for(int tick=1;tick<=limit;tick++){
            if(dy<0)return tick;
            dy=(dy-gravity)*0.98F;
        }
        return -1;
    }
    public boolean launch(int wait,int lead){
        if(waitForDescent)return false;
        // 慢武器可以连续跳劈。上次跳劈落地后若已错过起跳点，这一轮先平打。
        return lead>0 && wait<=lead && (wait==lead || !landedStrike);
    }
}
