package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.AbstractGreenSmith;
import com.Polarice3.Goety.common.entities.projectiles.NecroBolt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 只响应绿豆的原生魔弹撞块终态，不接管无名凋灵的子类弹体，也不监听区块卸载。 */
@Mixin(value=NecroBolt.class,remap=false)
public abstract class SmithBoltImpactMixin {
    @org.spongepowered.asm.mixin.Unique private boolean supreme$firePlaced;

    @Inject(method={"m_8060_","onHitBlock"},at=@At("RETURN"),require=1,remap=false)
    private void supreme$impact(BlockHitResult hit,CallbackInfo ci){
        supreme$landFire(hit);
    }

    @org.spongepowered.asm.mixin.Unique
    private void supreme$landFire(BlockHitResult hit){
        NecroBolt bolt=(NecroBolt)(Object)this;
        if(supreme$firePlaced || bolt.getClass()!=NecroBolt.class || !(bolt.level() instanceof ServerLevel level)
                || !(bolt.getOwner() instanceof AbstractGreenSmith smith) || !bolt.isRemoved())return;
        supreme$firePlaced=true;
        var at=hit.getLocation();
        smith.spawnGreenFire(level,at.x,at.y,at.z);
    }

    @Inject(method={"m_8119_","tick"},at=@At("RETURN"),require=1,remap=false)
    private void supreme$expire(CallbackInfo ci){
        NecroBolt bolt=(NecroBolt)(Object)this;
        if(supreme$firePlaced || bolt.getClass()!=NecroBolt.class || !(bolt.level() instanceof ServerLevel level)
                || bolt.getRemovalReason()!=net.minecraft.world.entity.Entity.RemovalReason.DISCARDED
                || bolt.tickCount!=com.Polarice3.Goety.utils.MathHelper.secondsToTicks(20)
                || !(bolt.getOwner() instanceof AbstractGreenSmith smith) || !smith.isAlive()
                || !level.isLoaded(bolt.blockPosition()))return;
        // 正常超时仅在脚下存在接触面时落火，不把空中飞失的弹体变为悬空火焰。
        var hit=level.clip(new net.minecraft.world.level.ClipContext(bolt.position(),
                bolt.position().subtract(0,bolt.getBbHeight(),0),net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE,bolt));
        if(hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK)supreme$landFire(hit);
    }
}
