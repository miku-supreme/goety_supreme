package cn.blockforge.generated.goetysupreme.util;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.Polarice3.Goety.utils.ModDamageSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 与诡厄遗物 0.6.2fix1 的 isProjectionEntity 同口径。载体、主人、限时召唤本身都不是投影。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class ProjectionGuard {
    private ProjectionGuard(){}
    public static boolean is(Entity e){
        if(!(e instanceof Mob))return false;
        var data=e.getPersistentData();
        return data.getBoolean("PhylacteryProjection") || data.getBoolean("PhylacteryRootProjection");
    }
    public static boolean copy(ItemStack stack){return stack.hasTag() && stack.getTag().getBoolean("goeticlegacy.projection_item");}
    public static boolean blocked(net.minecraft.world.inventory.AbstractContainerMenu menu){
        if(menu instanceof cn.blockforge.generated.goetysupreme.gui.PlayerMobServantInventoryMenu pm)return is(pm.getServant());
        if(!menu.getClass().getName().equals("com.jerotes.jerotes.inventory.MobInventoryGUIMenu"))return false;
        try{return menu.getClass().getField("boundEntity").get(menu) instanceof Entity e && is(e);}
        catch(ReflectiveOperationException | LinkageError ignored){return false;}
    }
    @SubscribeEvent public static void open(net.minecraftforge.event.entity.player.PlayerContainerEvent.Open e){
        if(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p && blocked(e.getContainer()))p.closeContainer();
    }
    public static boolean dismiss(Mob mob){
        if(!is(mob))return false;
        if(!mob.level().isClientSide && mob.isAlive())mob.hurt(ModDamageSource.getDamageSource(mob.level(),ModDamageSource.DISMISSED),Float.MAX_VALUE);
        return true;
    }
    private static void deny(PlayerInteractEvent event,Entity target){
        if(!is(target))return;
        // 魔杖走物品本身的消散入口，不进入仆从右键逻辑。
        event.setCancellationResult(event.getItemStack().getItem() instanceof DarkWand?InteractionResult.PASS:InteractionResult.CONSUME);
        event.setCanceled(true);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void interact(PlayerInteractEvent.EntityInteract e){deny(e,e.getTarget());}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void specific(PlayerInteractEvent.EntityInteractSpecific e){deny(e,e.getTarget());}
    @SubscribeEvent(priority=EventPriority.HIGHEST) public static void mount(net.minecraftforge.event.entity.EntityMountEvent e){
        if(e.isMounting() && e.getEntityMounting() instanceof net.minecraft.world.entity.player.Player && is(e.getEntityBeingMounted()))e.setCanceled(true);
    }
    @SubscribeEvent public static void drops(net.minecraftforge.event.entity.living.LivingDropsEvent e){
        if(is(e.getEntity()))e.getDrops().clear();
    }
    @SubscribeEvent public static void experience(net.minecraftforge.event.entity.living.LivingExperienceDropEvent e){
        if(is(e.getEntity()))e.setDroppedExperience(0);
    }
    @SubscribeEvent public static void joined(net.minecraftforge.event.entity.EntityJoinLevelEvent e){
        if(!e.getLevel().isClientSide && e.getEntity() instanceof Mob mob && is(mob))mob.setCanPickUpLoot(false);
    }
}
