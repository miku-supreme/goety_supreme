package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.renderer.ClientIfritAfterimage;
import cn.blockforge.generated.goetysupreme.renderer.IfritRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 全局残影渲染：把「实体已经消失、但残影还没跑完」的那部分画出来。
 *
 * <p>舞会分身离场是本体直接 discard、残影留在原地淡出。实体一没，它自己的渲染器就不再被调用，
 * 所以这里在 {@code AFTER_ENTITIES} 阶段单独把这些遗留快照画一遍。
 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT)
public final class AfterimageRenderEvents {

    private AfterimageRenderEvents() {
    }
    @SubscribeEvent public static void unload(net.minecraftforge.event.level.LevelEvent.Unload event){
        if(event.getLevel().isClientSide())cn.blockforge.generated.goetysupreme.renderer.EndermanServantRenderer.clearEchoes();
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        PoseStack poseStack = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffer = minecraft.renderBuffers().bufferSource();
        int light = net.minecraft.client.renderer.LightTexture.FULL_BRIGHT;

        poseStack.pushPose();
        // 事件给的是相机相对坐标，先平移到世界原点
        poseStack.translate(-cam.x, -cam.y, -cam.z);
        cn.blockforge.generated.goetysupreme.renderer.EndermanServantRenderer.drawEchoes(poseStack,buffer,event.getPartialTick());

        float age = minecraft.level.getGameTime()
                + minecraft.getFrameTime();

        // 储君本体 / 它自己召唤的分身
        ClientIfritAfterimage.renderOrphans(IfritRenderer.getShadowModel(), poseStack, buffer, light, age);
        // 炼狱假面召唤的分身
        cn.blockforge.generated.goetysupreme.renderer.ClientIfritCloneAfterimage.renderOrphans(
                cn.blockforge.generated.goetysupreme.renderer.IfritCloneRenderer.getShadowModel(),
                poseStack, buffer, light, age);

        poseStack.popPose();
        buffer.endBatch();
    }
}
