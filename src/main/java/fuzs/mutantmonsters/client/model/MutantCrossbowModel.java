package fuzs.mutantmonsters.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.model.geom.ModelPart;

public class MutantCrossbowModel extends Model {

    public final ModelPart armWear;
    public final ModelPart middle;

    public MutantCrossbowModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.armWear = root;
        this.middle = root;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
            float red, float green, float blue, float alpha) {
    }
}
