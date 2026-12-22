package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.item.SoarWingSoulItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.UUID;

/** 仅显示追踪中的魂，实际物品由玩家存档保管，区块卸载不会复制或吞掉原魂。 */
public final class SoarSoulFlight extends Entity implements ItemSupplier {
    private UUID playerId,hostId;
    public SoarSoulFlight(EntityType<? extends SoarSoulFlight> type,Level level){super(type,level);noPhysics=true;}
    public void launch(LivingEntity player,LivingEntity host){
        playerId=player.getUUID();hostId=host.getUUID();setPos(player.getEyePosition());
    }
    @Override public ItemStack getItem(){return new ItemStack(GeneratedMod.SOAR_WING_SOUL.get());}
    @Override protected void defineSynchedData(){}
    @Override protected void readAdditionalSaveData(CompoundTag tag){}
    @Override protected void addAdditionalSaveData(CompoundTag tag){}
    @Override public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getAddEntityPacket(){
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }
    @Override public void tick(){
        super.tick();
        if(!(level() instanceof ServerLevel world)){
            var v=getDeltaMovement();
            setPos(position().add(v));
            level().addParticle(ParticleTypes.SOUL,getX()-v.x*.25+random.nextDouble()*.6-.3,
                    getY()-v.y*.25,getZ()-v.z*.25+random.nextDouble()*.6-.3,v.x,v.y,v.z);
            return;
        }
        var player=world.getServer().getPlayerList().getPlayer(playerId);
        if(player==null || !SoarWingSoulItem.inFlight(player,getUUID())){discard();return;}
        var host=world.getEntity(hostId);
        if(!player.isAlive()){discard();return;}
        if(!(host instanceof LivingEntity living) || !SoarWingSoulItem.validHost(player,living)){
            SoarWingSoulItem.refund(player);discard();return;
        }
        // 沿用 Goety FlyingItem 追踪段的速度、接触范围，不对载体做远距离瞬移。
        var motion=living.getEyePosition().subtract(position()).scale(.1D);
        setDeltaMovement(motion);setPos(position().add(motion));
        if(living.getBoundingBox().inflate(1).intersects(getBoundingBox())){
            SoarWingSoulItem.arrive(player,living);discard();
        }
    }
}
