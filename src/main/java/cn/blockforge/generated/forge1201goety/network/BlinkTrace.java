package cn.blockforge.generated.goetysupreme.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

/** 同刻内多次瞬移也分别保留端点，不依赖客户端插值后的坐标。 */
public record BlinkTrace(Vec3 from,Vec3 to,float yaw,int frame) {
    void write(FriendlyByteBuf b) {
        b.writeDouble(from.x).writeDouble(from.y).writeDouble(from.z);
        b.writeDouble(to.x).writeDouble(to.y).writeDouble(to.z);
        b.writeFloat(yaw);b.writeVarInt(frame);
    }
    static BlinkTrace read(FriendlyByteBuf b){return new BlinkTrace(new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),
            new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readFloat(),b.readVarInt());}
    void handle(Supplier<NetworkEvent.Context> ctx){
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->Client.show(this));
        ctx.get().setPacketHandled(true);
    }
    private static final class Client {
        static void show(BlinkTrace trace){cn.blockforge.generated.goetysupreme.renderer.EndermanServantRenderer.trace(trace);}
    }
}
