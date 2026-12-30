package cn.blockforge.generated.goetysupreme.util;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.server.level.ServerPlayer;

/** 不缓存玩家引用；退出游戏或归属失效时不允许继续维持法术。 */
public final class PlayerMobSoulAccount {
    private PlayerMobSoulAccount(){}
    public static ServerPlayer owner(PlayerMobServant mob){
        if(mob.level().isClientSide || mob.getServer()==null || !mob.isAlive())return null;
        var player=RingServantGear.ownerChainPlayer(mob);
        return player instanceof ServerPlayer server && !server.isRemoved()
                && mob.getServer().getPlayerList().getPlayer(server.getUUID())==server?server:null;
    }
    public static boolean pay(PlayerMobServant mob,int cost){
        var player=owner(mob);
        if(player==null)return false;
        if(cost<=0 || player.isCreative())return true;
        if(!SEHelper.getSoulsAmount(player,cost))return false;
        SEHelper.decreaseSouls(player,cost);
        return true;
    }
    public static void restore(PlayerMobServant mob,int amount){
        var player=owner(mob);
        if(player!=null && amount>0)SEHelper.increaseSouls(player,amount);
    }
}
