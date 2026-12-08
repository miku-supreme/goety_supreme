package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.common.entities.projectiles.RazorWind;
import com.Polarice3.Goety.common.entities.projectiles.SlashProjectile;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;

/**
 * 凌翅的风刃。直接复用 Goety 风刃聚晶（{@code RazorWindSpell}）的投射物 {@link RazorWind}：
 * 只有「命中后额外给 10 秒失明」这一层是本类加的，飞行、伤害、粒子全部走 Goety 原版。
 */
public class SoarWingWindBlade extends RazorWind {

    /** 失明时长（用户口径：10 秒）。 */
    private static final int BLINDNESS_TICKS = 200;

    public SoarWingWindBlade(EntityType<? extends SlashProjectile> type, Level level) {
        super(type, level);
    }

    public SoarWingWindBlade(Level level, LivingEntity shooter, float damage) {
        super(ModEntityTypes.SOAR_WING_WIND_BLADE.get(), level);
        this.setOwner(shooter);
        this.setDamage(damage);
        this.setRadius(0.6F);
        this.setMaxLifeSpan(40);
    }

    @Override
    public void damageEntity(Entity entity) {
        super.damageEntity(entity);
        if (entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_TICKS, 0, false, true));
        }
    }
}
