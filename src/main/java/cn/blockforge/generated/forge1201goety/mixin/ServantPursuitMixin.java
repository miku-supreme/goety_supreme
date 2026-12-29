package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.MeleePathPolicy;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 只筛近战目标的两处路径请求。保留原版攻击距离回退、瞄准、冷却及命中代码。 */
@Mixin(value=net.minecraft.world.entity.ai.goal.MeleeAttackGoal.class,remap=false)
public abstract class ServantPursuitMixin {
    @Shadow @Final protected PathfinderMob f_25540_;
    @Unique private PathNavigation supreme$navigation;
    @Unique private BlockPos supreme$to, supreme$from;
    @Unique private int supreme$id, supreme$accuracy, supreme$delay;
    @Unique private long supreme$time;
    @Unique private Path supreme$partial;

    @Unique private boolean supreme$skip(PathNavigation nav, Entity target, int accuracy, MeleePathPolicy unit) {
        if (unit.supremeHoldMelee()) {
            supreme$navigation=null;
            supreme$partial=null;
            return true;
        }
        if (nav!=supreme$navigation || target.getId()!=supreme$id || !target.blockPosition().equals(supreme$to)
                || !f_25540_.blockPosition().equals(supreme$from) || accuracy>supreme$accuracy) return false;
        long elapsed=f_25540_.level().getGameTime()-supreme$time;
        return elapsed>=0 && elapsed<supreme$delay;
    }

    @Unique private void supreme$record(PathNavigation nav, Entity target, int accuracy, Path path) {
        if(path!=null && path.canReach()) {
            supreme$navigation=null;
            supreme$partial=null;
            return;
        }
        boolean repeated=nav==supreme$navigation && target.getId()==supreme$id && target.blockPosition().equals(supreme$to)
                && f_25540_.blockPosition().equals(supreme$from);
        // 采用原版导航 20 刻重算、100 刻卡住检查；目标、所在格或导航器改变立即放行。
        supreme$delay=repeated?Math.min(100,supreme$delay+20):20;
        supreme$navigation=nav;supreme$to=target.blockPosition().immutable();supreme$from=f_25540_.blockPosition().immutable();
        supreme$id=target.getId();supreme$accuracy=accuracy;supreme$time=f_25540_.level().getGameTime();supreme$partial=path;
    }

    @Redirect(method="m_8036_()Z",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/ai/navigation/PathNavigation;m_6570_(Lnet/minecraft/world/entity/Entity;I)Lnet/minecraft/world/level/pathfinder/Path;"),require=0)
    private Path supreme$start(PathNavigation nav, Entity target, int accuracy) {
        if (!(f_25540_ instanceof MeleePathPolicy unit) || f_25540_.getTarget()!=target) return nav.createPath(target,accuracy);
        if (supreme$skip(nav,target,accuracy,unit)) return supreme$partial!=null && nav.getPath()==supreme$partial && !nav.isDone()?supreme$partial:null;
        Path path=nav.createPath(target,accuracy);
        supreme$record(nav,target,accuracy,path);
        return path;
    }

    @Redirect(method="m_8037_()V",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/ai/navigation/PathNavigation;m_5624_(Lnet/minecraft/world/entity/Entity;D)Z"),require=0)
    private boolean supreme$chase(PathNavigation nav, Entity target, double speed) {
        if (!(f_25540_ instanceof MeleePathPolicy unit) || f_25540_.getTarget()!=target) return nav.moveTo(target,speed);
        if (supreme$skip(nav,target,1,unit)) return supreme$partial!=null && nav.getPath()==supreme$partial && !nav.isDone();
        boolean moved=nav.moveTo(target,speed);
        supreme$record(nav,target,1,moved?nav.getPath():null);
        return moved;
    }
}
