package cn.blockforge.generated.goetysupreme.item;

import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.entity.SerponCombatExecuter;
import cn.blockforge.generated.goetysupreme.util.ReviveCooldown;
import cn.blockforge.generated.goetysupreme.util.ServantLimits;
import com.Polarice3.Goety.common.items.revive.ReviveServantItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.registries.ForgeRegistries;

public final class SerponRecallMedalItem extends ReviveServantItem {
    private static final ResourceLocation CONNECTION_POINT =
            ResourceLocation.fromNamespaceAndPath("jerotesvillage", "serpon_connection_point");

    public SerponRecallMedalItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var clicked = context.getClickedPos();
        if (!CONNECTION_POINT.equals(ForgeRegistries.BLOCKS.getKey(level.getBlockState(clicked).getBlock()))) {
            return InteractionResult.PASS;
        }
        var player = context.getPlayer();
        var stack = context.getItemInHand();
        if (player == null || player.isSpectator() || !JerotesVillageCompat.isJvillageServantLoadable()
                || stack.getTag() == null || !stack.getTag().contains("entity")) {
            return InteractionResult.FAIL;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        if (ReviveCooldown.isOnCooldown(player, stack)
                || !(getSummon(stack, server) instanceof SerponCombatExecuter executer)
                || !player.getUUID().equals(executer.getOwnerId())
                || !ServantLimits.hasRoom(server, player, executer.getType())) {
            return InteractionResult.FAIL;
        }
        for (ServerLevel dimension : server.getServer().getAllLevels()) {
            if (dimension.getEntity(executer.getUUID()) != null) {
                return InteractionResult.FAIL;
            }
        }
        // 载入原执战者，不重新初始化装备、增益或契约期限。
        var pos = clicked.above();
        executer.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, player.getYRot(), 0.0F);
        executer.setTrueOwner(player);
        executer.setHealth(executer.getMaxHealth());
        executer.deathTime = 0;
        executer.hurtTime = 0;
        if (!server.noCollision(executer) || !server.addFreshEntity(executer)) {
            return InteractionResult.FAIL;
        }
        ReviveCooldown.grantAfterRevive(player, stack);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}
