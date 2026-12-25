package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ExperienceOrb.class, remap = false)
abstract class ExperienceOrbMendingMixin {
    @Shadow(aliases={"f_20771_"},remap=false) private Player followingPlayer;
    @Unique private PlayerMobServant supreme$magnet;
    @Unique private Player supreme$pausedPlayer;

    // 原版每 20 刻查一次目标；在第一次读取目标前选择唯一吸引者，随后仍由原版移动、阻尼和合并。
    @Inject(method={"m_8119_","tick"},at={
            @At(value="FIELD",target="Lnet/minecraft/world/entity/ExperienceOrb;followingPlayer:Lnet/minecraft/world/entity/player/Player;",ordinal=0),
            @At(value="FIELD",target="Lnet/minecraft/world/entity/ExperienceOrb;f_20771_:Lnet/minecraft/world/entity/player/Player;",ordinal=0)
    },require=1,allow=1,remap=false)
    private void supreme$chooseMagnet(CallbackInfo ci){
        ExperienceOrb orb=(ExperienceOrb)(Object)this;
        if(orb.isRemoved())return;
        if(orb.tickCount%20==1){
            supreme$magnet=null;
            double best=64;
            for(var p:orb.level().getEntitiesOfClass(PlayerMobServant.class,orb.getBoundingBox().inflate(8))){
                double d=orb.distanceToSqr(p);
                if(d<best && p.attractsExperience()){best=d;supreme$magnet=p;}
            }
            if(supreme$magnet!=null)followingPlayer=orb.level().getNearestPlayer(orb,8);
        }
        var p=supreme$magnet;
        if(p==null)return;
        if(p.level()!=orb.level() || !p.attractsExperience() || orb.distanceToSqr(p)>=64){supreme$magnet=null;return;}
        if(followingPlayer!=null && followingPlayer.isAlive() && !followingPlayer.isSpectator()
                && orb.distanceToSqr(followingPlayer)<=orb.distanceToSqr(p))return;
        Vec3 delta=p.position().add(0,p.getEyeHeight()/2.0D,0).subtract(orb.position());
        if(delta.lengthSqr()>=64)return;
        double factor=1-delta.length()/8.0D;
        supreme$pausedPlayer=followingPlayer;followingPlayer=null;
        orb.setDeltaMovement(orb.getDeltaMovement().add(delta.normalize().scale(factor*factor*.1D)));
    }

    @Inject(method = {"m_8119_", "tick"}, at = @At("TAIL"), require = 1, remap = false)
    private void goetySupreme$repairServantEquipment(CallbackInfo ci) {
        if(supreme$pausedPlayer!=null){followingPlayer=supreme$pausedPlayer;supreme$pausedPlayer=null;}
        ExperienceOrb orb = (ExperienceOrb) (Object) this;
        if (!(orb.level() instanceof ServerLevel level) || orb.isRemoved()) {
            return;
        }
        for (PlayerMobServant servant : level.getEntitiesOfClass(
                PlayerMobServant.class, orb.getBoundingBox().inflate(1.1D))) {
            servant.tryPickupMendingOrb(orb);
            if (orb.isRemoved()) return;
        }
    }
}
