package cn.blockforge.generated.goetysupreme.compat;

import cn.blockforge.generated.goetysupreme.data.*;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.api.entities.ally.IServant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

/** 由 Jade 插件加载器发现，不从主模组引用 Jade。 */
@WailaPlugin
public final class SquadJade implements IWailaPlugin {
    private static final ResourceLocation KEY=ResourceLocation.fromNamespaceAndPath("goety_supreme","squad");
    @Override public void register(IWailaCommonRegistration registration){
        registration.registerEntityDataProvider(new IServerDataProvider<EntityAccessor>(){
            @Override public ResourceLocation getUid(){return KEY;}
            @Override public void appendServerData(CompoundTag tag,EntityAccessor accessor){
                if(!(accessor.getEntity() instanceof Mob mob) || !(mob instanceof IServant unit) || !(mob.level() instanceof ServerLevel level) || unit.isHostile())return;
                var book=SquadBook.get(level);var team=book.leading(mob.getUUID());
                if(team!=null && mob instanceof PlayerMobServant captain && team.owner.equals(unit.getOwnerId())){
                    tag.putInt("SupremeMembers",team.size());tag.putBoolean("SupremeActive",!captain.commandBanner().isEmpty());
                }else if((team=book.assigned(mob.getUUID()))!=null && team.owner.equals(unit.getOwnerId()) && unit.getTrueOwner()!=null){
                    var leader=Squads.leader(mob);tag.putString("SupremeLeader",leader==null?team.name:leader.getDisplayName().getString());tag.putBoolean("SupremeActive",leader!=null);
                }
            }
        },Mob.class);
    }
    @Override public void registerClient(IWailaClientRegistration registration){
        registration.registerEntityComponent(new IEntityComponentProvider(){
            @Override public ResourceLocation getUid(){return KEY;}
            @Override public void appendTooltip(ITooltip tooltip,EntityAccessor accessor,IPluginConfig config){
                var tag=accessor.getServerData();boolean active=tag.getBoolean("SupremeActive");
                if(tag.contains("SupremeMembers"))tooltip.add(Component.translatable("squad.goety_supreme."+(active?"captain":"paused"),tag.getInt("SupremeMembers")));
                else if(tag.contains("SupremeLeader"))tooltip.add(Component.translatable("squad.goety_supreme."+(active?"member":"wait"),tag.getString("SupremeLeader")));
            }
        },Mob.class);
    }
}
