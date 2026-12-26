package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.entity.BattleTrace;
import cn.blockforge.generated.goetysupreme.ai.*;
import cn.blockforge.generated.goetysupreme.item.HellfireSaberItem;
import cn.blockforge.generated.goetysupreme.compat.ServantTeleportHelper;
import com.Polarice3.Goety.api.items.IPersist;
import com.Polarice3.Goety.common.items.equipment.*;
import com.Polarice3.Goety.common.events.TimedEvents;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.config.ItemConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;

/** 攻击由仆从本体发起；不模拟客户端，不借主人背包和冷却。 */
public final class PlayerMobSkillUse {
    public interface Wave {
        double reach(PlayerMobServant mob,ItemStack weapon);
        boolean fire(PlayerMobServant mob,LivingEntity target,Vec3 direction);
    }
    private static final java.util.Map<Class<?>,Wave> adapters=new java.util.concurrent.ConcurrentHashMap<>();
    public static void register(Class<? extends Item> type,Wave bridge){adapters.put(type,bridge);}
    private static final ClassValue<Boolean> hitHooks=new ClassValue<>(){
        @Override protected Boolean computeValue(Class<?> type){
            try{
                for(Class<?> c=type;c!=null && !c.getName().startsWith("net.minecraft.");c=c.getSuperclass())
                for(var m:c.getDeclaredMethods())if((m.getName().equals("hurtEnemy") || m.getName().equals("m_7579_"))
                        && java.util.Arrays.equals(m.getParameterTypes(),new Class<?>[]{ItemStack.class,LivingEntity.class,LivingEntity.class}))return true;
            }catch(LinkageError ignored){}
            return false;
        }
    };
    private final PlayerMobServant mob;
    private long action=-1,nextWave,chargeUntil,recheck;
    private int lastTurn;
    public boolean saberPose(){return lastTurn==mob.tickCount && lastTurn>0;}
    PlayerMobSkillUse(PlayerMobServant mob){this.mob=mob;}
    public boolean useHitHook(ItemStack item){
        Item tool=item.getItem();
        return tool instanceof HellfireSaberItem || tool instanceof DeathScytheItem || tool instanceof BladeOfEnderItem
                || !tool.getClass().getName().startsWith("net.minecraft.") && PlayerMobServant.isMeleeWeapon(item) && hitHooks.get(tool.getClass());
    }
    public boolean active(){return mob.level().getGameTime()<chargeUntil || action==mob.level().getGameTime()
            || HellfireSaberItem.busy(mob,mob.getMainHandItem());}
    private boolean intact(ItemStack item){return !(item.getItem() instanceof IPersist p && p.isBroken(item));}
    private boolean bladeReady(){return mob.level().getGameTime()>=mob.getPersistentData().getLong("SupremeBladeReady");}
    public double range(ItemStack weapon){
        var item=weapon.getItem();if(weapon.isEmpty() || !intact(weapon))return 0;
        if(item instanceof BladeOfEnderItem)return bladeReady()?10*(.5+weapon.getEnchantmentLevel(com.Polarice3.Goety.common.enchantments.ModEnchantments.VELOCITY.get())/3F):0;
        if(item instanceof HellfireSaberItem)return HellfireSaberItem.availableRange(mob,weapon);
        if(item instanceof DeathScytheItem)return 20;
        var adapter=adapters.get(item.getClass());return adapter==null?0:adapter.reach(mob,weapon);
    }
    private boolean wave(LivingEntity target){
        var weapon=mob.getMainHandItem();long now=mob.level().getGameTime();double reach=range(weapon);
        if(now<nextWave || reach<=0 || PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target)>reach*reach || !mob.hasLineOfSight(target)){
            if(BattleTrace.enabled(mob))BattleTrace.wave(mob,now<nextWave?"冷却":reach<=0?"无射程":PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target)>reach*reach?"碰撞箱超距":"遮挡",reach,target);return false;}
        Vec3 aim=target.getBoundingBox().getCenter().subtract(mob.getEyePosition()).normalize();
        var adapter=adapters.get(weapon.getItem().getClass());
        if(!(adapter!=null?adapter.fire(mob,target,aim):mob.tryWeaponSlash(target,aim))){if(BattleTrace.enabled(mob))BattleTrace.wave(mob,"武器拒绝",reach,target);return false;}
        if(BattleTrace.enabled(mob))BattleTrace.wave(mob,"释放",reach,target);
        if(weapon.getItem() instanceof HellfireSaberItem)lastTurn=mob.tickCount;
        nextWave=now+MeleeTiming.interval(mob.getAttributeValue(Attributes.ATTACK_SPEED));
        mob.getPersistentData().putLong("SupremeWaveReady",nextWave);return true;
    }
    void onStrike(LivingEntity target){
        if(active() || mob.level().getGameTime()<nextWave || range(mob.getMainHandItem())<=0)return;
        if(mob.getMainHandItem().getItem() instanceof HellfireSaberItem && !PlayerMobBattlefield.leader(target)
                && target.getHealth()<=mob.getAttributeValue(Attributes.ATTACK_DAMAGE) && mob.nearbyAttackers(16).size()<2)return;
        wave(bestLine(target,range(mob.getMainHandItem())));
    }
    private boolean safe(Vec3 delta){
        return mob.getNavigation() instanceof PlayerMobHazards nav && nav.safeStep(delta)
                && mob.isWithinRestriction(net.minecraft.core.BlockPos.containing(mob.position().add(delta)));
    }
    private boolean ender(LivingEntity target,boolean charge){
        var weapon=mob.getMainHandItem();
        if(!(weapon.getItem() instanceof BladeOfEnderItem) || !bladeReady() || !intact(weapon) || mob.isUsingItem() && (charge || !mob.isUsingShield()) || mob.isCastingWand()
                || active() || mob.isStaying() || mob.isPassenger() || !mob.onGround() || !mob.hasLineOfSight(target) || !(mob.level() instanceof ServerLevel server))return false;
        Vec3 face=target.position().subtract(mob.position()).multiply(1,0,1).normalize();
        if(face.lengthSqr()==0)return false;
        float angle=(float)Math.toDegrees(Math.atan2(-face.x,face.z));
        double r=net.minecraft.util.Mth.clamp(Math.pow(mob.distanceToSqr(face),2),0,10);
        Vec3 move=charge?face.scale(.9F*r):mob.getDeltaMovement().multiply(1,0,1).add(face.scale(-2.5F));
        if(!safe(move) || charge && mob.position().add(move).distanceToSqr(target.position())>=mob.distanceToSqr(target))return false;
        var off=mob.getOffhandItem();int slot=-1;
        boolean external=mob.wasExternalEquipment(EquipmentSlot.OFFHAND);
        if(off.canPerformAction(net.minecraftforge.common.ToolActions.SHIELD_BLOCK)){
            if(mob.tactics.guardingShot() || mob.potions.busy() || charge && mob.isBlocking())return false;
            slot=mob.storage.findStorageIndex(ItemStack::isEmpty);if(slot<0)return false;
            if(mob.isUsingShield())mob.stopShieldGuard();
            mob.setItemSlot(EquipmentSlot.OFFHAND,ItemStack.EMPTY);mob.getServantStorage().setItem(slot,off);
        }else if(off.getItem() instanceof com.Polarice3.Goety.api.items.magic.IWand)return false;
        try{
            mob.setCombatChaseSprint(charge);if(charge && !mob.isSprinting())return false;
            mob.setYRot(angle);mob.setYHeadRot(angle);
            if(charge){
                mob.push(move.x,0,move.z);mob.playSound(ModSounds.VHOE_CHARGE.get(),3F,mob.getVoicePitch());
                TimedEvents.submitTask("goety:boe_charge",new BladeOfEnderItem.ChargeTask(mob.getUUID(),server,ItemConfig.BladeOfEnderDamage.get().floatValue()));
                chargeUntil=server.getGameTime()+9;
            }else{
                mob.setDeltaMovement(move.x,.4F,move.z);mob.playSound(SoundEvents.PLAYER_ATTACK_CRIT,2F,1F);
            }
            mob.hurtMarked=true;mob.swing(InteractionHand.MAIN_HAND);action=server.getGameTime();
            mob.getPersistentData().putLong("SupremeBladeReady",action+(charge?100:20));return true;
        }finally{
            if(slot>=0 && mob.getOffhandItem().isEmpty() && mob.getServantStorage().getItem(slot)==off){
                mob.getServantStorage().setItem(slot,ItemStack.EMPTY);mob.setItemSlot(EquipmentSlot.OFFHAND,off);
                if(external)mob.markExternalEquipment(EquipmentSlot.OFFHAND);
            }
        }
    }
    boolean backstep(LivingEntity target,Vec3 away){return target!=null && mob.position().subtract(target.position()).dot(away)>0 && ender(target,false);}
    void tick(){
        if(nextWave==0)nextWave=mob.getPersistentData().getLong("SupremeWaveReady");
        var stack=mob.getMainHandItem();var target=mob.getTarget();
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"军刀计时",nextWave-mob.level().getGameTime(),recheck-mob.level().getGameTime(),chargeUntil-mob.level().getGameTime(),lastTurn,mob.tickCount);
        if(stack.getItem() instanceof HellfireSaberItem && mob.isAlive()){
            HellfireSaberItem.tickHeld(stack,mob.level(),mob);
            if(HellfireSaberItem.parried(mob,stack)){
                if(target!=null && target.isAlive() && !mob.recoveryActive() && !mob.tactics.kiting() && mob.nearbyAttackers(3.5).size()<=1
                        && mob.getLookAngle().dot(target.position().subtract(mob.position()))>0 && safe(mob.getLookAngle().multiply(1,0,1).normalize().scale(6*.55D)))
                    HellfireSaberItem.counterDash(mob,stack);
                else HellfireSaberItem.counterBlaze(mob,stack);
                action=mob.level().getGameTime();{if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","军刀反击");return;}
            }
        }
        if(target==null || !target.isAlive() || !mob.isEffectiveAi() || active() || mob.isUsingItem() && !mob.isUsingShield() || mob.isCastingWand() || mob.eatingBite || mob.recoveryActive()
                || mob.tactics.profile().caster() || mob.potions.busy() || mob.healInterlude || mob.weakeningInterlude
                || mob.tactics.retreating() || mob.isTrappedInHazard() || mob.meleeTiming.waiting() || mob.dangerLevel()>=2 || !mob.isValidCombatTargetForGoal(target)){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","无目标或施法治疗危险状态");return;}
        if(stack.getItem() instanceof HellfireSaberItem && target instanceof Mob enemy && enemy.getTarget()==mob && enemy.swinging
                && enemy.isWithinMeleeAttackRange(mob) && !mob.tactics.kiting() && HellfireSaberItem.canGuard(mob,stack)){
            if(mob.isUsingShield() && (mob.tactics.guardingShot() || mob.isBlocking())){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","飞弹防御");return;}
            mob.stopShieldGuard();HellfireSaberItem.beginGuard(mob.level(),mob,InteractionHand.MAIN_HAND);{if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","军刀招架");return;}
        }
        if(mob.isUsingItem() && !(mob.isUsingShield() && stack.getItem() instanceof HellfireSaberItem && !mob.braceForHit(target))){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","使用物品占用");return;}
        long now=mob.level().getGameTime();
        if(now<nextWave || now<recheck || range(stack)<=0 || mob.meleeTiming.remaining(now,MeleeTiming.interval(mob.getAttributeValue(Attributes.ATTACK_SPEED)))>0){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","技能或普攻冷却/无射程");return;}
        double gap=PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target);
        if(stack.getItem() instanceof BladeOfEnderItem && mob.dangerLevel()>0 && target instanceof Mob enemy
                && enemy.getTarget()==mob && enemy.isWithinMeleeAttackRange(mob) && enemy.swinging && ender(target,false)){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","末影后撤");return;}
        if(gap<=mob.meleeAttackReachSqr() && PlayerMobAttackValue.protection(target)==0){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","优先近战");return;}
        if(stack.getItem() instanceof BladeOfEnderItem && mob.isSprinting() && !mob.tactics.kiting() && Math.sqrt(gap)>range(stack)
                && Math.sqrt(gap)<=.9F*10 && target instanceof Mob foe && foe.getTarget()!=null && foe.getTarget()!=mob && ender(target,true)){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","末影突进");return;}
        if(mob.tactics.kiting() && (!mob.isSprinting() || mob.getNavigation().isDone() || mob.dangerLevel()>0)){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","牵制未冲刺/无路径/受压");return;}
        if(mob.getNavigation() instanceof PlayerMobHazards nav && nav.escapingFire()){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","火阵撤离");return;}
        if(mob.tactics.onCircuit() && mob.tactics.pursuingBoss()!=null)target=mob.tactics.pursuingBoss();
        if(PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target)>range(stack)*range(stack)){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","碰撞箱超距");return;}
        if(stack.getItem() instanceof HellfireSaberItem && !PlayerMobBattlefield.leader(target)
                && target.getHealth()<=mob.getAttributeValue(Attributes.ATTACK_DAMAGE) && mob.nearbyAttackers(16).size()<2){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","弱敌保留");return;}
        if(!mob.hasLineOfSight(target)){recheck=now+PlayerMobMeleeAttackGoal.CAN_USE_CHECK_INTERVAL;{if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","视线遮挡");return;}}
        target=bestLine(target,range(stack));
        if(PlayerMobAttackValue.protection(target)>0 && target==mob.getTarget() && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,target)<=mob.meleeAttackReachSqr()){if(BattleTrace.enabled(mob))BattleTrace.note(mob,"主动技能分支","受击保护");return;}
        if(wave(target)){
            mob.getLookControl().setLookAt(target,30,30);mob.swing(InteractionHand.MAIN_HAND);mob.meleeTiming.swing(now,false);action=now;
        }
    }
    private LivingEntity bestLine(LivingEntity primary,double reach){
        if(mob.getPriorityTarget()!=null || !(mob.level() instanceof ServerLevel level) || !(primary instanceof Mob))return primary;
        Vec3 start=mob.getEyePosition();
        var enemies=PlayerMobBattlefield.around(level,primary,16).stream().filter(e->e!=mob && e.isAlive() && mob.isValidCombatTargetForGoal(e)
                && PlayerMobMeleeAttackGoal.gapDistanceSqr(mob,e)<=reach*reach && (e==primary || e.getTarget()!=null && (e.getTarget()==mob.getTrueOwner()
                || PlayerMobSquadTactics.sameOwner(mob,e.getTarget()))) && mob.hasLineOfSight(e)).toList();
        if(enemies.size()<2)return primary;
        LivingEntity chosen=primary;int best=0;
        // 限制密集战场中的方向候选数；仍对完整的目标集合计算覆盖。
        var directions=enemies.stream().sorted(java.util.Comparator.comparingDouble(e->mob.distanceToSqr(e))).limit(16).collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
        if(primary instanceof Mob boss && !directions.contains(boss))directions.add(boss);
        for(var e:directions){
            Vec3 end=start.add(e.getBoundingBox().getCenter().subtract(start).normalize().scale(reach));
            if(mob.tactics.striker() && primary.getBoundingBox().clip(start,end).isEmpty())continue;
            int hits=0;
            for(var victim:enemies)if(PlayerMobAttackValue.protection(victim)==0 && victim.getBoundingBox().inflate(.5).clip(start,end).isPresent())hits++;
            if(hits>best || hits==best && e==primary){best=hits;chosen=e;}
        }
        return chosen;
    }
}
