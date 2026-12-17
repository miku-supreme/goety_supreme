package cn.blockforge.generated.goetysupreme.util;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ISpellEntity;
import com.Polarice3.Goety.common.entities.projectiles.GroundProjectile;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.UUID;
import java.util.function.Consumer;

/** 弹体仍由原施法者发射；此快照只用于保护主人，不替换伤害归属。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class SpellLineage {
    private static final String ROOT="goety_supreme:spell_master", SOURCE="goety_supreme:spell_caster";
    private static final ThreadLocal<Entity> ACTIVE=new ThreadLocal<>();
    private SpellLineage() {}
    private static boolean own(Entity e){return GeneratedMod.MOD_ID.equals(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace());}
    private static boolean spell(Entity e){
        return !(e instanceof LivingEntity) && (e instanceof Projectile || e instanceof ISpellEntity || e instanceof AreaEffectCloud
                || e instanceof LightningBolt || e instanceof ModExplosionOwner || own(e));
    }
    public static <T extends Entity> Consumer<T> scope(Consumer<T> tick,T entity){
        if(!(entity.level() instanceof ServerLevel) || !spell(entity) && !(entity instanceof IOwned && own(entity)))return tick;
        return current->{
            Entity previous=ACTIVE.get();ACTIVE.set(current);
            try{tick.accept(current);}finally{if(previous==null)ACTIVE.remove();else ACTIVE.set(previous);}
        };
    }
    private static Entity owner(Entity e){
        if(e instanceof Projectile p)return p.getOwner();
        if(e instanceof GroundProjectile g)return g.getOwner();
        if(e instanceof com.Polarice3.Goety.common.entities.projectiles.AbstractBeam beam)return beam.getOwner();
        if(e instanceof cn.blockforge.generated.goetysupreme.entity.BreathAreaEntity breath)return breath.getOwner();
        if(e instanceof AreaEffectCloud c)return c.getOwner();
        if(e instanceof ModExplosionOwner m)return m.getExplosionOwner();
        if(e instanceof IOwned o)return o.getTrueOwner();
        if(e instanceof OwnableEntity o)return o.getOwner();
        return null;
    }
    public static void remember(Entity effect,Entity caster){
        if(caster==null || caster==effect || !(effect.level() instanceof ServerLevel level))return;
        var tag=effect.getPersistentData();
        if(tag.hasUUID(ROOT))return;
        Entity parent=ACTIVE.get();
        for(Entity source:new Entity[]{caster,parent}){
            if(source==null || source==effect || source.level()!=level || source instanceof LivingEntity)continue;
            var data=source.getPersistentData();
            if(data.hasUUID(ROOT) && data.hasUUID(SOURCE) && (source==caster || data.getUUID(SOURCE).equals(caster.getUUID()))){
                tag.putUUID(ROOT,data.getUUID(ROOT));tag.putUUID(SOURCE,data.getUUID(SOURCE));return;
            }
        }
        if(!own(effect) && !own(caster))return;
        UUID root=ServantFaction.ownerId(caster);
        if(root==null || root.equals(caster.getUUID()) && !(caster instanceof Player))return;
        if(level.getServer().getPlayerList().getPlayer(root)==null && !(caster instanceof IOwned o && root.equals(o.getOwnerId())))return;
        tag.putUUID(ROOT,root);tag.putUUID(SOURCE,caster.getUUID());
    }
    @SubscribeEvent public static void join(EntityJoinLevelEvent event){
        Entity e=event.getEntity();
        if(!(event.getLevel() instanceof ServerLevel) || !spell(e))return;
        Entity caster=owner(e);
        if(caster==null && !event.loadedFromDisk())caster=ACTIVE.get();
        remember(e,caster);
    }
    public static boolean protects(Entity effect,Entity victim){
        if(effect==null || !(victim instanceof LivingEntity) || !(victim.level() instanceof ServerLevel level) || !spell(effect))return false;
        var tag=effect.getPersistentData();
        if(!tag.hasUUID(ROOT))return false;
        UUID root=tag.getUUID(ROOT);
        if(root.equals(victim.getUUID()) || root.equals(ServantFaction.ownerId(victim)))return true;
        Player player=level.getPlayerByUUID(root);
        return player!=null && player.isAlliedTo(victim);
    }
    public static boolean protectedHit(Entity direct,Entity cause,Entity target){
        if(protects(direct,target) || cause!=direct && protects(cause,target))return true;
        Entity active=ACTIVE.get();
        if(active==null || active instanceof LivingEntity || !protects(active,target))return false;
        UUID caster=active.getPersistentData().getUUID(SOURCE);
        return (direct==null || direct==active || direct.getUUID().equals(caster))
                && (cause==null || cause==active || cause.getUUID().equals(caster));
    }
    @SubscribeEvent public static void impact(ProjectileImpactEvent event){
        if(event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit && protects(event.getProjectile(),hit.getEntity()))
            event.setCanceled(true);
    }
}
