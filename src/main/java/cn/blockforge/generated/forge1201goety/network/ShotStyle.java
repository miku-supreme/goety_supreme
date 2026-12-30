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

/** 补充外观分类及实际初速、推力。只在开始追踪时传递，不改写 owner。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public record ShotStyle(int id,UUID uuid,int style,net.minecraft.world.phys.Vec3 velocity,net.minecraft.world.phys.Vec3 power) {
    private ShotStyle(Entity e,int style){
        this(e.getId(),e.getUUID(),style,e.getDeltaMovement(),e instanceof net.minecraft.world.entity.projectile.AbstractHurtingProjectile h
                ?new net.minecraft.world.phys.Vec3(h.xPower,h.yPower,h.zPower):null);
    }
    private static final String KEY="goety_supreme:shot_style";
    public static boolean is(Entity e,int value){return e.getPersistentData().getInt(KEY)==value;}
    private static final net.minecraft.resources.ResourceLocation GIANT=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("goety_storm","wither_storm_skull");
    public static int stormStyle(Entity e){
        if(e instanceof EnhancedWitherSkull && e.getPersistentData().getBoolean("goety_storm:side_skull"))return 8;
        return e!=null && GIANT.equals(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(e.getType()))?7:0;
    }
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking event) {
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        var entity=event.getTarget();
        if(entity instanceof Projectile && (entity.getPersistentData().getBoolean("GoetySupremeNovaIce") || entity.getPersistentData().getBoolean("GoetySupremeSoulCharged"))) {
            int effect=entity.getPersistentData().getBoolean("GoetySupremeNovaIce")?4:5;
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ShotStyle(entity,effect));
            return;
        }
        if(!(entity instanceof Projectile p))return;
        int style=stormStyle(p);
        if(style!=0){ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ShotStyle(p,style));return;}
        if(p.getClass()==NecroBolt.class && p.getOwner() instanceof AbstractGreenSmith) style=1;
        else if(cn.blockforge.generated.goetysupreme.event.GraveSoulBindingEvents.colossus(p.getOwner()) && p.getOwner().getPersistentData().getBoolean("GoetySupremeGraveSoulBound") && java.util.Set.of("goetyominous:grave_colossus_skull","goetyominous:grave_colossus_soul_bomb").contains(String.valueOf(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(p.getType()))))style=9;
        else if(p instanceof HauntedSkullProjectile && p.getOwner() instanceof GraveGolem g && GraveSoulBoundEnhancements.stages(g)>0)style=2;
        else if(p instanceof ServantWitherSkull && p.getOwner() instanceof NamelessWither)style=3;
        else if(p instanceof EnhancedWitherSkull || p instanceof FurnaceGolemFireball || p instanceof MagmaGolemFireball
                || p instanceof HauntSoulBolt || p instanceof NamelessBeam || p instanceof LightningWormThunderstormEntity
                || p instanceof LightningWormChainLightningEntity || p instanceof ReaperSpinEntity)style=0;
        else return;
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ShotStyle(p,style));
    }
    void write(FriendlyByteBuf b){
        b.writeVarInt(id);b.writeUUID(uuid);b.writeByte(style);
        b.writeDouble(velocity.x).writeDouble(velocity.y).writeDouble(velocity.z);
        b.writeBoolean(power!=null);if(power!=null)b.writeDouble(power.x).writeDouble(power.y).writeDouble(power.z);
    }
    static ShotStyle read(FriendlyByteBuf b){return new ShotStyle(b.readVarInt(),b.readUUID(),b.readUnsignedByte(),
            new net.minecraft.world.phys.Vec3(b.readDouble(),b.readDouble(),b.readDouble()),
            b.readBoolean()?new net.minecraft.world.phys.Vec3(b.readDouble(),b.readDouble(),b.readDouble()):null);}
    void handle(Supplier<NetworkEvent.Context> ctx){
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->Client.accept(this));
        ctx.get().setPacketHandled(true);
    }
    private static final class Client {
        static void accept(ShotStyle p){
            var level=net.minecraft.client.Minecraft.getInstance().level;
            if(level==null)return;
            var e=level.getEntity(p.id);
            if(e!=null && e.getUUID().equals(p.uuid)) {
                e.setDeltaMovement(p.velocity);
                if(p.power!=null && e instanceof net.minecraft.world.entity.projectile.AbstractHurtingProjectile h){
                    h.xPower=p.power.x;h.yPower=p.power.y;h.zPower=p.power.z;
                }
                if(p.style!=0)e.getPersistentData().putInt(KEY,p.style);
                if(p.style==4 || p.style==5 || p.style==7 || p.style==8 || p.style==9)cn.blockforge.generated.goetysupreme.renderer.ClientMissileEffects.special(e,p.style);
            }
        }
    }
}
