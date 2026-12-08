package cn.blockforge.generated.goetysupreme.item;

import com.Polarice3.Goety.common.items.revive.ReviveServantItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import cn.blockforge.generated.goetysupreme.entity.SoarWingServant;
import cn.blockforge.generated.goetysupreme.util.ServantLimits;

/**
 * 振翅之魂：凌翅的复活道具。对凌翅仆从的尸体使用，满血复活（照 {@code GreenSmithSoulJarItem} 的写法）。
 */
public class SoarWingSoulItem extends ReviveServantItem {

    public SoarWingSoulItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player,
            LivingEntity target, InteractionHand hand) {
        Entity stored = ReviveServantItem.getSummon(stack, player.level());
        if (!(stored instanceof SoarWingServant soar)) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ServerLevel server = (ServerLevel) player.level();
        if (soar.getTrueOwner() != player) {
            return InteractionResult.PASS;
        }
        if (!ServantLimits.hasRoom(server, player, soar.getType())) {
            return InteractionResult.CONSUME;
        }
        soar.moveTo(target.getX(), target.getY(), target.getZ(), player.getYRot(), 0.0F);
        soar.setTrueOwner(player);
        soar.setHealth(soar.getMaxHealth());
        soar.setHasLifespan(false);
        soar.setPersistenceRequired();
        if (server.addFreshEntity(soar)) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
