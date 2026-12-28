package cn.blockforge.generated.goetysupreme.entity;
import java.util.ArrayDeque;
/** 两秒实际扣血窗口，不将格挡或完全吸收计作损血。 */
final class PlayerMobRisk {
    record Hit(int time,float loss) {}
    private final ArrayDeque<Hit> window=new ArrayDeque<>();
    void add(int now,float loss){if(loss>0)window.addLast(new Hit(now,loss));}
    void clear(){window.clear();}
    int level(int now,float max,float effective){
        while(!window.isEmpty() && now-window.peekFirst().time>=40)window.removeFirst();
        if(window.isEmpty())return 0;
        float sum=0;
        for(Hit hit:window)sum+=hit.loss;
        if(sum>=max*.25F || window.peekLast().loss>=effective)return 3;
        if(sum>=max*.20F && window.size()>=2)return 2;
        return sum>=max*.10F?1:0;
    }
    boolean lethalRepeat(int now,float hp){
        for(Hit h:window)if(now-h.time<40 && h.loss>=hp)return true;
        return false;
    }
    static boolean recovering(boolean was,float hp,float max){return was?hp<max*.8F:hp<=max*.5F;}
}
