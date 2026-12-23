package cn.blockforge.generated.goetysupreme.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 沿用振翅之魂的跨维度查重。只检查已加载实体，不强行加载区块。 */
final class SealedIdentity {
    private SealedIdentity(){}
    static boolean available(ServerLevel server,Player player,ItemStack stack){
        if(!stack.hasTag())return false;
        var saved=stack.getTag().getCompound("entity");
        if(!saved.hasUUID("UUID") || !saved.hasUUID("Owner") || !player.getUUID().equals(saved.getUUID("Owner")))return false;
        var id=saved.getUUID("UUID");
        for(var level:server.getServer().getAllLevels())if(level.getEntity(id)!=null){
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("squad.goety_supreme.duplicate"),true);
            return false;
        }
        return true;
    }
}
