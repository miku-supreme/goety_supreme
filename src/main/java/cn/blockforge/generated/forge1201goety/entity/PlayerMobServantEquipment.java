package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig;
import static cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig.*;
import cn.blockforge.generated.goetysupreme.util.RingServantGear;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.items.curios.AbyssRobeItem;
import com.Polarice3.Goety.common.items.curios.MagicCrownItem;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import top.theillusivec4.curios.api.CuriosApi;

/** 只在初次生成时结算。配置重载只丢弃抽签表，绝不重置已发放装备。 */
final class PlayerMobServantEquipment {
    private final PlayerMobServant mob;
    private boolean equipmentConfigured;
    PlayerMobServantEquipment(PlayerMobServant mob){this.mob=mob;}
    boolean isConfigured(){return equipmentConfigured;}

    private record Pool(List<WeightedItem> entries,long total){
        static Pool of(List<? extends String> raw,boolean items){
            var list=raw.stream().map(PlayerMobServantConfig::parseWeightedItem).filter(Objects::nonNull)
                    .filter(w->!items || BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(w.itemId()))).toList();
            return new Pool(list,list.stream().mapToLong(WeightedItem::weight).sum());
        }
        String draw(RandomSource random){
            if(total<=0)return "";
            long ticket=Math.floorMod(random.nextLong(),total);
            for(var w:entries)if((ticket-=w.weight())<0)return w.itemId();
            throw new IllegalStateException("装备权重与总和不匹配");
        }
    }
    private record Tables(Pool weapon,Pool material,Pool set,Pool armor,Pool main,Pool off){
        static Tables load(){return new Tables(Pool.of(WEAPONS.get(),false),Pool.of(MATERIALS.get(),false),
                Pool.of(ARMOR_SETS.get(),false),Pool.of(ARMOR_MATERIALS.get(),false),
                Pool.of(mainhandItems(),true),Pool.of(offhandItems(),true));}
    }
    private static volatile Tables cached;
    private static Tables tables(){
        Tables t=cached;
        if(t==null)cached=t=Tables.load();
        return t;
    }
    static void invalidate(){cached=null;}
    private static ItemStack stack(String name){
        if(name.isEmpty())return ItemStack.EMPTY;
        Item item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(name));
        return item==Items.AIR?ItemStack.EMPTY:new ItemStack(item);
    }
    private static int abyssChance(Player player){
        if(player==null)return 0;
        int count=CuriosApi.getCuriosInventory(player).map(inv->inv.findCurios(s->
                s.getItem() instanceof AbyssRobeItem || s.getItem() instanceof MagicCrownItem crown
                && crown.spellType==SpellType.ABYSS).size()).orElse(0);
        return Math.min(ABYSS_CAP.get(),count*ABYSS_CHANCE.get());
    }
    void populateDefaultWeapons(RandomSource random,DifficultyInstance difficulty){
        if(equipmentConfigured)return;
        equipmentConfigured=true;
        Player owner=RingServantGear.ownerChainPlayer(mob);
        boolean upgraded=RingServantGear.ringScopeApplies(mob);
        Tables t=tables();
        if(!RingServantGear.wearsAnyArmor(mob)){
            if(upgraded)RingServantGear.rollRingArmorOnly(mob,random);
            else if(mob.canSpawnArmor() && !RingServantGear.handles(RingServantGear.ringOf(owner)))
                mob.spawnArmor(random); // 锻造之戒仍走 Goety 四次抽取及原归一化注入。
            else ordinaryArmor(random,t);
        }
        if(mob.getMainHandItem().isEmpty() && random.nextInt(100)<WEAPON_CHANCE.get()){
            ItemStack weapon;
            if(random.nextInt(100)<abyssChance(owner))weapon=new ItemStack(Items.TRIDENT);
            else if(t.main.total>0)weapon=stack(t.main.draw(random));
            else {
                String type=t.weapon.draw(random);
                if(type.equals("sword") || type.equals("axe")){
                    String material=upgraded?RingServantGear.rollPlayerMaterial(random,owner):t.material.draw(random);
                    weapon=stack(material+"_"+type);
                    if(upgraded)RingServantGear.markRingGear(weapon);
                }else weapon=stack(type);
            }
            equip(EquipmentSlot.MAINHAND,weapon);
        }
        ItemStack held=mob.getMainHandItem();
        if(!mob.getOffhandItem().isEmpty() || !(PlayerMobServant.isMeleeWeapon(held)||PlayerMobServant.isTridentLike(held)))return;
        if(upgraded) equip(EquipmentSlot.OFFHAND,new ItemStack(Items.SHIELD));
        else if(random.nextInt(100)<SHIELD_CHANCE.get())
            equip(EquipmentSlot.OFFHAND,t.off.total>0?stack(t.off.draw(random)):new ItemStack(Items.SHIELD));
    }
    private void ordinaryArmor(RandomSource random,Tables t){
        String set=t.set.draw(random);
        if(set.equals("none"))return;
        String prefix=t.armor.draw(random)+"_";
        if(!set.equals("chestplate"))equip(EquipmentSlot.HEAD,stack(prefix+"helmet"));
        if(!set.equals("helmet"))equip(EquipmentSlot.CHEST,stack(prefix+"chestplate"));
        if(set.equals("full")){
            equip(EquipmentSlot.LEGS,stack(prefix+"leggings"));
            equip(EquipmentSlot.FEET,stack(prefix+"boots"));
        }
    }
    private void equip(EquipmentSlot slot,ItemStack stack){
        if(stack.isEmpty()||!mob.getItemBySlot(slot).isEmpty())return;
        mob.setItemSlot(slot,stack);
        mob.setDropChance(slot,0F);
    }
}
