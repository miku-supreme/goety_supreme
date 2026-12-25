package cn.blockforge.generated.goetysupreme.util;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.gui.PlayerMobServantInventoryMenu;
import net.minecraft.world.Container;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 只由聚晶创建路径调用，不推测旧存档或仪式装备的来源。锁跟着实物而不跟着槽位。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class FocusIssued {
    private static final String KEY="SupremeFocusIssued71";
    private FocusIssued(){}
    public static boolean locked(ItemStack stack){
        return !stack.isEmpty() && stack.hasTag() && stack.getTag().hasUUID(KEY);
    }
    public static void issue(Mob mob,Container storage){
        if(mob.level().isClientSide || mob.getPersistentData().getBoolean(KEY))return;
        mob.getPersistentData().putBoolean(KEY,true);
        for(var slot:EquipmentSlot.values()){
            ItemStack item=mob.getItemBySlot(slot);
            if(item.isEmpty() || item.isEdible())continue;
            item.getOrCreateTag().putUUID(KEY,mob.getUUID());mob.setDropChance(slot,0);
        }
        if(storage!=null)for(int i=0;i<storage.getContainerSize();i++){
            var item=storage.getItem(i);
            if(!item.isEmpty() && !item.isEdible())item.getOrCreateTag().putUUID(KEY,mob.getUUID());
        }
    }
    public static void discardIssued(Container storage){
        for(int i=0;i<storage.getContainerSize();i++)if(locked(storage.getItem(i)))storage.setItem(i,ItemStack.EMPTY);
    }
    @SubscribeEvent public static void filter(LivingDropsEvent event){
        if(event.getEntity() instanceof Mob)event.getDrops().removeIf(drop->locked(drop.getItem()));
    }
    public static boolean managed(AbstractContainerMenu menu){
        return menu instanceof PlayerMobServantInventoryMenu || menu.getClass().getName().equals("com.jerotes.jerotes.inventory.MobInventoryGUIMenu");
    }
    public static boolean intercept(AbstractContainerMenu menu,int index,int button,ClickType type,Player player){
        if(player.isCreative() || !managed(menu) || index<0 || index>=menu.slots.size())return false;
        Slot slot=menu.getSlot(index);
        if(slot.container==player.getInventory() || !locked(slot.getItem()))return false;
        boolean equipment=menu instanceof PlayerMobServantInventoryMenu pm?
                pm.page==0 && index>=pm.getSlotArmorFirst() && index<pm.getSlotHandFirst()+2:index<6;
        if(!equipment || player.isSpectator() || !menu.stillValid(player) || !slot.isActive())return true;
        boolean swap=type==ClickType.SWAP && (button>=0 && button<9 || button==40);
        if(!swap && (type!=ClickType.PICKUP || button<0 || button>1))return true;
        ItemStack offered=swap?player.getInventory().getItem(button):menu.getCarried();
        if(offered.isEmpty() || locked(offered) || !slot.mayPlace(offered) || !slot.mayPickup(player))return true;
        // 不让旧物进入鼠标；仅转移合法的实际数量。禁止在服务端未提交时先清空原格。
        int count=Math.min(offered.getCount(),button==1 && !swap?1:slot.getMaxStackSize(offered));
        if(count<=0)return true;
        slot.setByPlayer(offered.copyWithCount(count));
        offered.shrink(count);
        if(swap)player.getInventory().setChanged();else if(offered.isEmpty())menu.setCarried(ItemStack.EMPTY);
        slot.setChanged();return true;
    }
}
