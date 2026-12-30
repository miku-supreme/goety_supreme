package cn.blockforge.generated.goetysupreme.compat;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.focus.FocusProfile;
import cn.blockforge.generated.goetysupreme.focus.FocusProfile.*;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting.FocusEntry;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandFocusContext;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fml.ModList;
import java.util.*;
import java.lang.reflect.Method;

/** 仅开放已核对的附属入口，未知接口不扣费、不猜测耗材。 */
public final class ServantSpecialFocus {
    private ServantSpecialFocus(){}
    public static final String HOG="goetyominous:hog_charge_focus",WAVE="goetyominous:wave_bash_focus",BLINK="goety_ladder:void_blink_spell_focus";
    public static boolean directed(String id){return HOG.equals(id)||WAVE.equals(id);}
    public static boolean path(PlayerMobServant mob,FocusEntry e,SpellStat stats){
        if(!directed(e.itemId()))return true;
        if(mob.isStaying() || !mob.onGround() || !(mob.getNavigation() instanceof cn.blockforge.generated.goetysupreme.ai.PlayerMobHazards nav))return false;
        var look=mob.getLookAngle().multiply(1,0,1);
        double length=HOG.equals(e.itemId())?0.5D+(stats.getVelocity()+WandUtil.getLevels(com.Polarice3.Goety.common.enchantments.ModEnchantments.VELOCITY.get(),mob))*0.1D:
                (e.rightStaff()?4D:2D)+(stats.getPotency()+WandUtil.getPotencyLevel(mob))/2D;
        return look.lengthSqr()>0 && nav.safeStep(look.scale(length*2));
    }
    public static void dash(ServerLevel world,PlayerMobServant mob,FocusEntry e,SpellStat stats){
        boolean shift=mob.isShiftKeyDown();
        // 凶兆冲刺的潜行分支不破坏方块，踏浪则必须非潜行才会移动。
        try{mob.setShiftKeyDown(HOG.equals(e.itemId()));e.spell().SpellResult(world,mob,e.wand(),stats);}
        finally{mob.setShiftKeyDown(shift);}
    }
    public static final String NUKE="goetyominous:atomic_bomb_focus",WRAITH="goety_ladder:spirit_wraith_spell_focus";
    private static final String API="com.mc_xiaoming.GoetyLadder.";
    private static final Class<?> L=LivingEntity.class,S=ItemStack.class,W=ServerLevel.class;
    private static final ClassValue<Map<String,Method>> CALLS=new ClassValue<>(){
        protected Map<String,Method> computeValue(Class<?> type){return new java.util.concurrent.ConcurrentHashMap<>();}
    };
    private static Method method(Class<?> c,String key,Class<?>...args)throws ReflectiveOperationException{
        var cache=CALLS.get(c);var existing=cache.get(key);if(existing!=null)return existing;
        for(Class<?> base=c;base!=null;base=base.getSuperclass())try{
            var m=base.getDeclaredMethod(key,args);m.trySetAccessible();cache.put(key,m);return m;
        }catch(NoSuchMethodException ignored){}
        throw new NoSuchMethodException(key);
    }
    public static FocusProfile profile(String id,Class<?> type,FocusProfile fallback){
        if(id.equals("goetyominous:braineater_focus"))return new FocusProfile(Set.of(Role.UTILITY),Target.NONE,Shape.NONE,Mode.NORMAL,"禁止消耗主人经验",null,null,fallback.evidence(),"禁用噬脑");
        if(directed(id) && ModList.get().isLoaded("goetyominous") && type.getName().startsWith("com.qiuyue.goetyominous.common.magic.spells."))
            return new FocusProfile(HOG.equals(id)?Set.of(Role.DISPLACEMENT,Role.DAMAGE):Set.of(Role.DISPLACEMENT),Target.ENEMY,Shape.LOCK,Mode.NORMAL,"",fallback.range(),fallback.radius(),fallback.evidence(),"安全方向冲刺");
        if(id.startsWith("goety_ladder:") && ModList.get().isLoaded("goety_ladder") && type.getName().startsWith(API)){
            Shape shape=switch(id){
                case LadderAnnihilation.SLAM->LadderAnnihilation.available()?Shape.SELF_AREA:null;
                case WRAITH->Shape.GROUND;
                case BLINK,"goety_ladder:void_light_spell","goety_ladder:void_spell","goety_ladder:voidexchang_spell_focus","goety_ladder:hook_bell_spell_focus"->Shape.LOCK;
                case "goety_ladder:void_vessel_spell_focus","goety_ladder:roundteeeh_spell_focus"->Shape.SELF_AREA;
                default->null;
            };
            if(shape!=null)return new FocusProfile(Set.of(id.equals(WRAITH)?Role.SUMMON:Role.DAMAGE),Target.ENEMY,shape,Mode.NORMAL,"",fallback.range(),fallback.radius(),fallback.evidence(),"阶梯特殊目标");
        }
        if(id.equals(NUKE) && ModList.get().isLoaded("goetyominous") && type.getName().equals("com.qiuyue.goetyominous.common.magic.spells.ac.AtomicBombSpell"))
            return new FocusProfile(Set.of(Role.DAMAGE),Target.ENEMY,Shape.RAY,Mode.NORMAL,"",fallback.range(),fallback.radius(),fallback.evidence(),"非潜行核爆");
        return fallback;
    }
    public static boolean ready(PlayerMobServant mob,FocusEntry e){
        if(!(mob.level() instanceof ServerLevel level))return false;
        String key=e.itemId();var spell=e.spell();ItemStack staff=e.wand();var type=spell.getClass();var target=mob.getTarget();
        if(!key.startsWith("goety_ladder:") && !key.startsWith("goetyominous:"))return true;
        try(var scope=PlayerMobWandFocusContext.use(mob,staff,e.stack())){
            switch(key){
                case LadderAnnihilation.SLAM:return target!=null && target.isAlive() && LadderAnnihilation.pearl(mob)>=0;
                case HOG:case WAVE:return !mob.isStaying() && mob.onGround();
                case BLINK:return !mob.isStaying() && !mob.isCommanded() && target!=null && target.isAlive() && mob.hasLineOfSight(target) && !mob.isUnderFocusFire() && !mob.isWithinMeleeAttackRange(target);
                case "goetyominous:braineater_focus":return false;
                case NUKE:return target!=null && target.isAlive() && mob.hasLineOfSight(target) && !mob.isShiftKeyDown();
                case "goetyominous:sharp_soul_bolt_focus":case "goetyominous:soul_bomb_focus":
                    return ModList.get().isLoaded("goetyominous") && target!=null && mob.hasLineOfSight(target) && !(boolean)method(type,"isCoolingDown",L,S).invoke(spell,mob,staff);
                case WRAITH:return materials(mob,e)!=null;
                case "goety_ladder:void_light_spell":case "goety_ladder:void_spell":{
                    if(target==null || !mob.hasLineOfSight(target))return false;
                    int r=(int)method(type,"getBurstRange",L,S).invoke(spell,mob,staff);
                    if(method(type,"getTarget",L,int.class).invoke(spell,mob,r)!=target)return false;
                    Object strategy=method(type,"getBurstStrategy",L,S).invoke(spell,mob,staff);
                    List<?> marks=(List<?>)method(strategy.getClass(),"selectTypes",L,L,S,W).invoke(strategy,target,mob,staff,level);
                    for(Object mark:marks){
                        var manager=Class.forName(API+"api.item.mark.MarkManager",false,type.getClassLoader());
                        Object data=method(manager,"getData",L,mark.getClass()).invoke(null,target,mark);
                        if(data!=null && (int)method(data.getClass(),"getMark").invoke(data)>=(int)method(type,"getMinBurstMark",data.getClass(),L,S).invoke(spell,data,mob,mob.getMainHandItem()))return true;
                    }
                    return false;
                }
                case "goety_ladder:hook_bell_spell_focus":{
                    if(target==null || !target.getType().is(net.minecraft.tags.EntityTypeTags.RAIDERS))return false;
                    Class<?> cfg=Class.forName(API+"config.SpellConfig",false,type.getClassLoader());
                    double radius=config(cfg,"HookBellBaseSearchRadius")+config(cfg,"HookBellRangeBonus")*(spell.defaultStats().getRange()+WandUtil.getRangeLevel(mob));
                    return !((List<?>)method(type,"findRaiders",W,L,net.minecraft.world.phys.Vec3.class,double.class).invoke(spell,level,mob,mob.position(),radius)).isEmpty();
                }
                case "goety_ladder:voidexchang_spell_focus":{
                    if(target==null || !target.isAlive() || mob.isStaying() || !mob.hasLineOfSight(target) || mob.isUnderFocusFire() || !target.onGround())return false;
                    if(method(type,"getTarget",L).invoke(spell,mob)!=target || mob.distanceTo(target)>spell.defaultStats().getRange()+WandUtil.getRangeLevel(mob))return false;
                    var box=mob.getBoundingBox().move(target.position().subtract(mob.position()));
                    if(level.getBlockCollisions(mob,box).iterator().hasNext() || ServantTeleportHelper.isDangerousBlockLanding(level,mob,target.getX(),target.getY(),target.getZ()) || level.containsAnyLiquid(box) || !level.getWorldBorder().isWithinBounds(box) || !level.getBlockState(target.blockPosition().below()).isFaceSturdy(level,target.blockPosition().below(),net.minecraft.core.Direction.UP))return false;
                    for(var other:level.getEntitiesOfClass(LivingEntity.class,box.inflate(mob.meleeAttackReachSqr()>0?Math.sqrt(mob.meleeAttackReachSqr()):mob.getBbWidth())))
                        if(other!=target && other!=mob && other.isAlive() && mob.isValidCombatTargetForGoal(other))return false;
                    return true;
                }
                default:return true;
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){return false;}
    }
    public static double vesselRadius(FocusEntry e,double radius,double range){
        if(!ModList.get().isLoaded("goety_ladder"))return radius;
        try{Class<?> cfg=Class.forName(API+"config.SpellConfig",false,e.spell().getClass().getClassLoader());
            return config(cfg,"VoidVesselBaseSummonRadius")+config(cfg,"VoidVesselBaseExplosionRadius")+range+radius;
        }catch(ReflectiveOperationException|LinkageError ignored){return radius;}
    }
    private static double config(Class<?> type,String name)throws ReflectiveOperationException{
        return ((Number)((java.util.function.Supplier<?>)type.getField(name).get(null)).get()).doubleValue();
    }
    private static int[] materials(PlayerMobServant mob,FocusEntry entry)throws ReflectiveOperationException{
        var cast=entry.spell();var type=cast.getClass();method(type,"onConsumeSuccess",W,L,S,SpellStat.class);
        List<?> requirements=(List<?>)method(type,"getRequiredIngredients",L,S).invoke(cast,mob,entry.wand());
        if(requirements.isEmpty())return null;
        int[] take=new int[mob.getActiveStorageSize()];var inventory=mob.getServantStorage();
        for(Object cost:requirements){
            Ingredient what=(Ingredient)method(cost.getClass(),"ingredient").invoke(cost);int remaining=(int)method(cost.getClass(),"count").invoke(cost);
            for(int i=0;i<take.length && remaining>0;i++){
                var stack=inventory.getItem(i);if(!what.test(stack))continue;
                int n=Math.min(remaining,stack.getCount()-take[i]);take[i]+=n;remaining-=n;
            }
            if(remaining!=0)return null;
        }
        return take;
    }
    public static boolean summon(ServerLevel level,PlayerMobServant mob,FocusEntry e,SpellStat stats){
        try{
            var take=materials(mob,e);if(take==null)return false;
            var inventory=mob.getServantStorage();
            method(e.spell().getClass(),"onConsumeSuccess",W,L,S,SpellStat.class).invoke(e.spell(),level,mob,e.wand(),stats);
            for(int i=0;i<take.length;i++)if(take[i]>0)inventory.removeItem(i,take[i]);
            return true;
        }catch(ReflectiveOperationException|RuntimeException ex){com.mojang.logging.LogUtils.getLogger().warn("寂闪召唤失败",ex);return false;}
    }
}
