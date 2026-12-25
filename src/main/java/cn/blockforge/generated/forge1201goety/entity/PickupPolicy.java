package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig;
import cn.blockforge.generated.goetysupreme.mixin.PickupTargetAccessor;
import cn.blockforge.generated.goetysupreme.util.GoetyStaffGuard;
import cn.blockforge.generated.goetysupreme.util.RingServantGear;
import com.Polarice3.Goety.common.items.magic.MagicFocus;
import com.Polarice3.Goety.common.items.magic.SoulHealer;
import com.Polarice3.Goety.common.items.revive.ReviveServantItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;

/** 配置文件 → 主人名下全局 → 单个仆从。只保存独立副本，继承时不写入快照。 */
public final class PickupPolicy {
    public static final String KEY="SupremePickup63";
    public static final List<String> TYPES=List.of("食物","盔甲","近战武器","远程武器","盾牌","箭矢","药水","末影珍珠","法杖","图腾","灵魂治疗","投掷武器","聚晶","建筑方块","普通材料","其他物品");
    public static final int ENABLE=16,SEEK=17,GIFT=18,ALLOW=19,RETAIN=20,SIZE=18;
    private PickupPolicy(){}
    public static CompoundTag defaults(){
        CompoundTag tag=new CompoundTag();int mask=1<<ENABLE;
        for(String name:PlayerMobServantConfig.PICKUP_TYPES.get()){int i=TYPES.indexOf(name);if(i>=0)mask|=1<<i;}
        if(PlayerMobServantConfig.SEEK_SUPPLIES.get())mask|=1<<SEEK;
        if(PlayerMobServantConfig.OWNER_GIFTS.get())mask|=1<<GIFT;
        if(PlayerMobServantConfig.ALLOW_LIST.get())mask|=1<<ALLOW;
        tag.putInt("Mask",mask);int slot=0;
        for(String id:PlayerMobServantConfig.PICKUP_ITEMS.get()){
            if(slot>=SIZE)break;
            var key=net.minecraft.resources.ResourceLocation.tryParse(id);if(key!=null)tag.putString("i"+slot++,key.toString());
        }
        return tag;
    }
    public static CompoundTag personal(Player p){
        var root=p.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG,10))root.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }
    public static CompoundTag effective(PlayerMobServant mob,Player owner,boolean global){
        var local=mob.getPersistentData();if(!global && local.contains(KEY,10))return local.getCompound(KEY);
        var all=personal(owner);return all.contains(KEY,10)?all.getCompound(KEY):defaults();
    }
    public static boolean bit(CompoundTag policy,int n){return (policy.getInt("Mask")&(1<<n))!=0;}
    public static boolean permits(CompoundTag policy,int type,String id,boolean gift){
        if(!bit(policy,ENABLE))return false;
        if(gift && bit(policy,GIFT))return true;
        boolean listed=false;
        for(int i=0;i<SIZE;i++)if(id.equals(policy.getString("i"+i))){listed=true;break;}
        return bit(policy,ALLOW)?listed:!listed && type>=0 && bit(policy,type);
    }
    public static boolean safeFood(PlayerMobServant mob,ItemStack stack){
        if(!stack.isEdible() || stack.is(Items.SUSPICIOUS_STEW) || stack.is(Items.ROTTEN_FLESH) || stack.is(Items.PUFFERFISH)
                || stack.is(Items.POISONOUS_POTATO) || stack.is(Items.SPIDER_EYE))return false;
        var food=stack.getFoodProperties(mob);
        return food!=null && food.getEffects().stream().noneMatch(e->e.getFirst()!=null && e.getFirst().getEffect().getCategory()==MobEffectCategory.HARMFUL);
    }
    private static int type(PlayerMobServant mob,ItemStack s){
        var item=s.getItem();
        if (PlayerMobTotems.recognizes(s)) return 9;
        if(s.isEdible())return safeFood(mob,s)?0:-1;
        if(item instanceof ArmorItem)return 1;
        if(item instanceof SoulHealer)return 10;
        if(item instanceof MagicFocus)return 12;
        if(GoetyStaffGuard.isGoetyStaff(s))return 8;
        if(PlayerMobServant.isShieldItem(s))return 4;
        if(s.is(ItemTags.ARROWS))return 5;
        if(item instanceof PotionItem)return 6;
        if(s.is(Items.ENDER_PEARL))return 7;
        if(item instanceof ProjectileWeaponItem)return 3;
        if(PlayerMobServant.isTridentLike(s)||mob.isThrowableStack(s))return 11;
        if(PlayerMobServant.isMeleeWeapon(s))return 2;
        if(item instanceof BannerItem)return 15;
        if(item instanceof BlockItem)return 13;
        return s.isStackable()?14:15;
    }
    public static boolean allows(PlayerMobServant mob,ItemEntity item,boolean seeking){
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(mob) || cn.blockforge.generated.goetysupreme.util.ProjectionGuard.copy(item.getItem()))return false;
        if(!PlayerMobServantConfig.AUTO_PICKUP_ENABLED.get() || !mob.isAlive() || !mob.isEffectiveAi() || !item.isAlive() || item.hasPickUpDelay()
                || !(mob.getTrueOwner() instanceof Player owner))return false;
        var s=item.getItem();
        if(s.isEmpty() || RingServantGear.isRingGear(s) || s.getItem() instanceof ReviveServantItem
                || s.hasTag() && (s.getTag().getBoolean(PlayerMobServant.NO_DROP_TAG)||s.getTag().contains("entity",10)))return false;
        var target=((PickupTargetAccessor)item).supreme$pickupTarget();
        if(target!=null && !target.equals(mob.getUUID()))return false;
        if(mob.storageRoomFor(s)<=0)return false;
        var policy=effective(mob,owner,false);int type=type(mob,s);
        if(!permits(policy,type,ForgeRegistries.ITEMS.getKey(s.getItem()).toString(),item.getOwner()==owner))return false;
        if(!seeking)return true;
        if(!bit(policy,SEEK) || !mob.canSeekSupplies())return false;
        EquipmentSlot slot=type==1?((ArmorItem)s.getItem()).getEquipmentSlot():type==4?EquipmentSlot.OFFHAND:EquipmentSlot.MAINHAND;
        boolean weapon=type==2||type==3||type==8||type==11;
        if(type!=0 && type!=1 && type!=4 && !weapon)return false;
        if(type!=0 && (!mob.getItemBySlot(slot).isEmpty() || weapon && mob.isWandCasterSetup()))return false;
        for(int i=0;i<mob.getActiveStorageSize();i++){
            var stored=mob.getServantStorage().getItem(i);if(stored.isEmpty())continue;
            if(type==0 && safeFood(mob,stored) || type==1 && stored.getItem() instanceof ArmorItem armor && armor.getEquipmentSlot()==slot
                    || type==4 && PlayerMobServant.isShieldItem(stored))return false;
            if(weapon){int t=type(mob,stored);if(t==2||t==3||t==8||t==11)return false;}
        }
        return true;
    }
}
