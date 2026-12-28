package cn.blockforge.generated.goetysupreme.renderer;

/** 时间单位为客户端游戏刻；攻击实体不读取这个包络。 */
final class LaserEnvelope {
    static final int IN=5, OUT=10;
    private LaserEnvelope() {}
    static float smooth(double fraction){
        float x=(float)Math.max(0,Math.min(1,fraction));
        return x*x*(3-2*x);
    }
    static float opening(double age){return smooth(age/IN);}
    static float closing(double elapsed){return 1-smooth(elapsed/OUT);}
    static float outer(float intensity){return intensity*intensity;}
    static float core(float intensity){return (float)Math.sqrt(intensity);}
}
