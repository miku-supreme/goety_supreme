package cn.blockforge.generated.goetysupreme.compat;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.*;
import cn.blockforge.generated.goetysupreme.focus.FocusProfile;
import cn.blockforge.generated.goetysupreme.util.*;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.init.ModAttributes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Supplier;

/** 只给已经核实非玩家回调的法术开通。属性、计时、屏障反弹及退出惩罚仍由阶梯处理。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class LadderPassives {
    public static final String OVERFLOW="goety_ladder:soul_overflow_spell_focus",BARRIER="goety_ladder:pure_barrier_spell";
    private static final String API="com.mc_xiaoming.GoetyLadder.";
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
    public interface Native {
        boolean supreme$hasRoom(LivingEntity caster,LivingEntity owner);
    }
    private record Link(Method states,Method tick,Field remaining,Field interval,Field drain,Method magic,
                        Field outgoing,Field incoming,Field hitCost,Method drainSwitch){
        // 新版由法术自身决定是否启用默认周期扣费；旧版无该开关时保持原行为。
        static Method drainSwitch(Class<?> parent){
            try{
                Method method=parent.getDeclaredMethod("useDefaultSoulDrain");
                method.setAccessible(true);
                return method;
            }catch(NoSuchMethodException absent){return null;}
        }

        static Link resolve(Class<?> type)throws ReflectiveOperationException{
            Class<?> parent=type.getSuperclass();
            ClassLoader loader=type.getClassLoader();
            Class<?> context=Class.forName(parent.getPackageName()+".IPassiveToggleSpell$PassiveContext",false,loader);
            Class<?> state=Class.forName(parent.getName()+"$PassiveState",false,loader);
            boolean modern=parent.getName().contains(".special_spell.passive.");
            Class<?> cfg=modern?Class.forName(API+"config.SpellConfig",false,loader):null;
            return new Link(parent.getMethod("getStates",LivingEntity.class),parent.getMethod("tickPassive",LivingEntity.class,ItemStack.class,context),
                    state.getField("remainingTicks"),state.getField("interval"),state.getField("soulDrainAmount"),
                    modern?Class.forName(API+"utils.DamageDetector",false,loader).getMethod("isMagicDamage",DamageSource.class):null,
                    modern?cfg.getField("SoulOverflowDamageMultiplier"):null,modern?cfg.getField("SoulOverflowDamageTakenMultiplier"):null,
                    modern?cfg.getField("SoulOverflowSoulPerHit"):null,drainSwitch(parent));
        }
    }
    private static final ClassValue<Optional<Link>> LINKS=new ClassValue<>(){
        protected Optional<Link> computeValue(Class<?> type){
            try{return Optional.of(Link.resolve(type));}
            catch(ReflectiveOperationException|LinkageError e){LOG.warn("阶梯被动接口不可用：{}",type,e);return Optional.empty();}
        }
    };
    private static final String SKIN="goety_ladder:ender_skin_spell_focus";
    private static final Map<String,String> SOURCES=Map.of("SoulOverflowSpell",OVERFLOW,"PureBarrierSpell",BARRIER,"EnderskinSpell",SKIN,
            "DarkCoatingSpell","goety_ladder:dark_coating_spell","SoulReaverSpell","goety_ladder:soul_reaver_spell",
            "SprintSpell","goety_ladder:sprint_spell_focus","WindriderSpell","goety_ladder:windrider_spell_focus",
            "VoidForceSpell","goety_ladder:void_force_spell_focus","AnnihilationBurnSpell",LadderAnnihilation.BURN);
    public boolean active(String key){return active.containsKey(key);}
    public static boolean supports(String id,Class<?> type){
        if(!id.equals(SOURCES.get(type.getSimpleName())))return false;
        if(id.equals(LadderAnnihilation.BURN) && !LadderAnnihilation.available())return false;
        if(SKIN.equals(id) && !type.getSuperclass().getName().contains("special_spell.passive"))return false;
        return ModList.get().isLoaded("goety_ladder") && Native.class.isAssignableFrom(type)
                && type.getName().startsWith(API)
                && LINKS.get(type).isPresent();
    }
    public static FocusProfile profile(FocusProfile raw){
        return new FocusProfile(Set.of(FocusProfile.Role.BUFF),FocusProfile.Target.SELF,FocusProfile.Shape.NONE,
                FocusProfile.Mode.TOGGLE,"",null,null,raw.evidence(),"阶梯原生被动");
    }
    private record Running(Link link,ISpell spell,ItemStack wand,Object context,Object state,int cost,int interval,UUID owner){}
    private final Map<String,Running> active=new HashMap<>();
    private final Map<String,Integer> elapsed=new HashMap<>();
    private static String id(Object spell){return SOURCES.getOrDefault(spell.getClass().getSimpleName(),"");}
    public static boolean accepts(Object spell){return supports(id(spell),spell.getClass());}
    public boolean allow(PlayerMobServant mob,ISpell spell){
        String key=id(spell);
        if(active.containsKey(key))return reject(mob,key,"已激活");
        if(mob.isWandFocusOnCooldown(key))return reject(mob,key,"冷却");
        if(!supports(key,spell.getClass()))return reject(mob,key,"版本不支持");
        var owner=PlayerMobSoulAccount.owner(mob);
        if(owner==null)return reject(mob,key,"主人离线");
        if(!((Native)spell).supreme$hasRoom(mob,owner))return reject(mob,key,"被动槽位不足或原状态未结束");
        return owner.isCreative() || spell.defaultSoulCost()<=0 || com.Polarice3.Goety.utils.SEHelper.getSoulsAmount(owner,spell.defaultSoulCost()) || reject(mob,key,"灵魂不足");
    }
    private boolean reject(PlayerMobServant mob,String key,String why){
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"被动:"+key,why);
        return false;
    }
    public boolean wanted(PlayerMobServant mob,ISpell spell){
        LivingEntity target=mob.getTarget();
        String key=id(spell);
        if(target==null || !target.isAlive())return reject(mob,key,"无战斗目标");
        if(SKIN.equals(key))return (mob.isUnderFocusFire() || mob.isUnderPanicEscape() || mob.recoveryActive() || mob.tactics.retreating()) && allow(mob,spell);
        if(mob.isUnderPanicEscape() || mob.recoveryActive())return reject(mob,key,"正在自救");
        if(!allow(mob,spell))return false;
        if(key.endsWith(":sprint_spell_focus")||key.endsWith(":windrider_spell_focus"))
            return !mob.isStaying() && (!mob.getNavigation().isDone() || mob.tactics.retreating()) && !active.containsKey("goety_ladder:sprint_spell_focus") && !active.containsKey("goety_ladder:windrider_spell_focus");
        if(key.equals(OVERFLOW)){
            if(!mob.hasLineOfSight(target))return reject(mob,key,"目标被遮挡");
            var p=mob.tactics.profile();
            if(!p.melee() && !p.ranged() && PlayerMobWandArsenal.candidates(mob,e->e.isDamage()).isEmpty())return reject(mob,key,"没有输出手段");
        }
        if(BattleTrace.enabled(mob))BattleTrace.note(mob,"被动:"+key,"准备开启");
        return true;
    }
    public void entered(PlayerMobServant mob,ISpell spell,ItemStack wand,Object context){
        String key=id(spell);
        if(!supports(key,spell.getClass()))return;
        var link=LINKS.get(spell.getClass()).orElseThrow();
        try{
            var states=(Map<?,?>)link.states.invoke(null,mob);
            Object state=states==null?null:states.get(spell);
            if(state==null)return;
            var owner=PlayerMobSoulAccount.owner(mob);
            if(owner==null)return;
            active.put(key,new Running(link,spell,wand,context,state,link.drain.getInt(state),link.interval.getInt(state),owner.getUUID()));
            elapsed.put(key,0);
            BattleTrace.event(mob,"阶梯被动开启",key,link.remaining.getInt(state),link.drain.getInt(state),link.interval.getInt(state));
        }catch(ReflectiveOperationException ex){LOG.warn("读取阶梯被动状态失败",ex);}
    }
    public void ended(PlayerMobServant mob,ISpell spell){
        String key=id(spell);Running r=active.get(key);
        if(r==null || r.spell!=spell)return;
        active.remove(key);elapsed.remove(key);
        mob.addWandFocusCooldown(key,spell.defaultSpellCooldown());
        BattleTrace.event(mob,"阶梯被动结束",key,spell.defaultSpellCooldown());
    }
    public void beforePulse(PlayerMobServant mob,ISpell spell){
        String key=id(spell);Running r=active.get(key);
        if(r==null||r.spell!=spell)return;
        try{
            if(r.link.remaining.getInt(r.state)<=0)return;
            var player=PlayerMobSoulAccount.owner(mob);
            boolean valid=player!=null && player.getUUID().equals(r.owner);
            if(valid && (r.link.drainSwitch==null || (boolean)r.link.drainSwitch.invoke(spell))
                    && elapsed.merge(key,1,Integer::sum)>=r.interval){
                elapsed.put(key,0);valid=PlayerMobSoulAccount.pay(mob,r.cost);
            }
            if(!valid)r.link.remaining.setInt(r.state,0);
        }catch(ReflectiveOperationException ex){LOG.warn("阶梯被动维持检查失败",ex);close(mob,r);}
    }
    private void close(PlayerMobServant mob,Running r){
        try{
            // 由原生 tickPassive 的到期分支解除修饰器、结束惩罚及冷却。
            r.link.remaining.setInt(r.state,0);
            r.link.tick.invoke(r.spell,mob,r.wand,r.context);
        }catch(ReflectiveOperationException ex){LOG.warn("阶梯被动结束失败",ex);}
        finally{ended(mob,r.spell);}
    }
    public void closeAll(PlayerMobServant mob){for(var r:List.copyOf(active.values()))close(mob,r);}
    public void saveCooldowns(CompoundTag tag){
        if(active.isEmpty())return;
        var cds=tag.getCompound("WandFocusCooldowns");
        active.forEach((key,r)->cds.putInt(key,r.spell.defaultSpellCooldown()));tag.put("WandFocusCooldowns",cds);
    }
    public int potency(PlayerMobServant mob){
        if(!active.containsKey(OVERFLOW))return 0;
        return (int)mob.getAttributeValue(ModAttributes.SPELL_POTENCY.get());
    }
    public int cooldown(PlayerMobServant mob,int ticks){
        if(!active.containsKey(OVERFLOW))return ticks;
        return (int)(ticks*ModAttributes.getCooldownDiscount(mob));
    }
    private static Number value(Field field)throws IllegalAccessException{return (Number)((Supplier<?>)field.get(null)).get();}
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void reaver(net.minecraftforge.event.entity.living.LivingDeathEvent e){
        if(e.getEntity().level().isClientSide || e.getEntity() instanceof net.minecraft.world.entity.player.Player)return;
        if(e.getSource().getEntity() instanceof PlayerMobServant mob && mob.ladderPassives.active.containsKey("goety_ladder:soul_reaver_spell"))
            PlayerMobSoulAccount.restore(mob,(int)(e.getEntity().getMaxHealth()/10F));
    }
    @SubscribeEvent public static void target(net.minecraftforge.event.entity.living.LivingChangeTargetEvent event){
        if(!(event.getNewTarget() instanceof PlayerMobServant mob) || !(event.getEntity() instanceof net.minecraft.world.entity.Mob enemy))return;
        Running r=mob.ladderPassives.active.get(SKIN);if(r==null)return;
        try{
            int potency=r.state.getClass().getField("potency").getInt(r.state);
            double radius=(double)r.spell.getClass().getMethod("getDetectionRange",int.class).invoke(null,potency);
            if(potency>=0 && enemy.distanceToSqr(mob)>radius*radius)event.setCanceled(true);
        }catch(ReflectiveOperationException ex){LOG.warn("末影之身侦测距离读取失败",ex);mob.ladderPassives.close(mob,r);}
    }
    @SubscribeEvent public static void hurt(LivingHurtEvent event){
        if(event.getEntity().level().isClientSide || event.getAmount()<=0)return;
        if(event.getEntity() instanceof PlayerMobServant victim){
            Running skin=victim.ladderPassives.active.get(SKIN);
            if(skin!=null)try{
                Class<?> detector=skin.link.magic.getDeclaringClass();
                if(!(boolean)detector.getMethod("isVoidDamage",DamageSource.class).invoke(null,event.getSource()))
                    event.setAmount(event.getAmount()*value(skin.link.incoming.getDeclaringClass().getField("EnderskinNonVoidDamageMultiplier")).floatValue());
            }catch(ReflectiveOperationException ex){LOG.warn("末影之身易伤读取失败",ex);victim.ladderPassives.close(victim,skin);}
        }
        if(event.getSource().getEntity() instanceof PlayerMobServant mob){
            if(mob.ladderPassives.active(LadderAnnihilation.BURN) && event.getSource().getDirectEntity()==mob)LadderAnnihilation.mark(mob,event.getEntity());
            var r=mob.ladderPassives.active.get(OVERFLOW);
            if(r!=null)try{
                int cost=r.link.hitCost==null?15:value(r.link.hitCost).intValue();
                double scale=r.link.magic==null?2D:(boolean)r.link.magic.invoke(null,event.getSource())?value(r.link.outgoing).doubleValue():1.5D;
                if(PlayerMobSoulAccount.pay(mob,cost))event.setAmount((float)(event.getAmount()*scale));
                else mob.ladderPassives.close(mob,r);
            }catch(ReflectiveOperationException ex){LOG.warn("阶梯满溢伤害检查失败",ex);mob.ladderPassives.close(mob,r);}
        }
        if(event.getEntity() instanceof PlayerMobServant mob){
            var r=mob.ladderPassives.active.get(OVERFLOW);
            if(r!=null)try{event.setAmount(event.getAmount()*(r.link.incoming==null?1.5F:value(r.link.incoming).floatValue()));}
            catch(IllegalAccessException ex){LOG.warn("阶梯满溢易伤检查失败",ex);}
        }
    }
}
