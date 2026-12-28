package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.data.SerponEvents;
import cn.blockforge.generated.goetysupreme.data.SerponRelations;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

@Pseudo
@Mixin(targets="com.jerotes.jerotesvillage.entity.Boss.Biome.SerponCombatExecuterEntity",remap=false)
abstract class JvSerponWaveMixin {
    @Redirect(method="summonEntity",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/EntityType;m_262496_(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/MobSpawnType;)Lnet/minecraft/world/entity/Entity;"),remap=false,require=0)
    private Entity supreme$wave(EntityType<?> type,ServerLevel level,BlockPos pos,MobSpawnType reason){
        Entity child=type.spawn(level,pos,reason);
        if(SerponEvents.member(child))child.getPersistentData().putUUID(SerponRelations.BATTLE,((Entity)(Object)this).getUUID());
        return child;
    }
}
