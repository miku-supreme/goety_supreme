package cn.blockforge.generated.goetysupreme.model;

import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** 保存本实体最后画出的姿势。只在交接时选一次角度分支，动画内部的整圈旋转不取模。 */
final class AnimationHandoff {
    private final WeakHashMap<Object,History> histories=new WeakHashMap<>();
    private List<ModelPart> parts;
    private static final class History {
        float[] last, source, turns, raw;
        float start, seen;
        int key, duration;
        History(int n) {
            last=new float[n*9]; source=new float[n*9]; turns=new float[n*3]; raw=new float[n*3];
            seen=Float.NaN;
        }
    }
    static float branch(float from,float to) {
        return Mth.wrapDegrees((to-from)*Mth.RAD_TO_DEG)*Mth.DEG_TO_RAD-(to-from);
    }
    void finish(Object entity, ModelPart root, int key, float age, int ticks) {
        if(parts==null)parts=root.getAllParts().toList();
        History h=histories.computeIfAbsent(entity,k->new History(parts.size()));
        boolean fresh=Float.isNaN(h.seen)||age<h.seen||age-h.seen>ticks;
        boolean change=!fresh && key!=h.key;
        if(change) {
            float[] reuse=h.source;h.source=h.last;h.last=reuse;
            h.start=age;h.duration=ticks;
        } else if(fresh) h.duration=0;
        h.key=key;h.seen=age;
        float t=h.duration==0?1:Mth.clamp((age-h.start)/h.duration,0,1);
        float w=t*t*(3-2*t);
        for(int i=0;i<parts.size();i++) {
            ModelPart p=parts.get(i);int j=i*9;
            float[] v=h.last;
            v[j]=p.x;v[j+1]=p.y;v[j+2]=p.z;
            v[j+3]=p.xRot;v[j+4]=p.yRot;v[j+5]=p.zRot;
            v[j+6]=p.xScale;v[j+7]=p.yScale;v[j+8]=p.zScale;
            if(t<1) {
                for(int a=0;a<3;a++) {
                    int k=i*3+a,r=j+3+a;
                    if(change)h.turns[k]=branch(h.source[r],v[r]);
                    else h.turns[k]+=branch(h.raw[k],v[r]);
                    h.raw[k]=v[r];v[r]+=h.turns[k];
                }
                for(int a=j;a<j+9;a++)v[a]=Mth.lerp(w,h.source[a],v[a]);
                p.x=v[j];p.y=v[j+1];p.z=v[j+2];p.xRot=v[j+3];p.yRot=v[j+4];p.zRot=v[j+5];
                p.xScale=v[j+6];p.yScale=v[j+7];p.zScale=v[j+8];
            }
        }
    }
}
