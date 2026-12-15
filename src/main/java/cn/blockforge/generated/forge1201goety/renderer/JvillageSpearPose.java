package cn.blockforge.generated.goetysupreme.renderer;

import com.jerotes.jerotes.client.model.Modelspecial_action;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import cn.blockforge.generated.goetysupreme.renderer.JerotesSpearAnimation;
import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.renderer.JvillageSpearPose;

public final class JvillageSpearPose {

    private static Modelspecial_action<LivingEntity> dummy;
    private static boolean bakeFailed;

    private JvillageSpearPose() {
    }

    public static boolean apply(LivingEntity living, ModelPart head, ModelPart rightArm,
            ModelPart leftArm, ModelPart body, float limbSwing, float limbSwingAmount,
            float ageInTicks, float netHeadYaw, float headPitch) {
        // J 村的 Modelspecial_action 是「持矛特殊动作」动画：它会把 head / 双臂 / body
        // 整段覆写掉。原来这里无条件执行，于是任何一只仆从（哪怕空手、哪怕在骑乘）
        // 每帧都会被这个动画拧一遍，普通姿势（骑乘弯腿、站立）全被盖掉。
        // 只在真的拿着长矛时才跑，其余情况返回 false，把姿势交回 super.setupAnim。
        if (!cn.blockforge.generated.goetysupreme.compat.JerotesItems.isSpear(living.getMainHandItem())
                && !cn.blockforge.generated.goetysupreme.compat.JerotesItems.isSpear(living.getOffhandItem())) {
            return false;
        }
        Modelspecial_action<LivingEntity> instance = dummy();
        if (instance == null) {
            return false;
        }
        try {
            Modelspecial_action.specialAnim(living, instance, head, rightArm, leftArm, body,
                    limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            return true;
        } catch (RuntimeException | LinkageError broken) {
            bakeFailed = true;
            return false;
        }
    }

    private static Modelspecial_action<LivingEntity> dummy() {
        if (dummy != null || bakeFailed) {
            return dummy;
        }
        try {
            ModelPart root = Minecraft.getInstance().getEntityModels()
                    .bakeLayer(Modelspecial_action.LAYER_LOCATION);
            dummy = new Modelspecial_action<>(root);
        } catch (RuntimeException | LinkageError missing) {
            bakeFailed = true;
            dummy = null;
        }
        return dummy;
    }
}
