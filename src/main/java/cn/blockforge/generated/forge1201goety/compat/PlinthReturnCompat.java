package cn.blockforge.generated.goetysupreme.compat;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import com.Polarice3.Goety.api.entities.ally.IServant;
import net.minecraftforge.event.TickEvent;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Collections;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** 在上游加入世界事件后整理返座目标。旧版 Goety 没有底座，不能静态链接其类。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class PlinthReturnCompat {
    private PlinthReturnCompat() {}
    private static final String GOAL="com.Polarice3.Goety.common.entities.ai.PlinthReturnGoal";
    private static final class Api {
        static final java.lang.reflect.Constructor<? extends Goal> constructor=resolve();
        static java.lang.reflect.Constructor<? extends Goal> resolve(){
            try{return Class.forName(GOAL).asSubclass(Goal.class).getConstructor(Mob.class);}
            catch(ClassNotFoundException absent){return null;}
            catch(ReflectiveOperationException | LinkageError | ClassCastException error){
                com.mojang.logging.LogUtils.getLogger().warn("当前 Goety 的底座寻路接口不可用",error);return null;
            }
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void join(EntityJoinLevelEvent event){
        if(event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob))return;
        var id=ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if(id==null || !GeneratedMod.MOD_ID.equals(id.getNamespace()) || !eligible(id.getPath()) || Api.constructor==null)return;
        if(mob.getPersistentData().contains("Plinth"))guards.add(mob);
        if(mob.getPersistentData().getCompound("Plinth").getBoolean("Resting"))pending.add(mob);
        var selector=mob.goalSelector;
        var existing=selector.getAvailableGoals().stream().filter(g->GOAL.equals(g.getGoal().getClass().getName())).toList();
        try {
            Goal goal=existing.isEmpty()?Api.constructor.newInstance(mob):existing.get(0).getGoal();
            // 原生目标保留守卫、命令、休眠、同维度及唤醒判断，空闲返座优先于普通移动。
            for(var old:existing)selector.removeGoal(old.getGoal());
            selector.addGoal(0,goal);
        }catch(ReflectiveOperationException error){
            com.mojang.logging.LogUtils.getLogger().warn("无法为 {} 注册底座寻路",id,error);
        }
    }
    // 只在主人主动绑定时启动一次。上游对底座过小也返回 SUCCESS，必须再验中心与完整性。
    public static void onBound(Mob mob, net.minecraft.world.entity.player.Player player) {
        if (!(mob.level() instanceof ServerLevel level) || !(mob instanceof IServant servant)
                || servant.getTrueOwner()!=player || !mob.isAlive()) return;
        var id=ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (id==null || !GeneratedMod.MOD_ID.equals(id.getNamespace()) || !eligible(id.getPath())) return;
        if(mob.getPersistentData().contains("Plinth"))guards.add(mob);
        if(mob.getTarget()!=null || mob.isNoAi())return;
        try {
            Class<?> hooks=Class.forName("com.Polarice3.Goety.common.blocks.entities.PlinthHooks");
            var assigned=(net.minecraft.core.GlobalPos)hooks.getMethod("getPlinth",Mob.class).invoke(null,mob);
            if (assigned==null || !assigned.dimension().equals(level.dimension())
                    || !assigned.pos().equals(servant.getBoundPos()) || !level.isLoaded(assigned.pos())
                    || (boolean)hooks.getMethod("stopResting",Mob.class).invoke(null,mob)) return;
            var plate=Class.forName("com.Polarice3.Goety.common.blocks.entities.PlinthBlockEntity");
            var block=level.getBlockEntity(assigned.pos());
            if (!plate.isInstance(block) || !(boolean)hooks.getMethod("footprintComplete",Level.class,BlockPos.class,Mob.class)
                    .invoke(null,level,assigned.pos(),mob)) return;
            UUID occupant=(UUID)plate.getMethod("getOccupant").invoke(block);
            if (occupant!=null && !occupant.equals(mob.getUUID())) return;
            for (var wrapped:mob.goalSelector.getAvailableGoals()) {
                Goal goal=wrapped.getGoal();
                if (!GOAL.equals(goal.getClass().getName())) continue;
                var idle=goal.getClass().getDeclaredField("idleTicks");
                idle.setAccessible(true);
                int delay=hooks.getField("RETURN_DELAY").getInt(null);
                // 重新指定底座会唤醒已休眠的傀儡；该次指令不应被旧底座的唤醒冷却挡住。
                mob.getPersistentData().getCompound("Plinth").remove("WokeAt");
                if (!wrapped.isRunning()) idle.setInt(goal,delay-1);
                // 当刻调用原生寻路；下一次选择器检查仍由原生 canUse 接管移动互斥和中断。
                goal.start();
                return;
            }
        } catch (ReflectiveOperationException | LinkageError error) {
            com.mojang.logging.LogUtils.getLogger().warn("底座即时返座接口不可用，保留原生延迟",error);
        }
    }

    // 底座本身只在休眠时选敌。唤醒后若自定义目标选择器清掉目标，仍在警戒区内的敌人需要再次交给原生 wake。
    private static final Set<Mob> guards=Collections.newSetFromMap(new WeakHashMap<>());
    public static void onRest(Mob mob){
        if(mob.level().isClientSide)return;
        var id=ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if(id!=null && GeneratedMod.MOD_ID.equals(id.getNamespace()) && eligible(id.getPath()))guards.add(mob);
    }
    private static final class Watch {
        final Class<?> plate=Class.forName("com.Polarice3.Goety.common.blocks.entities.PlinthBlockEntity");
        final Class<?> hooks=Class.forName("com.Polarice3.Goety.common.blocks.entities.PlinthHooks");
        final java.lang.reflect.Method enemy=hooks.getDeclaredMethod("findEnemy",ServerLevel.class,plate,Mob.class);
        final java.lang.reflect.Method wake=hooks.getMethod("wake",Mob.class,net.minecraft.world.entity.LivingEntity.class);
        final java.lang.reflect.Method stop=hooks.getMethod("stopResting",Mob.class);
        final java.lang.reflect.Method occupant=plate.getMethod("getOccupant");
        final java.lang.reflect.Method center=hooks.getMethod("isOverCenter",Mob.class,plate);
        final java.lang.reflect.Method bind=plate.getMethod("setOccupant",UUID.class);
        Watch() throws ReflectiveOperationException {enemy.setAccessible(true);}
    }
    private static Watch watcher;
    private static boolean unsupported;
    @SubscribeEvent public static void guard(TickEvent.LevelTickEvent event){
        if(event.phase!=TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || guards.isEmpty()
                || unsupported || level.getGameTime()%10!=0)return; // PlinthBlockEntity.tick
        try {
            if(watcher==null)watcher=new Watch();
            var api=watcher;
            for(Mob mob:java.util.List.copyOf(guards)){
                var data=mob.getPersistentData().getCompound("Plinth");
                if(!mob.isAlive() || mob.isRemoved() || !data.contains("PlinthPos")){guards.remove(mob);continue;}
                if(mob.level()!=level || !(mob instanceof IServant servant) || servant.getTrueOwner()==null
                        || !level.dimension().location().toString().equals(data.getString("PlinthDim")))continue;
                BlockPos pos=BlockPos.of(data.getLong("PlinthPos"));
                if(!pos.equals(servant.getBoundPos()) || !level.isLoaded(pos) || (boolean)api.stop.invoke(null,mob))continue;
                var block=level.getBlockEntity(pos);if(!api.plate.isInstance(block))continue;
                UUID uuid=(UUID)api.occupant.invoke(block);
                if(uuid!=null && !uuid.equals(mob.getUUID()))continue;
                boolean resting=data.getBoolean("Resting");
                if(resting && uuid==null && (boolean)api.center.invoke(null,mob,block))api.bind.invoke(block,mob.getUUID());
                if(!resting && mob.isNoAi())continue;
                var target=mob.getTarget();
                if(target!=null && (!target.isAlive() || target.isRemoved() || target.level()!=level)){
                    mob.setTarget(null);target=null;
                }
                if(target!=null && !resting)continue;
                var enemy=(net.minecraft.world.entity.LivingEntity)api.enemy.invoke(null,level,block,mob);
                if(enemy!=null){
                    for(var wrapped:mob.goalSelector.getAvailableGoals())
                        if(wrapped.isRunning() && GOAL.equals(wrapped.getGoal().getClass().getName()))wrapped.stop();
                    api.wake.invoke(null,mob,enemy);
                }
            }
        } catch(ReflectiveOperationException | LinkageError error){
            unsupported=true;
            com.mojang.logging.LogUtils.getLogger().warn("底座警戒接口不可用，保留上游原生唤醒",error);
        }
    }

    // 实体加入事件可能早于方块实体就绪；休眠实体自身的 tick 会被上游取消。
    private static final Set<Mob> pending=Collections.newSetFromMap(new WeakHashMap<>());
    @SubscribeEvent public static void reconcile(TickEvent.LevelTickEvent event){
        if(event.phase!=TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || pending.isEmpty())return;
        var it=pending.iterator();
        while(it.hasNext()){
            Mob mob=it.next();
            if(mob.isRemoved() || !mob.isAlive()){it.remove();continue;}
            if(mob.level()!=level)continue;
            var data=mob.getPersistentData().getCompound("Plinth");
            if(!data.getBoolean("Resting") || !data.contains("PlinthPos") || !level.dimension().location().toString().equals(data.getString("PlinthDim"))){it.remove();continue;}
            BlockPos pos=BlockPos.of(data.getLong("PlinthPos"));
            if(!level.isLoaded(pos))continue;
            try {
                Class<?> hooks=Class.forName("com.Polarice3.Goety.common.blocks.entities.PlinthHooks");
                Class<?> plate=Class.forName("com.Polarice3.Goety.common.blocks.entities.PlinthBlockEntity");
                int half=(int)hooks.getMethod("footprint",Mob.class).invoke(null,mob)/2;
                if(!level.hasChunksAt(pos.offset(-half,0,-half),pos.offset(half,0,half)))continue;
                Object block=level.getBlockEntity(pos);
                boolean valid=plate.isInstance(block) && (boolean)hooks.getMethod("footprintComplete",Level.class,BlockPos.class,Mob.class).invoke(null,level,pos,mob);
                UUID occupant=valid?(UUID)plate.getMethod("getOccupant").invoke(block):null;
                boolean centered=valid && (boolean)hooks.getMethod("isOverCenter",Mob.class,plate).invoke(null,mob,block);
                boolean conflict=occupant!=null && !mob.getUUID().equals(occupant);
                if(!valid || conflict || !centered || mob.getTarget()!=null){
                    hooks.getMethod("wake",Mob.class,net.minecraft.world.entity.LivingEntity.class).invoke(null,mob,mob.getTarget());
                    if(!valid || conflict)hooks.getMethod("clearPlinth",Mob.class).invoke(null,mob);
                }else{
                    if(mob instanceof IServant servant && servant.getBoundPos()==null && !servant.isCommanded()
                            && !servant.isPatrolling() && !servant.isStaying() && !servant.isWandering())servant.setBoundPos(pos);
                    if((boolean)hooks.getMethod("stopResting",Mob.class).invoke(null,mob)
                            || mob instanceof IServant s && !pos.equals(s.getBoundPos())){
                        hooks.getMethod("wake",Mob.class,net.minecraft.world.entity.LivingEntity.class).invoke(null,mob,null);
                    }else{
                        if(occupant==null)plate.getMethod("setOccupant",UUID.class).invoke(block,mob.getUUID());
                        mob.getNavigation().stop();mob.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
                        mob.setNoAi(true);mob.setSilent(true);
                    }
                }
            }catch(ReflectiveOperationException | LinkageError error){
                com.mojang.logging.LogUtils.getLogger().warn("底座重载接口不匹配，保留原生处理",error);
            }
            it.remove();
        }
    }
    public static boolean eligible(String path){
        return switch(path){
            case "iron_golem_servant", "snow_golem_servant", "icy_golem", "abominable_snow_golem_servant",
                    "mutant_snow_golem_servant", "magma_golem", "furnace_golem", "prison_golem", "coal_golem",
                    "prismarine_golem", "prismarine_soldier", "iron_teeth_servant", "second_rounder_animated_armor_servant" -> true;
            default -> false;
        };
    }
}
