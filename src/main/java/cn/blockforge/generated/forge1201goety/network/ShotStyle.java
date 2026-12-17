package cn.blockforge.generated.goetysupreme.network;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.*;
import cn.blockforge.generated.goetysupreme.util.GraveSoulBoundEnhancements;
import com.Polarice3.Goety.common.entities.ally.undead.GraveGolem;
import com.Polarice3.Goety.common.entities.projectiles.HauntedSkullProjectile;
import com.Polarice3.Goety.common.entities.projectiles.NecroBolt;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** Forge 生成包不保证带有原版投射者 ID。只同步渲染分类，不在客户端改写 owner。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public record ShotStyle(int id,UUID uuid,int style) {
    private static final String KEY="goety_supreme:shot_style";
    public static boolean is(Entity e,int value){return e.getPersistentData().getInt(KEY)==value;}
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || !(event.getTarget() instanceof Projectile p))return;
        int style;
        if(p.getClass()==NecroBolt.class && p.getOwner() instanceof AbstractGreenSmith) style=1;
        else if(p instanceof HauntedSkullProjectile && p.getOwner() instanceof GraveGolem g && GraveSoulBoundEnhancements.stages(g)>0)style=2;
        else if(p instanceof ServantWitherSkull && p.getOwner() instanceof NamelessWither)style=3;
        else return;
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ShotStyle(p.getId(),p.getUUID(),style));
    }
    void write(FriendlyByteBuf b){b.writeVarInt(id);b.writeUUID(uuid);b.writeByte(style);}
    static ShotStyle read(FriendlyByteBuf b){return new ShotStyle(b.readVarInt(),b.readUUID(),b.readUnsignedByte());}
    void handle(Supplier<NetworkEvent.Context> ctx){
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->Client.accept(this));
        ctx.get().setPacketHandled(true);
    }
    private static final class Client {
        static void accept(ShotStyle p){
            var level=net.minecraft.client.Minecraft.getInstance().level;
            if(level==null)return;
            var e=level.getEntity(p.id);
            if(e instanceof Projectile && e.getUUID().equals(p.uuid))e.getPersistentData().putInt(KEY,p.style);
        }
    }
}
