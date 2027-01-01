package cn.blockforge.generated.goetysupreme.util;

import java.util.ArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;

/** 只认相应仪式的实际产物，不给聚晶、刷怪蛋和普通转化补发装备。 */
public final class RitualGear {
    private static final String KEY="SupremeRitualEquipment";
    private RitualGear(){}
    public static void record(Entity entity,ResourceLocation recipe){
        if(!(entity instanceof Mob mob) || mob.level().isClientSide || recipe==null || !recipe.getNamespace().equals("goety_supreme"))return;
        var id=ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if(id==null || !id.getNamespace().equals("goety_supreme"))return;
        String role=id.getPath().replaceFirst("_servant$","");
        if(!recipe.getPath().equals("ritual_summon_"+role))return;
        switch(role){
            case "flamoar","serpon_rioter","serpon_pioneer","sediment_soul_stabilizer",
                 "second_rounder_animated_armor","serpon_colonial_soldier","serpon_intruder",
                 "serpon_flame_wizard","sediment_guard","heavy_armored_sediment_guard" -> {}
            default -> {return;}
        }
        // convert_tamed 不调用 convertNewEquipment。仅在这次转化时补齐空手，
        // 不覆盖继承物品，也不在读档、换刀或死亡时凭空补发。
        if(role.equals("flamoar")){
            var blade=ForgeRegistries.ITEMS.getValue(new ResourceLocation("jerotesvillage","flamoar_scimitar"));
            if(blade!=null)for(var hand:new EquipmentSlot[]{EquipmentSlot.MAINHAND,EquipmentSlot.OFFHAND}){
                if(!mob.getItemBySlot(hand).isEmpty())continue;
                mob.setItemSlot(hand,new ItemStack(blade));mob.setDropChance(hand,0F);
            }
        }
        var data=new CompoundTag();data.putString("Role",role);
        for(var slot:EquipmentSlot.values()){
            var actual=mob.getItemBySlot(slot);
            if(eligible(actual))data.putString(slot.getName(),ForgeRegistries.ITEMS.getKey(actual.getItem()).toString());
        }
        mob.getPersistentData().put(KEY,data);
    }
    public static void replaced(Mob mob,EquipmentSlot slot){
        if(mob.getPersistentData().contains(KEY))mob.getPersistentData().getCompound(KEY).remove(slot.getName());
    }
    private static boolean eligible(ItemStack item){
        return !item.isEmpty() && !FocusIssued.locked(item) && !RingServantGear.isRingGear(item);
    }
    private static boolean original(Mob mob,CompoundTag data,EquipmentSlot slot){
        var item=mob.getItemBySlot(slot);
        return eligible(item) && data.getString(slot.getName()).equals(String.valueOf(ForgeRegistries.ITEMS.getKey(item.getItem())));
    }
    private static void take(Mob mob,EquipmentSlot slot){
        var actual=mob.getItemBySlot(slot);
        if(!eligible(actual))return;
        mob.setItemSlot(slot,ItemStack.EMPTY);
        if(EnchantmentHelper.hasVanishingCurse(actual))return;
        actual.removeTagKey("SerponIssued");actual.removeTagKey("SerponGiven");
        mob.spawnAtLocation(actual);
    }
    public static void settle(Mob mob,DamageSource source){
        var root=mob.getPersistentData();
        if(!root.contains(KEY) || mob.level().isClientSide || ProjectionGuard.is(mob)
                || source.is(com.Polarice3.Goety.utils.ModDamageSource.DISMISSED))return;
        var data=root.getCompound(KEY);root.remove(KEY);
        var main=EquipmentSlot.MAINHAND;
        switch(data.getString("Role")){
            case "flamoar" -> {
                for(var slot:new EquipmentSlot[]{main,EquipmentSlot.OFFHAND}){
                    var id=ForgeRegistries.ITEMS.getKey(mob.getItemBySlot(slot).getItem());
                    if("jerotesvillage:flamoar_scimitar".equals(String.valueOf(id)))take(mob,slot);
                }
            }
            case "serpon_rioter" -> {
                for(var slot:new EquipmentSlot[]{main,EquipmentSlot.OFFHAND})
                    if(cn.blockforge.generated.goetysupreme.entity.AbstractJerotesServant.isGiveableWeapon(mob.getItemBySlot(slot)))take(mob,slot);
            }
            case "serpon_pioneer" -> {
                for(var slot:new EquipmentSlot[]{main,EquipmentSlot.HEAD,EquipmentSlot.CHEST})if(original(mob,data,slot))take(mob,slot);
            }
            case "sediment_soul_stabilizer" -> {if(original(mob,data,main))take(mob,main);}
            default -> {
                if(original(mob,data,main))take(mob,main);
                var armor=new ArrayList<EquipmentSlot>();
                for(var slot:EquipmentSlot.values())if(slot.getType()==EquipmentSlot.Type.ARMOR && original(mob,data,slot))armor.add(slot);
                for(int i=0;i<2 && !armor.isEmpty();i++)take(mob,armor.remove(mob.getRandom().nextInt(armor.size())));
                // 剩余配发盔甲不再参与原版概率掉落；玩家替换槽交还原逻辑。
                for(var slot:armor)mob.setItemSlot(slot,ItemStack.EMPTY);
            }
        }
    }
}
