package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.ai.PlayerMobMeleeAttackGoal;
import cn.blockforge.generated.goetysupreme.util.RagingStarSupport;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** 只在服务器线程共享同刻、同战场的候选快照，权限、仇恨、视线始终现场判断。 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid=cn.blockforge.generated.goetysupreme.GeneratedMod.MOD_ID)
public final class PlayerMobBattlefield {
    private record Search(int id,double range){}
    private record Region(int x,int y,int z,int radius){}
    private static final class Frame {
        long tick=Long.MIN_VALUE;
        final Map<Search,List<Mob>> mobs=new HashMap<>();
        final Map<Region,List<Entity>> zones=new HashMap<>();
    }
    private final static Map<ServerLevel,Frame> scenes=new WeakHashMap<>();
    private static Frame current(ServerLevel level){
        Frame frame=scenes.computeIfAbsent(level,k->new Frame());
        if(frame.tick!=level.getGameTime()){frame.mobs.clear();frame.zones.clear();frame.tick=level.getGameTime();}
        return frame;
    }
    static List<Mob> around(ServerLevel level,LivingEntity anchor,double range){
        return current(level).mobs.computeIfAbsent(new Search(anchor.getId(),range),k->
                level.getEntitiesOfClass(Mob.class,anchor.getBoundingBox().inflate(range),Mob::isAlive));
    }
    // 按区段桶共享原始危险实体；不共享友敌判定，查询时重新裁剪碰撞箱。
    public static List<Entity> traps(net.minecraft.world.level.Level level,AABB box){
        java.util.function.Predicate<Entity> trap=e->e instanceof com.Polarice3.Goety.common.entities.projectiles.ScatterMine
                || e instanceof com.Polarice3.Goety.common.entities.projectiles.GroundProjectile
                || e instanceof com.Polarice3.Goety.common.entities.util.CastSpellTrap || e instanceof AreaEffectCloud;
        if(!(level instanceof ServerLevel server))return level.getEntities((Entity)null,box,trap);
        Vec3 center=box.getCenter();int x=((int)Math.floor(center.x))>>4,y=((int)Math.floor(center.y))>>4,z=((int)Math.floor(center.z))>>4;
        int radius=(int)Math.ceil(Math.max(box.getXsize(),Math.max(box.getYsize(),box.getZsize()))/32);
        List<Entity> all=current(server).zones.computeIfAbsent(new Region(x,y,z,radius),key->server.getEntities((Entity)null,
                new AABB(x*16,y*16,z*16,x*16+16,y*16+16,z*16+16).inflate(radius*16),trap));
        if(all.isEmpty())return List.of();
        List<Entity> found=new ArrayList<>();
        for(Entity e:all)if(e.isAlive() && e.getBoundingBox().intersects(box))found.add(e);
        return found;
    }
    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void unload(net.minecraftforge.event.level.LevelEvent.Unload event){
        if(event.getLevel() instanceof ServerLevel server)scenes.remove(server);
    }
    public static boolean leader(LivingEntity e){return e!=null && (e instanceof Warden || e instanceof WitherBoss || RagingStarSupport.isBossLike(e));}
    // 可选灾变只在对应类出现时查询公开能力，找不到时退回碰撞箱和普通战术。
    private static final ClassValue<Optional<java.lang.reflect.Method>> signal=new ClassValue<>(){
        @Override protected Optional<java.lang.reflect.Method> computeValue(Class<?> type){
            if(!type.getName().startsWith("com.github.L_Ender.cataclysm."))return Optional.empty();
            String name=switch(type.getSimpleName()){
                case "Scylla_Entity","Maledictus_Entity" -> "isFlying";
                case "Netherite_Monstrosity_Entity" -> "isBerserk";
                case "Ancient_Remnant_Entity" -> "isPower";
                case "Ender_Guardian_Entity" -> "getTeleportPos";
                default -> null;
            };
            if(name!=null)try{return Optional.of(type.getMethod(name));}catch(ReflectiveOperationException | LinkageError ignored){}
            return Optional.empty();
        }
    };
    private static Object signal(LivingEntity e){
        var method=signal.get(e.getClass());
        if(method.isPresent())try{return method.get().invoke(e);}catch(ReflectiveOperationException | LinkageError ignored){}
        return null;
    }
    public static boolean airborne(PlayerMobServant self,LivingEntity e){
        if(e==null || e.onGround())return false;
        if(e.getBoundingBox().minY>self.getBoundingBox().maxY+Math.sqrt(self.meleeAttackReachSqr()))return true;
        return e.getY()>self.getY() && Boolean.TRUE.equals(signal(e)) && switch(e.getClass().getSimpleName()){
            case "Maledictus_Entity","Scylla_Entity" -> PlayerMobMeleeAttackGoal.gapDistanceSqr(self,e)>self.meleeAttackReachSqr();
            default -> false;
        };
    }
    public static Vec3 avoidImpact(PlayerMobServant self,LivingEntity e){
        if(!heavy(e) || self.isStaying() || self.isPassenger() || self.tactics.onCircuit())return Vec3.ZERO;
        Object state=signal(e);
        if(state instanceof Optional<?> option && option.orElse(null) instanceof net.minecraft.core.BlockPos pos){
            Vec3 offset=self.position().subtract(Vec3.atBottomCenterOf(pos)).multiply(1,0,1);
            if(offset.horizontalDistance()<=e.getBbWidth()+self.getBbWidth())return offset.normalize();
        }
        Vec3 speed=e.getDeltaMovement().multiply(1,0,1);
        Vec3 away=self.position().subtract(e.position()).multiply(1,0,1);
        if(speed.horizontalDistance()>self.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
                && speed.normalize().dot(away.normalize())>.92 && away.length()<e.getBbWidth()+Math.sqrt(self.meleeAttackReachSqr())){
            Vec3 side=new Vec3(-speed.z,0,speed.x).normalize();return side.dot(away)<0?side.reverse():side;
        }
        if(Boolean.TRUE.equals(state) && (e.getClass().getSimpleName().equals("Ancient_Remnant_Entity") || e.getClass().getSimpleName().equals("Netherite_Monstrosity_Entity"))
                && !self.tactics.striker() && self.getMainHandItem().getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem
                && away.length()<e.getBbWidth()+Math.sqrt(self.meleeAttackReachSqr()))return away.normalize();
        return Vec3.ZERO;
    }
    public static boolean heavy(LivingEntity e){
        if(e instanceof Warden)return true;
        if(!leader(e) || e instanceof AbstractGreenSmith || e instanceof WitherBoss)return false;
        var key=BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        if(key.getNamespace().equals("cataclysm"))switch(key.getPath()){
            case "ancient_remnant","netherite_monstrosity","maledictus","scylla","ender_guardian":return true;
        }
        return e.getBbWidth()>=EntityType.IRON_GOLEM.getWidth() && !(e instanceof net.minecraft.world.entity.monster.RangedAttackMob);
    }
    public static Player participant(PlayerMobServant mob,LivingEntity target){
        if(!(mob.getTrueOwner() instanceof Player p) || !p.isAlive() || p.isCreative() || p.isSpectator() || p.level()!=mob.level() || target==null)return null;
        double range=mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
        if(p.distanceToSqr(target)>range*range)return null;
        return target instanceof Mob m && m.getTarget()==p || p.getLastHurtMob()==target && p.tickCount-p.getLastHurtMobTimestamp()<40
                || p.getLastHurtByMob()==target && p.tickCount-p.getLastHurtByMobTimestamp()<40
                || p.isUsingItem() && p.getLookAngle().dot(target.getEyePosition().subtract(p.getEyePosition()).normalize())>.92 ? p:null;
    }
    public static boolean inLine(Vec3 a,Vec3 b,Vec3 pos,double clearance){
        Vec3 axis=b.subtract(a);double length=axis.lengthSqr();if(length<1e-6)return false;
        double t=pos.subtract(a).dot(axis)/length;
        return t>0 && t<1 && a.add(axis.scale(t)).distanceToSqr(pos)<clearance*clearance;
    }
    /** 不强制队员跟着牵制者转圈；只有站进射线或巨兽正面时才建议绕开。 */
    public static Vec3 evadeLane(PlayerMobServant self,LivingEntity foe){
        if(!(foe instanceof Mob boss) || !leader(foe) || self.tactics.kiting() || self.isStaying() || self.isPassenger())return Vec3.ZERO;
        var focus=boss.getTarget();Vec3 here=self.getBoundingBox().getCenter();
        var owner=participant(self,foe);
        Vec3 start=boss.getEyePosition();double clearance=self.getBbWidth()+boss.getBbWidth()/2;
        boolean shot=owner!=null && owner.isUsingItem() && inLine(start,owner.getEyePosition(),here,clearance);
        if(!shot && (focus==null || focus==self))return Vec3.ZERO;
        Vec3 end=shot?owner.getEyePosition():focus.getEyePosition();
        Vec3 axis=end.subtract(start).multiply(1,0,1).normalize();
        if(axis.lengthSqr()==0)return Vec3.ZERO;
        Vec3 away=here.subtract(start).multiply(1,0,1);
        boolean front=heavy(foe) && away.normalize().dot(axis)>.5 && PlayerMobMeleeAttackGoal.gapDistanceSqr(self,foe)<=self.meleeAttackReachSqr();
        if(!shot && !front && !inLine(start,end,here,clearance))return Vec3.ZERO;
        Vec3 side=new Vec3(-axis.z,0,axis.x);double offset=side.dot(away);
        return offset<0 || offset==0 && (self.getId()&1)==0?side.reverse():side;
    }
}
