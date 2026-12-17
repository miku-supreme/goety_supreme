package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.revive.ReviveServantItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 死亡时把玩家背包里的空灵魂罐换成对应死法的灵魂罐。
 *
 * <p>{@code AbstractSoulReaper} 与 {@code AbstractReaperNecromancer} 都直接继承 {@code Summoned}、
 * 彼此没有父子关系，所以这段只能放在工具类里共用，不能塞进任一边的基类。
 */
public final class SoulJarDelivery {

    private SoulJarDelivery() {
    }

    public static void deliver(Summoned servant, Item jarItem) {
        if (GreenSmithSoulJarGuard.shouldBlockSoulJar(servant)) {
            return;
        }
        if (!(servant.getTrueOwner() instanceof Player player)) {
            return;
        }
        ItemStack emptyJar = ItemStack.EMPTY;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.EMPTY_SOUL_JAR.get())) {
                emptyJar = stack;
                break;
            }
        }
        if (emptyJar.isEmpty()) {
            return;
        }
        if (!player.getAbilities().instabuild) {
            emptyJar.shrink(1);
        }
        ItemStack jar = new ItemStack(jarItem);
        ReviveServantItem.setOwnerName(player, jar);
        ReviveServantItem.setSummon(servant, jar);
        ReviveCooldown.grantOnDelivery(player, jar);
        if (!player.getInventory().add(jar)) {
            player.drop(jar, false, true);
        }
    }
}
