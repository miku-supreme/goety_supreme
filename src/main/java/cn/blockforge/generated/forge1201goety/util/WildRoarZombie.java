package cn.blockforge.generated.goetysupreme.util;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.Polarice3.Goety.api.entities.IOwned;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

/** 仅野生吼叫创建的增援携带此标识。主人的死亡、卸载不决定增援的阵营。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class WildRoarZombie {
    private static final String KEY="SupremeWildRoarZombie";
    private WildRoarZombie(){}
    public static boolean marked(Entity entity){return entity.getPersistentData().getBoolean(KEY);}
    public static void prepare(Mob mob,LivingEntity summoner){
        mob.getPersistentData().putBoolean(KEY,true);
        if(mob instanceof IOwned owned){
            owned.setTrueOwner(summoner);owned.setNatural(true);owned.setHostile(true);
        }
    }
    @SubscribeEvent public static void joined(EntityJoinLevelEvent event){
        if(event.getLevel().isClientSide || !(event.getEntity() instanceof Mob mob) || !(mob instanceof IOwned owned) || !marked(mob))return;
        if(event.getLevel().getDifficulty()==Difficulty.PEACEFUL){event.setCanceled(true);return;}
        owned.setNatural(true);
        if(!owned.isHostile())owned.setHostile(true);
        // 移除仆从阵营的索敌，保留原变种的移动、攻击与动画。
        mob.targetSelector.removeAllGoals(goal->true);
        mob.targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(mob,Player.class,true));
        mob.targetSelector.addGoal(3,new NearestAttackableTargetGoal<>(mob,AbstractVillager.class,false));
        mob.targetSelector.addGoal(3,new NearestAttackableTargetGoal<>(mob,IronGolem.class,true));
        var id=ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        EntityType<?> source=switch(id.getPath()){
            case "drowned_servant" -> EntityType.DROWNED;
            case "husk_servant" -> EntityType.HUSK;
            case "zombie_villager_servant" -> EntityType.ZOMBIE_VILLAGER;
            case "zpiglin_servant","zpiglin_brute_servant" -> EntityType.ZOMBIFIED_PIGLIN;
            default -> EntityType.ZOMBIE;
        };
        // Mob.lootTable，沿用原版掉落上下文、抢夺和 doMobLoot，不手动生成物品。
        ObfuscationReflectionHelper.setPrivateValue(Mob.class,mob,source.getDefaultLootTable(),"f_21355_");
    }
    @SubscribeEvent public static void target(LivingChangeTargetEvent event){
        var target=event.getNewTarget();
        if(target==null || !(event.getEntity() instanceof IOwned) || !marked(event.getEntity()))return;
        if(target instanceof net.minecraft.world.entity.monster.Enemy && !(target instanceof IOwned ally && !ally.isHostile()))event.setNewTarget(null);
    }
}
