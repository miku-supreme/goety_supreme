package cn.blockforge.generated.goetysupreme.model;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.PrisonDetector;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class PrisonDetectorModel extends HierarchicalModel<PrisonDetector> {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,"prison_detector"),"main");
    private final ModelPart root,head,ring;
    public PrisonDetectorModel(ModelPart root) {
        this.root=root;head=root.getChild("head");ring=head.getChild("ring");
    }
    @Override public ModelPart root(){return root;}
    public static LayerDefinition layer(){
        MeshDefinition mesh=new MeshDefinition();
        // 整体下移 4 像素使环底和实体底面一致；head 和 ring 保留原始相对轴心。
        var head=mesh.getRoot().addOrReplaceChild("head",CubeListBuilder.create()
                .texOffs(0,0).addBox(-3,-6,-5,6,6,8)
                .texOffs(28,5).addBox(-3,-6,-8,6,6,3)
                .texOffs(46,4).addBox(-2,-1,-2,4,2,4),PartPose.offset(0,21,0));
        head.addOrReplaceChild("ring",CubeListBuilder.create().texOffs(0,14)
                .addBox(-2.5F,-0.5F,-2.5F,5,1,5),PartPose.offset(0,2.5F,0));
        return LayerDefinition.create(mesh,64,64);
    }
    @Override public void setupAnim(PrisonDetector entity,float swing,float amount,float age,float yaw,float pitch){
        head.yRot=yaw*Mth.DEG_TO_RAD;head.xRot=pitch*Mth.DEG_TO_RAD;
        // 不洁圣冠 halo1 的角速度；探测器的环平放，绕自身 Y 轴旋转。
        ring.yRot=age*0.01F;
    }
}
