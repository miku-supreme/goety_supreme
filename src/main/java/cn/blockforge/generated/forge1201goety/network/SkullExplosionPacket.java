package cn.blockforge.generated.goetysupreme.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** 透传原版数据，只有这两种非拆方块头骨不绘制原版爆炸粒子。 */
public record SkullExplosionPacket(ClientboundExplodePacket original, int style) {
    public void encode(FriendlyByteBuf buf) { original.write(buf); buf.writeByte(style); }
    public static SkullExplosionPacket decode(FriendlyByteBuf buf) {
        return new SkullExplosionPacket(new ClientboundExplodePacket(buf),buf.readUnsignedByte());
    }
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->Client.play(original,style));
        ctx.get().setPacketHandled(true);
    }
    private static final class Client {
        static void play(ClientboundExplodePacket p,int style) {
            var mc=net.minecraft.client.Minecraft.getInstance();
            if(mc.level==null || mc.player==null) return;
            new net.minecraft.world.level.Explosion(mc.level,null,p.getX(),p.getY(),p.getZ(),p.getPower(),p.getToBlow()).finalizeExplosion(false);
            mc.player.setDeltaMovement(mc.player.getDeltaMovement().add(p.getKnockbackX(),p.getKnockbackY(),p.getKnockbackZ()));
            cn.blockforge.generated.goetysupreme.renderer.ClientMissileEffects.skullBurst(mc.level,p.getX(),p.getY(),p.getZ(),style,p.getPower());
        }
    }
}
