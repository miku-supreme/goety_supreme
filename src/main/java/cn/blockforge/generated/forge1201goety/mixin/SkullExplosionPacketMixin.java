package cn.blockforge.generated.goetysupreme.mixin;

import cn.blockforge.generated.goetysupreme.entity.*;
import cn.blockforge.generated.goetysupreme.network.ModNetwork;
import cn.blockforge.generated.goetysupreme.network.SkullExplosionPacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(ServerLevel.class)
public abstract class SkullExplosionPacketMixin {
    @Redirect(method="m_254877_",at=@At(value="INVOKE",target="Lnet/minecraft/server/network/ServerGamePacketListenerImpl;m_9829_(Lnet/minecraft/network/protocol/Packet;)V"),remap=false,require=0)
    private void supreme$mapped(ServerGamePacketListenerImpl link,Packet<?> packet,Entity source,DamageSource damage,
            ExplosionDamageCalculator calc,double x,double y,double z,float power,boolean fire,Level.ExplosionInteraction kind) {
        supreme$send(link,packet,source,kind);
    }
    @Redirect(method="explode",at=@At(value="INVOKE",target="Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V"),remap=false,require=0)
    private void supreme$dev(ServerGamePacketListenerImpl link,Packet<?> packet,Entity source,DamageSource damage,
            ExplosionDamageCalculator calc,double x,double y,double z,float power,boolean fire,Level.ExplosionInteraction kind) {
        supreme$send(link,packet,source,kind);
    }
    private static void supreme$send(ServerGamePacketListenerImpl link,Packet<?> packet,Entity source,Level.ExplosionInteraction kind) {
        int storm=cn.blockforge.generated.goetysupreme.network.ShotStyle.stormStyle(source);
        if(storm!=0 && packet instanceof ClientboundExplodePacket explosion){
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->link.player),new SkullExplosionPacket(explosion,storm));
            return;
        }
        if(kind==Level.ExplosionInteraction.NONE && source instanceof ServantWitherSkull skull
                && packet instanceof ClientboundExplodePacket explosion && explosion.getToBlow().isEmpty()
                && (skull.isAstralSkull() || skull.getOwner() instanceof NamelessWither)) {
            int style=skull.isAstralSkull() ? (skull instanceof EnhancedWitherSkull ? 2:1):3;
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->link.player),new SkullExplosionPacket(explosion,style));
        } else link.send(packet);
    }
}
