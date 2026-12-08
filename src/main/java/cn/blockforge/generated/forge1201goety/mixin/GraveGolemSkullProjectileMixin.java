package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.SupremeHauntedSkullProjectile;
import com.Polarice3.Goety.common.entities.ally.undead.GraveGolem;
import com.Polarice3.Goety.common.entities.projectiles.HauntedSkullProjectile;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 把墓灵巨像 {@code shootProjectile} 里的 {@code new HauntedSkullProjectile(...)}
 * 换成我们自己的 {@link SupremeHauntedSkullProjectile}。
 *
 * <p>这样尺寸/速度都能写在普通子类里（正常 override），不需要在 Goety 的类上做
 * 「mixin 里声明 getDimensions」那种不一定生效的事。
 */
@Mixin(value = GraveGolem.class, remap = false)
public abstract class GraveGolemSkullProjectileMixin {

    @Redirect(
            method = "shootProjectile(Lnet/minecraft/world/entity/LivingEntity;)V",
            at = @At(value = "NEW",
                    target = "com/Polarice3/Goety/common/entities/projectiles/HauntedSkullProjectile"),
            require = 0,
            remap = false)
    private HauntedSkullProjectile goetySupreme$supremeSkull(LivingEntity shooter,
            double xPower, double yPower, double zPower, Level level) {
        return new SupremeHauntedSkullProjectile(shooter, xPower, yPower, zPower, level);
    }
}
