package cn.blockforge.generated.goetysupreme.model;

import cn.blockforge.generated.goetysupreme.block.MobilePrisonFrameBlock;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 门向外跨入空气格。只在主手空手使用时补测，不替换其他方块、实体的常规拾取。 */
@Mod.EventBusSubscriber(modid="goety_supreme", value=Dist.CLIENT)
public final class PrisonDoorPick {
    private static final Direction[] SIDES = {Direction.NORTH,Direction.SOUTH,Direction.WEST,Direction.EAST};
    private static final Vec3 CENTER = new Vec3(.5, .5, .5);
    private static final Door[] DOORS = new Door[3];

    // 由烘焙入口交付原始像素坐标换算后的方盒，射线先逆转方块朝向，再逆转门轴。
    record Door(Vec3 hinge, List<AABB> boxes) {
        Vec3 local(Vec3 p, float yaw, float swing) {
            return p.subtract(CENTER).yRot(yaw).add(CENTER).subtract(hinge).yRot(-swing).add(hinge);
        }

        Vec3 hit(Vec3 start, Vec3 end, Direction facing, int stage) {
            float yaw = (float)Math.toRadians(facing.toYRot()-Direction.NORTH.toYRot());
            float swing = (float)Math.toRadians(stage * 90F / 8);
            Vec3 a=local(start,yaw,swing), b=local(end,yaw,swing);
            double length=a.distanceToSqr(b);
            if (length==0) return null;
            double best=length;
            for (AABB box:boxes) {
                Vec3 h=box.clip(a,b).orElse(null);
                if (h!=null) best=Math.min(best,a.distanceToSqr(h));
            }
            return best<length ? start.lerp(end,Math.sqrt(best/length)) : null;
        }
    }

    static void register(int segment, Vec3 hinge, List<AABB> boxes) {
        DOORS[segment]=new Door(hinge,List.copyOf(boxes));
    }

    private static final class Ray {
        final BlockGetter level;
        final Vec3 start;
        Vec3 end;
        BlockPos nearest;

        Ray(BlockGetter level, Vec3 start, Vec3 end) {
            this.level=level; this.start=start; this.end=end;
        }

        void test(BlockPos pos) {
            var state=level.getBlockState(pos);
            if (!(state.getBlock() instanceof MobilePrisonFrameBlock)) return;
            int part=state.getValue(MobilePrisonFrameBlock.PART), stage=state.getValue(MobilePrisonFrameBlock.DOOR);
            if (stage==0 || !MobilePrisonFrameBlock.isDoorPart(part)) return;
            Door door=DOORS[part/9];
            if (door==null) return;
            Vec3 origin=Vec3.atLowerCornerOf(pos);
            Vec3 hit=door.hit(start.subtract(origin),end.subtract(origin),state.getValue(MobilePrisonFrameBlock.FACING),stage);
            if (hit!=null) { end=hit.add(origin); nearest=pos.immutable(); }
        }

        Boolean visit(BlockPos cell) {
            test(cell);
            for (Direction side:SIDES) test(cell.relative(side));
            return null;
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void use(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || event.getHand()!=InteractionHand.MAIN_HAND) return;
        Minecraft mc=Minecraft.getInstance();
        var player=mc.player;
        if (player==null || mc.level==null || mc.gameMode==null || mc.getCameraEntity()!=player
                || player.isSpectator() || !player.getMainHandItem().isEmpty() || mc.hitResult==null) return;
        Vec3 start=player.getEyePosition(mc.getFrameTime());
        // 原版射线的首个方块或实体就是上界，绝不跨过它交互。
        Vec3 end=mc.hitResult.getLocation();
        double reach=mc.gameMode.getPickRange();
        if (end.distanceToSqr(start)>reach*reach) end=start.add(end.subtract(start).normalize().scale(reach));
        Ray ray=new Ray(mc.level,start,end);
        BlockGetter.traverseBlocks(start,end,ray,Ray::visit,ignored -> false);
        if (ray.nearest==null || !mc.level.getWorldBorder().isWithinBounds(ray.nearest)) return;
        // 远端横梁可伸出半格以上。命中点已验证，仅将原版交互包的坐标投回所属格。
        Vec3 anchor=Vec3.atLowerCornerOf(ray.nearest);
        var hit=new BlockHitResult(new Vec3(
                net.minecraft.util.Mth.clamp(ray.end.x,anchor.x,anchor.x+1),
                ray.end.y, net.minecraft.util.Mth.clamp(ray.end.z,anchor.z,anchor.z+1)),
                Direction.getNearest(start.x-ray.end.x,start.y-ray.end.y,start.z-ray.end.z),ray.nearest,false);
        var result=mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
        event.setSwingHand(event.shouldSwingHand() && result.shouldSwing());
        event.setCanceled(true);
    }
}
