package cn.blockforge.generated.goetysupreme.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

/** 使用原件逐面坐标，Forge 负责复制玩家各关节的当前姿势。 */
public final class WitherSuitModel extends HumanoidModel<LivingEntity> {
    private final EquipmentSlot slot;
    public WitherSuitModel(EquipmentSlot slot){
        super(LayerDefinition.create(createMesh(CubeDeformation.NONE,0),64,64).bakeRoot());
        this.slot=slot;
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,float r,float g,float b,float a){
        for(var part:WitherSuitMesh.PARTS){
            if(part.slot()!=slot)continue;
            ModelPart joint=switch(part.bone()){
                case "head" -> head;
                case "leftArm" -> leftArm;
                case "rightArm" -> rightArm;
                case "leftLeg" -> leftLeg;
                case "rightLeg" -> rightLeg;
                default -> body;
            };
            pose.pushPose();
            if(young){pose.scale(.5F,.5F,.5F);pose.translate(0,1.5,0);}
            joint.translateAndRotate(pose);
            var mat=pose.last();var xyz=new Vector3f();var n=new Vector3f();
            float[] q=part.data();
            for(int i=0;i<q.length;i+=23){
                mat.normal().transform(n.set(q[i],q[i+1],q[i+2])).normalize();
                for(int j=i+3;j<i+23;j+=5){
                    mat.pose().transformPosition(xyz.set(q[j],q[j+1],q[j+2]));
                    out.vertex(xyz.x,xyz.y,xyz.z,r,g,b,a,q[j+3],q[j+4],overlay,light,n.x,n.y,n.z);
                }
            }
            pose.popPose();
        }
    }
}
