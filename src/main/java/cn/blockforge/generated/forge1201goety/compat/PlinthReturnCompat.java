package cn.blockforge.generated.goetysupreme.compat;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import net.minecraft.world.entity.Mob;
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
    public static boolean eligible(String path){
        return switch(path){
            case "iron_golem_servant", "snow_golem_servant", "icy_golem", "abominable_snow_golem_servant",
                    "mutant_snow_golem_servant", "magma_golem", "furnace_golem", "prison_golem", "coal_golem",
                    "prismarine_golem", "prismarine_soldier", "iron_teeth_servant", "second_rounder_animated_armor_servant" -> true;
            default -> false;
        };
    }
}
