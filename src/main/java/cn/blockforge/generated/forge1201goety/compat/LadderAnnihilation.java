package cn.blockforge.generated.goetysupreme.compat;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.PlayerMobSoulAccount;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.utils.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Supplier;

/** 阶梯新版的两处施法者强转：用仆从自身的 UUID、护甲、背包和反噬，复用阶梯原生标记与特效。 */
public final class LadderAnnihilation {
    private LadderAnnihilation(){}
    // 阶梯过载的范围加成仅扩大查询框，最终命中仍限制在五格内。
    public static final double SLAM_RADIUS=5D;
    public static final String SLAM="goety_ladder:annihilation_overload_spell_focus",BURN="goety_ladder:annihilation_burn_spell_focus";
    private static final String ROOT="com.mc_xiaoming.GoetyLadder.",VOID=ROOT+"common.magic.spell.void_spell.";
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
    private static Class<?> type(String path)throws ClassNotFoundException{return Class.forName(ROOT+path,false,LadderAnnihilation.class.getClassLoader());}
    private static Method method(Class<?> type,String name,Class<?>...args)throws ReflectiveOperationException{var m=type.getDeclaredMethod(name,args);m.setAccessible(true);return m;}
    private static Field field(Class<?> type,String name)throws ReflectiveOperationException{var f=type.getDeclaredField(name);f.setAccessible(true);return f;}
    private static final Class<?> L=LivingEntity.class,W=ServerLevel.class,C=ColorUtil.class,V=Vec3.class;
    private static final class Api {
        final Class<?> data=type("common.magic.spell.void_spell.data.ExtinctionData"),mark=type("common.magic.spell.void_spell.data.ExtinctionData$Mark"),burn=type("common.magic.spell.void_spell.data.ExtinctionData$Burn");
        final Method full=method(type("common.items.arm.utils.VoidArmorHelper"),"hasFullSet",L),sync=method(data,"sync",L,int.class),particles=method(data,"spawnMarkParticles",W,L),has=method(data,"hasMark",L);
        final Field marks=field(data,"MARKS"),source=field(mark,"casterId"),level=field(mark,"level"),expiry=field(mark,"expireTick"),burnSource=field(burn,"casterId"),burnLevel=field(burn,"casterLevel");
        final Constructor<?> create=mark.getConstructor();
        final Class<?> trajectory=type("api.render.utils.Trajectories"),fx=type("utils.particle.MarkParticleHelper");
        final Method ingredient=method(Class.forName(VOID+"AnnihilationOverloadSpell"),"pearlIngredient"),core=method(type("utils.GLCuriosFinder"),"hasVoidCoreRelic",L),
            helix=method(trajectory,"helix",V,double.class,double.class,int.class,int.class),spawn=method(trajectory,"spawnAbsorbTrailEntity",W,type("api.render.ITrajectory"),C,int.class),
            circle=method(fx,"groundCircle",W,V,C,float.class,float.class,float.class,int.class,boolean.class),wave=method(fx,"shockwaveRing",W,L,C),
            burst=method(fx,"burstColored",W,L,C,int.class,double.class,float.class),explode=method(trajectory,"energyExplode",V,float.class,int.class,int.class,double.class,boolean.class),
            impact=method(type("utils.particle.ParticleEffects"),"slamImpact",W,V,C,float.class,int.class);
        final Field purple=field(fx,"VOID_PURPLE"),fear=field(type("common.effects.GLEffect"),"VOID_FEAR");
        Api()throws ReflectiveOperationException{}
    }
    private static final class Lazy {
        static final Api API=resolve();
        static Api resolve(){try{return new Api();}catch(ReflectiveOperationException|LinkageError|RuntimeException e){LOG.warn("阶梯寂灭接口不完整，保持禁用",e);return null;}}
    }
    public static boolean available(){return ModList.get().isLoaded("goety_ladder") && Lazy.API!=null;}
    public static int pearl(PlayerMobServant mob){
        if(!available() || mob.isStaying() || mob.isCommanded())return -1;
        try{Ingredient ingredient=(Ingredient)Lazy.API.ingredient.invoke(null);
            for(int i=0;i<mob.getActiveStorageSize();i++)if(ingredient.test(mob.getServantStorage().getItem(i)))return i;
        }catch(ReflectiveOperationException ex){LOG.warn("寂灭珠读取失败",ex);}return -1;
    }
    public static void lift(ServerLevel world,PlayerMobServant mob,int time){
        var v=mob.getDeltaMovement();if(time<=12)mob.setDeltaMovement(v.x,0.35D,v.z);else mob.setDeltaMovement(0,0.02D,0);
        mob.hurtMarked=mob.hasImpulse=true;mob.resetFallDistance();
        if(time%4==0)try{var a=Lazy.API;a.spawn.invoke(null,world,a.helix.invoke(null,mob.position(),0.9D,3D,2,12),new ColorUtil(ChatFormatting.LIGHT_PURPLE),12);}
        catch(ReflectiveOperationException ex){LOG.warn("过载轨迹失败",ex);}
    }
    public static void slam(ServerLevel world,PlayerMobServant mob,SpellStat stats){
        int slot=pearl(mob);if(slot<0)return;var a=Lazy.API;
        try{
            boolean force=mob.ladderPassives.active("goety_ladder:void_force_spell_focus"),core=(boolean)a.core.invoke(null,mob),hit=false;
            int potency=stats.getPotency();double radius=SLAM_RADIUS+stats.getRange();
            if(WandUtil.enchantedFocus(mob)){
                potency+=WandUtil.getPotencyLevel(mob);
                radius+=WandUtil.getRangeLevel(mob);
            }
            MobEffect fear=(MobEffect)((Supplier<?>)a.fear.get(null)).get();
            mob.getServantStorage().removeItem(slot,1);mob.setDeltaMovement(0,-1.2D,0);mob.hurtMarked=true;mob.resetFallDistance();
            for(var victim:world.getEntitiesOfClass(LivingEntity.class,mob.getBoundingBox().inflate(radius),e->e!=mob && e.isAlive() && !e.isSpectator() && !MobUtil.areAllies(mob,e) && !mob.isAlliedTo(e) && mob.distanceTo(e)<=SLAM_RADIUS && mob.isValidCombatTargetForGoal(e))){
                float damage=8F+victim.getMaxHealth()*0.01F+potency;
                if(!victim.hurt(mob.damageSources().mobAttack(mob),damage))continue;
                hit=true;victim.push(0,0.5,0);
                if(world.random.nextFloat()<0.25F)victim.addEffect(new MobEffectInstance(GoetyEffects.STUNNED.get(),40,0,false,false,true));
                if(core && world.random.nextFloat()<0.25F)victim.addEffect(new MobEffectInstance(fear,100,0,false,true));
                if(!force && world.random.nextFloat()<0.1F){mob.addEffect(new MobEffectInstance(GoetyEffects.STUNNED.get(),40,0,false,false,true));mob.invulnerableTime=0;mob.hurt(mob.damageSources().magic(),damage);}
            }
            var color=new ColorUtil(ChatFormatting.LIGHT_PURPLE);Vec3 base=mob.position().add(.2,.1,0);
            a.circle.invoke(null,world,base,color,1F,2F,1F,2,false);a.wave.invoke(null,world,mob,a.purple.get(null));
            for(int i=0;i<15;i++)world.sendParticles(ParticleTypes.END_ROD,mob.getX()+(world.random.nextDouble()-.5)*5,mob.getY()+.5,mob.getZ()+(world.random.nextDouble()-.5)*5,1,0,.05,0,.02);
            a.burst.invoke(null,world,mob,color,20,.6D,1F);Vec3 center=base.add(0,.3,0);
            a.spawn.invoke(null,world,a.explode.invoke(null,center,5F,2,20,0D,true),color,20);a.impact.invoke(null,world,center,color,5F,20);
            world.playSound(null,mob.getX(),mob.getY(),mob.getZ(),SoundEvents.GENERIC_EXPLODE,SoundSource.PLAYERS,1F,1.2F);
            if(force && hit)mob.addEffect(new MobEffectInstance(GoetyEffects.SHADOW_WALK.get(),100,0,false,false,true));
        }catch(ReflectiveOperationException ex){LOG.warn("寂灭过载结算异常",ex);}
    }
    @SuppressWarnings("unchecked") public static void mark(PlayerMobServant mob,LivingEntity victim){
        var owner=PlayerMobSoulAccount.owner(mob);if(owner==null || !(victim.level() instanceof ServerLevel world) || !victim.isAlive() || victim==mob)return;
        var a=Lazy.API;
        try{
            if((boolean)a.has.invoke(null,victim))return;
            int cost=(int)Math.ceil(victim.getMaxHealth()*10F);if(cost<=0 || !owner.isCreative() && !SEHelper.getSoulsAmount(owner,cost))return;
            Object mark=a.create.newInstance();a.source.set(mark,mob.getUUID());a.level.set(mark,world);a.expiry.setLong(mark,world.getGameTime()+300L);
            if(!owner.isCreative()){SEHelper.decreaseSoulsNoDiscount(owner,cost);SEHelper.sendSEUpdatePacket(owner);}
            ((Map<UUID,Object>)a.marks.get(null)).put(victim.getUUID(),mark);a.sync.invoke(null,victim,1);a.particles.invoke(null,world,victim);
        }catch(ReflectiveOperationException ex){LOG.warn("寂灭焚烧标记失败",ex);}
    }
    public static void recoil(Object burn){
        if(!available())return;var a=Lazy.API;
        try{if(a.burnLevel.get(burn) instanceof ServerLevel level && level.getEntity((UUID)a.burnSource.get(burn)) instanceof PlayerMobServant mob && mob.isAlive()){
            float damage=mob.getMaxHealth()*((boolean)a.full.invoke(null,mob)?.05F:.1F);mob.invulnerableTime=0;mob.hurt(mob.damageSources().magic(),damage);
        }}catch(ReflectiveOperationException ex){LOG.warn("寂灭焚烧反噬失败",ex);}
    }
}
