package cn.blockforge.generated.goetysupreme.util;

import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;

/**
 * 非弹体、非 {@code IOwned}/{@code OwnableEntity} 的自定义爆炸实体实现它，
 * 让 {@link ModExplosionFriendlyFire} 能把爆炸归属到施放者/主人，从而过滤主人友军。
 */
public interface ModExplosionOwner {

    @Nullable
    LivingEntity getExplosionOwner();
}
