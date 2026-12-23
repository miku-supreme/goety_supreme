package cn.blockforge.generated.goetysupreme.network;

import cn.blockforge.generated.goetysupreme.gui.PlayerMobServantInventoryMenu;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

/** 只发送当前菜单需要的只读快照；所有操作走服务端菜单按钮。 */
public record ServantPanel(int container,CompoundTag data){
    void write(FriendlyByteBuf buf){buf.writeVarInt(container);buf.writeNbt(data);}
    static ServantPanel read(FriendlyByteBuf buf){return new ServantPanel(buf.readVarInt(),buf.readNbt());}
    void handle(Supplier<NetworkEvent.Context> ctx){
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->Client.accept(this));ctx.get().setPacketHandled(true);
    }
    private static class Client {
        static void accept(ServantPanel packet){
            var player=net.minecraft.client.Minecraft.getInstance().player;
            if(player!=null && player.containerMenu instanceof PlayerMobServantInventoryMenu menu && menu.containerId==packet.container && packet.data!=null)
                menu.panel=packet.data;
        }
    }
}
