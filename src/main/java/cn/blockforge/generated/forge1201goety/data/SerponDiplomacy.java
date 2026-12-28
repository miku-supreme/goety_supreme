package cn.blockforge.generated.goetysupreme.data;

import cn.blockforge.generated.goetysupreme.item.SerponHornItem;
import cn.blockforge.generated.goetysupreme.util.ServantFaction;
import cn.blockforge.generated.goetysupreme.util.SerponMachineSummons;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="goety_supreme")
public final class SerponDiplomacy {
    // 旧版因出生方式漏奖。旧标记只用于补领，不能在首位玩家补领后删除。
    private static final String LEGACY_SKIPPED="goety_supreme:serpon_not_wild";
    private static final String REWARDED="goety_supreme:serpon_trust_rewarded";
    private static boolean wildType(Entity e){
        return SerponEvents.member(e) && "jerotesvillage".equals(ForgeRegistries.ENTITY_TYPES.getKey(e.getType()).getNamespace());
    }
    /** 只参与普通阵营识别，不给玩家凭证效果，不改动原生战斗组的索敌阶段。 */
    public static int attitude(Mob serpon,Entity other){
        if(!(serpon.level() instanceof ServerLevel w) || !(other instanceof LivingEntity unit) || unit==serpon
                || serpon.getPersistentData().hasUUID(SerponRelations.BATTLE))return 0;
        var player=unit instanceof Player p?p:w.getPlayerByUUID(ServantFaction.ownerId(unit));
        if(player==null)return 0;
        if(SerponRelations.trusts(serpon,player))return 1;
        int score=SerponRelations.get(player);
        if(score< -500)return -1;
        if(score>500 && serpon.getLastHurtByMob()!=unit && unit.getLastHurtMob()!=serpon)return 1;
        return 0;
    }
    private static final class EnemyGoal extends NearestAttackableTargetGoal<Player>{
        EnemyGoal(Mob mob){super(mob,Player.class,true,p->attitude(mob,p)<0);}
        @Override public boolean canContinueToUse(){return attitude(mob,mob.getTarget())<0 && super.canContinueToUse();}
    }
    @SubscribeEvent public static void join(EntityJoinLevelEvent e){
        if(e.getLevel() instanceof ServerLevel && e.getEntity() instanceof Mob m && wildType(m)
                && m.targetSelector.getAvailableGoals().stream().noneMatch(g->g.getGoal() instanceof EnemyGoal))
            m.targetSelector.addGoal(2,new EnemyGoal(m));
    }
    @SubscribeEvent public static void target(LivingChangeTargetEvent e){
        if(!(e.getEntity() instanceof Mob m) || !(e.getNewTarget() instanceof Mob || e.getNewTarget() instanceof Player))return;
        if(wildType(m) && attitude(m,e.getNewTarget())>0 || e.getNewTarget() instanceof Mob s && wildType(s) && attitude(s,m)>0)
            e.setCanceled(true);
    }
    @SubscribeEvent public static void protect(LivingAttackEvent e){
        if(!(e.getEntity() instanceof Mob victim) || !(e.getSource().getEntity() instanceof Mob source)
                || victim.getTarget()==source || source.getTarget()==victim)return;
        if(wildType(victim)&&attitude(victim,source)>0 || wildType(source)&&attitude(source,victim)>0)e.setCanceled(true);
    }
    private static boolean claimTrustReward(Mob mob,Player player,boolean fresh){
        if(!wildType(mob) || mob instanceof OwnableEntity pet && pet.getOwnerUUID()!=null
                || mob instanceof com.Polarice3.Goety.api.entities.IOwned owned && owned.getOwnerId()!=null)return false;
        var data=mob.getPersistentData();
        if(data.hasUUID(SerponRelations.BATTLE))return false;
        var paid=data.getCompound(REWARDED);
        String id=player.getStringUUID();
        if(paid.getBoolean(id))return false;
        // 原版 74 已信服且未被出生来源过滤的个体当时已经给过分，不重复发放。
        if(!fresh && !data.getBoolean(LEGACY_SKIPPED))return false;
        paid.putBoolean(id,true);
        data.put(REWARDED,paid);
        return true;
    }
    @SubscribeEvent(priority=EventPriority.HIGH) public static void offer(PlayerInteractEvent.EntityInteract e){
        var id=ForgeRegistries.ITEMS.getKey(e.getItemStack().getItem());
        if(id==null || !id.toString().equals("jerotesvillage:serpon_credential") || !(e.getTarget() instanceof Mob m)
                || !SerponEvents.member(m) || !m.isAlive() || e.getEntity().isSpectator())return;
        Player p=e.getEntity();
        // 蛇执尚在组织波次时优先走 J 村原生跳波交互。
        if(wildType(m) && "jerotesvillage:serpon_combat_executer".equals(m.getEncodeId())){
            try{if(Boolean.FALSE.equals(m.getClass().getMethod("isTrueCome").invoke(m)))return;}
            catch(ReflectiveOperationException absent){return;}
        }
        if(p.getCooldowns().isOnCooldown(e.getItemStack().getItem()))return;
        if(!p.level().isClientSide){
            if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(m)||!SerponHornItem.prepareOne(m))return;
            boolean fresh=SerponRelations.trust(m,p);
            if(claimTrustReward(m,p,fresh))SerponRelations.add(p,5);
            if(m.getTarget()==p)m.setTarget(null);
            p.getCooldowns().addCooldown(e.getItemStack().getItem(),480);
            p.displayClientMessage(Component.translatable("message.goety_supreme.serpon_trust",m.getDisplayName()),true);
        }
        e.setCancellationResult(InteractionResult.sidedSuccess(p.level().isClientSide));e.setCanceled(true);
    }
    private static void penalty(Mob victim,Player player,int amount){
        if(SerponRelations.firstBattle(player,victim))return;
        if(victim.getPersistentData().hasUUID(SerponRelations.BATTLE) && SerponMachineSummons.hasSerponCredential(player))amount/=2;
        SerponRelations.add(player,-amount);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void hurt(LivingDamageEvent e){
        if(e.getAmount()>0 && e.getSource().getEntity() instanceof ServerPlayer p && e.getEntity() instanceof Mob victim
                && SerponEvents.member(victim) && victim.getTarget()==null && !SerponRelations.trusts(victim,p))penalty(victim,p,2);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){
        if(e.getSource().getEntity() instanceof ServerPlayer p && e.getEntity() instanceof Mob victim && SerponEvents.member(victim))penalty(victim,p,10);
    }
}
