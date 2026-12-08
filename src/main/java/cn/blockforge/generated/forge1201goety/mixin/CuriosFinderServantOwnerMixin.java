package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.util.ServantOwnerGear;
import com.Polarice3.Goety.utils.CuriosFinder;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;

@Mixin(value = CuriosFinder.class, remap = false)
public abstract class CuriosFinderServantOwnerMixin {

    /**
     * 启示录的晋升之环（{@code goety_revelation:ascension_halo}）。
     *
     * <p>它的所有被动（限伤、火焰/爆炸/摔落等一整套免疫、药剂免疫、伤害抗性）都是
     * 通过 {@code ATAHelper.hasHalo(entity) -> CuriosFinder.hasCurio(entity, ...)} 判定的。
     * 下面两个注入让「仆从查 curio」回退成「查主人的 curio」，于是仆从被判定成戴着
     * 晋升之环，把这一整串被动全继承了——实测连玩家生物仆从的仆从都吃到了限伤。</p>
     *
     * <p>这里只把「晋升之环」这一个物品排除出继承：仆从不再因为主人戴它而获得
     * 限伤/免疫，其余 curio（戒指、护符等）的继承逻辑保持不变。</p>
     */
    private static final ResourceLocation ASCENSION_HALO =
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "ascension_halo");

    @Nullable
    private static ItemStack haloProbe;

    /** 该谓词是不是在查晋升之环：用一个光环的 ItemStack 去试它。 */
    private static boolean isHaloQuery(Predicate<ItemStack> filter) {
        Item haloItem = BuiltInRegistries.ITEM.get(ASCENSION_HALO);
        if (haloItem == Items.AIR) {
            return false;
        }
        if (haloProbe == null) {
            haloProbe = new ItemStack(haloItem);
        }
        return filter.test(haloProbe);
    }

    @Inject(
            method = "hasCurio(Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Predicate;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 1)
    private static void goetySupreme$servantInheritsOwnerCurio(LivingEntity entity,
            Predicate<ItemStack> filter, CallbackInfoReturnable<Boolean> callback) {
        if (isHaloQuery(filter)) {
            return;
        }
        if (ServantOwnerGear.inheritsOwnerGear(entity)
                && ServantOwnerGear.ownerHasCurio(entity, filter)) {
            callback.setReturnValue(true);
        }
    }

    @Inject(
            method = "hasCurio(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 1)
    private static void goetySupreme$servantInheritsOwnerCurioItem(LivingEntity entity,
            Item item, CallbackInfoReturnable<Boolean> callback) {
        if (item == BuiltInRegistries.ITEM.get(ASCENSION_HALO)) {
            return;
        }
        if (ServantOwnerGear.inheritsOwnerGear(entity)
                && ServantOwnerGear.ownerHasCurio(entity, item)) {
            callback.setReturnValue(true);
        }
    }
}
