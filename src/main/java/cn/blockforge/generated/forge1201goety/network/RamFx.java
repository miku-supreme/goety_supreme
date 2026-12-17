package cn.blockforge.generated.goetysupreme.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/** 一次性视觉快照，不依赖客户端收到位置更新与动作结束的先后顺序。 */
public record RamFx(boolean shell,Vec3 from,Vec3 to,float size) {
    // 同点的非球壳快照表示原地雷暴，渡魂只发送有位移的冲刺。
    public static RamFx thunder(Vec3 point,float radius){return new RamFx(false,point,point,radius);}
    public void send(Entity source){
        ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(()->source),this);
    }
    void write(FriendlyByteBuf b){
        b.writeBoolean(shell);b.writeDouble(from.x).writeDouble(from.y).writeDouble(from.z);
        b.writeDouble(to.x).writeDouble(to.y).writeDouble(to.z).writeFloat(size);
    }
    static RamFx read(FriendlyByteBuf b){return new RamFx(b.readBoolean(),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),
            new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readFloat());}
    void handle(Supplier<NetworkEvent.Context> ctx){
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->Client.accept(this));
        ctx.get().setPacketHandled(true);
    }
    private static final class Client {
        static void accept(RamFx fx){
            var level=net.minecraft.client.Minecraft.getInstance().level;
            if(level==null)return;
            if(fx.shell)cn.blockforge.generated.goetysupreme.renderer.ClientMissileEffects.ram(level,fx.from,fx.to,fx.size);
            else if(fx.from.equals(fx.to))cn.blockforge.generated.goetysupreme.renderer.ClientMissileEffects.thunder(level,fx.from,fx.size);
            else cn.blockforge.generated.goetysupreme.renderer.AttackTrails.shortDash(level,fx.from,fx.to,fx.size);
        }
    }
}
