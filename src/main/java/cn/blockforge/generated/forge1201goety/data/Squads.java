package cn.blockforge.generated.goetysupreme.data;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="goety_supreme")
public final class Squads {
    private static final String TEAM="SupremeCaptainTeam", MEMBER="SupremeSquadMember";
    private Squads(){}
    public static void clearAssignment(Mob mob){mob.getPersistentData().remove(MEMBER);}
    public static void disband(ServerLevel level,Player player,PlayerMobServant captain){
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(captain))return;
        var book=SquadBook.get(level);var team=book.leading(captain.getUUID());
        if(team==null || !team.owner.equals(player.getUUID()) || captain.getTrueOwner()!=player)return;
        book.disband(captain.getUUID());captain.getPersistentData().remove(TEAM);
        var flag=captain.commandBannerSlot().removeItem(0,1);
        if(!flag.isEmpty())player.getInventory().placeItemBackInInventory(flag);
    }

    public static void promote(PlayerMobServant captain){
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(captain))return;
        if(!(captain.level() instanceof ServerLevel level) || captain.getOwnerId()==null || captain.commandBanner().isEmpty())return;
        var team=SquadBook.get(level).promote(captain.getOwnerId(),captain.getUUID(),captain.getDisplayName().getString());
        captain.getPersistentData().putUUID(TEAM,team.id);
        captain.getPersistentData().remove(MEMBER);
    }
    public static boolean canRestore(ServerLevel level,Player player,PlayerMobServant revived){
        var book=SquadBook.get(level);var data=revived.getPersistentData();
        var team=book.leading(revived.getUUID());
        if(team!=null)return team.owner.equals(player.getUUID()) && data.hasUUID(TEAM) && team.id.equals(data.getUUID(TEAM));
        data.remove(TEAM);
        team=book.assigned(revived.getUUID());
        return team==null || team.owner.equals(player.getUUID()) && data.hasUUID(MEMBER) && team.id.equals(data.getUUID(MEMBER));
    }
    public static void order(IServant unit,LivingEntity target){
        if(assign(unit,target))return;
        if(!(target instanceof cn.blockforge.generated.goetysupreme.entity.PrisonGuard guard)
                || !(unit instanceof RaiderServant raider) || !guard.isLeader()){
            unit.setCommandPosEntityOrder(target);
            return;
        }
        // Goety 会把队长的主人同步给队员，因此不能让不同主人的队伍互相接管。
        if(!(guard.level() instanceof ServerLevel) || guard.level()!=raider.level() || guard==raider
                || !guard.isAlive() || !raider.isAlive() || guard.getOwnerId()==null
                || !guard.getOwnerId().equals(raider.getOwnerId()))return;
        unit.setCommandPosEntityOrder(guard);
        if(!guard.getUUID().equals(raider.getLeaderId()))return;
        // 原生 setFollowing 不清定点命令；该命令会阻止 RaiderServant 的跟随目标启动。
        clearPreviousOrders(unit);
    }
    private static void clearPreviousOrders(IServant unit){
        if(unit.isCommanded()){unit.setCommandPosEntity(null);unit.setCommandPos(null,true);unit.setCommandTick(0);}
        if(unit.isPatrolling())unit.clearPatrol();
    }
    public static boolean assign(IServant unit,LivingEntity target){
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(target) || unit instanceof Mob m && cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(m))return true;
        if(!(target instanceof PlayerMobServant captain) || captain.commandBanner().isEmpty() || !(unit instanceof Mob mob))return false;
        if(unit.getOwnerId()==null || !unit.getOwnerId().equals(captain.getOwnerId()))return false;
        if(!(mob.level() instanceof ServerLevel level))return true;
        if(!(unit.getTrueOwner() instanceof Player player))return true;
        var book=SquadBook.get(level);
        var type=net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if(captain.level()!=level || captain.getTrueOwner()!=player || !captain.isAlive() || !mob.isAlive() || mob==captain
                || type!=null && type.getNamespace().equals("goety_supreme") && (type.getPath().equals("serpon_crossbow_turret_servant") || type.getPath().equals("serpon_chariot_servant"))
                || !unit.canBeCommanded() || !unit.canUpdateMove() || !unit.canFollow() || unit.isHostile()
                || mob instanceof PlayerMobServant other && !other.commandBanner().isEmpty()
                || mob instanceof RaiderServant raider && (raider.isLeader() || !raider.canBeFollower() || raider.getLeaderId()!=null)
                || book.leading(mob.getUUID())!=null && book.leading(mob.getUUID()).size()>0){
            player.displayClientMessage(Component.translatable("squad.goety_supreme.denied",mob.getDisplayName()),true);return true;
        }
        promote(captain);
        if(book.leading(mob.getUUID())!=null){book.disband(mob.getUUID());mob.getPersistentData().remove(TEAM);}
        if(!book.join(player.getUUID(),captain.getUUID(),mob.getUUID()))return true;
        mob.getPersistentData().putUUID(MEMBER,book.assigned(mob.getUUID()).id);
        clearPreviousOrders(unit);
        unit.setFollowing();
        if(mob.getTarget()==null)mob.getNavigation().stop();
        player.displayClientMessage(Component.translatable("squad.goety_supreme.join",mob.getDisplayName(),captain.getDisplayName()),true);
        return true;
    }
    public static boolean leave(IServant unit,Player player){
        if(unit instanceof Mob m && cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(m))return true;
        if(!(unit instanceof Mob mob) || !mob.getPersistentData().hasUUID(MEMBER) || unit.getTrueOwner()!=player)return false;
        if(!(mob.level() instanceof ServerLevel level))return false;
        mob.getPersistentData().remove(MEMBER);
        if(!SquadBook.get(level).leave(mob.getUUID()))return false;
        if(mob.getTarget()==null)mob.getNavigation().stop();
        player.displayClientMessage(Component.translatable("squad.goety_supreme.leave",mob.getDisplayName()),true);
        return true;
    }
    public static PlayerMobServant leader(Mob mob){
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(mob))return null;
        if(!(mob.level() instanceof ServerLevel level) || !(mob instanceof IServant unit) || !mob.getPersistentData().hasUUID(MEMBER))return null;
        var book=SquadBook.get(level);var team=book.assigned(mob.getUUID());
        if(team==null || !team.id.equals(mob.getPersistentData().getUUID(MEMBER)) || !team.owner.equals(unit.getOwnerId()))return null;
        if(!(level.getEntity(team.captain) instanceof PlayerMobServant captain) || captain==mob || !captain.isAlive() || captain.commandBanner().isEmpty()
                || !captain.getPersistentData().hasUUID(TEAM) || !team.id.equals(captain.getPersistentData().getUUID(TEAM))
                || !team.owner.equals(captain.getOwnerId()) || captain.isHostile() || unit.isHostile()
                || !(unit.getTrueOwner() instanceof Player player) || captain.getTrueOwner()!=player)return null;
        if(mob instanceof RaiderServant raider && (raider.isLeader() || raider.getLeaderId()!=null || raider.isWoundedOrCrippled()))return null;
        return captain;
    }
    public static LivingEntity follow(Mob mob,LivingEntity original){
        var captain=leader(mob);return captain==null?original:captain;
    }
    private static boolean valid(Mob mob,LivingEntity enemy){
        return enemy!=null && enemy.isAlive() && enemy.level()==mob.level() && !enemy.isSpectator() && enemy!=mob
                && !mob.isAlliedTo(enemy) && !MobUtil.areAllies(mob,enemy) && mob.canAttack(enemy);
    }
    @SubscribeEvent public static void tick(LivingEvent.LivingTickEvent event){
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(event.getEntity()))return;
        if(!(event.getEntity() instanceof Mob mob) || !(mob instanceof IServant unit) || !(mob.level() instanceof ServerLevel level) || !mob.isAlive())return;
        var data=mob.getPersistentData();
        if(mob instanceof PlayerMobServant captain && !captain.commandBanner().isEmpty()){
            var leading=SquadBook.get(level).leading(mob.getUUID());
            if(leading==null || !leading.owner.equals(unit.getOwnerId()) || !data.hasUUID(TEAM))promote(captain);
        }
        if(!data.hasUUID(MEMBER))return;
        var book=SquadBook.get(level);var team=book.assigned(mob.getUUID());
        if(team==null || !team.id.equals(data.getUUID(MEMBER))){data.remove(MEMBER);return;}
        if(unit.getOwnerId()!=null && !team.owner.equals(unit.getOwnerId()) || mob instanceof RaiderServant r && (r.isLeader() || r.getLeaderId()!=null)){
            book.leave(mob.getUUID());data.remove(MEMBER);return;
        }
        if(mob.isNoAi() || mob.getTarget()!=null || unit.getPriorityTarget()!=null || unit.isCommanded() || !unit.isFollowing() || unit.isPatrolling())return;
        var leader=leader(mob);if(leader==null)return;
        LivingEntity enemy=leader.getPriorityTarget();
        if(!valid(mob,enemy))enemy=leader.getLastHurtByMob();
        if(!valid(mob,enemy))enemy=leader.getTarget();
        if(valid(mob,enemy) && enemy!=leader && enemy!=unit.getTrueOwner())mob.setTarget(enemy);
    }
    @SubscribeEvent public static void removed(EntityLeaveLevelEvent event){
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(event.getEntity()))return;
        if(!(event.getEntity() instanceof Mob mob) || !(mob instanceof IServant) || !(event.getLevel() instanceof ServerLevel level))return;
        var reason=mob.getRemovalReason();if(reason==null || !reason.shouldDestroy())return;
        if(reason==Entity.RemovalReason.KILLED && mob instanceof PlayerMobServant playerMob && playerMob.hasArcaneScroll())return;
        var data=mob.getPersistentData();
        if(data.hasUUID(MEMBER))SquadBook.get(level).leave(mob.getUUID());
        if(data.hasUUID(TEAM))SquadBook.get(level).disband(mob.getUUID());
    }
}
