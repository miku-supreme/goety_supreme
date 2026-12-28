package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.data.SerponRelations;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

/** 直接取信号弹产生的那只蛇执，不用最近玩家或范围猜测首场。 */
@Pseudo
@Mixin(targets="com.jerotes.jerotesvillage.item.SerponSignalBullet",remap=false)
abstract class JvSerponSignalMixin {
    @Redirect(method={"useOn","m_6225_"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/EntityType;m_262496_(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/MobSpawnType;)Lnet/minecraft/world/entity/Entity;"),remap=false,require=0)
    private Entity supreme$start(EntityType<?> type,ServerLevel level,BlockPos pos,MobSpawnType reason,UseOnContext ctx){
        Entity boss=type.spawn(level,pos,reason);
        if(boss instanceof LivingEntity living && living.isAddedToWorld() && ctx.getPlayer()!=null)
            SerponRelations.started(ctx.getPlayer(),living);
        return boss;
    }
}
