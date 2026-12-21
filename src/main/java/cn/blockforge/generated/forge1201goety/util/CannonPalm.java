package cn.blockforge.generated.goetysupreme.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** 发射帧的模型空间采样。服务端不加载客户端模型或动画资源。 */
public final class CannonPalm {
    private CannonPalm() {}
    private static final float ORIGIN=1.501F;
    private static Quaternionf rotation(float yaw){
        return new Quaternionf().rotationY((float)Math.toRadians(180D-yaw)).rotateZ((float)Math.PI);
    }
    private static Vec3 world(LivingEntity mob,Vector3f local){
        rotation(mob.yBodyRot).transform(local.sub(0,ORIGIN,0));
        return mob.position().add(local.x,local.y,local.z);
    }
    public static Vec3 coal(LivingEntity mob){
        // 普通和强化模型：手炮发射第22刻，hand 掌面中心 (0,7,0)。
        return world(mob,new Vector3f(-1.342849F,-3.145268F,-2.570187F));
    }
    public static Vec3 redstone(LivingEntity mob,LivingEntity target){
        Vector3f aim=null;
        if(target!=null && target.isAlive()){
            var delta=target.position().add(0,target.getBbHeight()*.5,0).subtract(mob.position());
            aim=new Vector3f((float)delta.x,(float)delta.y,(float)delta.z);
            rotation(mob.yBodyRot).conjugate().transform(aim).add(0,ORIGIN,0);
        }
        return world(mob,redstoneLocal(aim));
    }
    static Vector3f redstoneLocal(Vector3f target){
        // GolemClip.antiair 第18刻：根、髋、骨盆、上身、右臂、肩、手。
        var hip=new Matrix4f().translate(0,23F/16,0).rotateX(1.570796F)
                .translate(1.52F/16,2.014F/16,26.190001F/16).rotateZYX(.547649F,-.072292F,-.126414F);
        var upper=new Matrix4f().translate(.915F/16,4.890100F/16,10.159400F/16).rotateZYX(.255289F,.004416F,.343750F);
        var parent=new Matrix4f(hip).mul(upper);
        var arm=new Quaternionf().rotationZYX(-.494235F,.049719F,-5.033269F);
        var shoulder=new Matrix4f().translate(-1,-2F/16,12F/16).rotateZYX(.083409F,.004992F,-.228603F);
        var hand=new Matrix4f().translate(-.494400F/16,.886500F/16,5.905800F/16).rotateZYX(-.009512F,-.031243F,.029311F);
        var pivot=new Vector3f(-42.652699F/16,-9.281700F/16,42.720001F/16);
        // 与 RagingArmAim 相同的三次肩腕求解；瞄准时不含骨盆，最终烘焙位置含骨盆。
        if(target!=null){
            var inverse=new Matrix3f().set(parent).invert();
            for(int n=0;n<3;n++){
                var m=new Matrix4f(parent).translate(pivot).rotate(arm).mul(shoulder);
                var origin=m.getTranslation(new Vector3f());
                var forward=m.mul(hand).getTranslation(new Vector3f()).sub(origin);
                var desired=new Vector3f(target).sub(origin);
                if(desired.lengthSquared()==0)break;
                arm.premul(new Quaternionf().rotationTo(inverse.transform(forward),inverse.transform(desired)));
            }
        }
        // 掌面位于 h_right_hand_0 的 +Y 面，取含 0.2 膨胀的面中心。
        return hip.translate(0,0,-3F/16).mul(upper).translate(pivot).rotate(arm).mul(shoulder).mul(hand)
                .translate(0,-4.209F/16,9.5F/16).rotateX(1.5708F)
                .transformPosition(-.5F/16,10.7F/16,-3.7F/16,new Vector3f());
    }
}
