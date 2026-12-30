package cn.blockforge.generated.goetysupreme.compat;

import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting.FocusEntry;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting.FocusSource;
import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.items.magic.IWand;
import java.lang.reflect.Method;
import java.util.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;

/** 只读取仆从当前真实生效的物品，不借主人的装备，也不写入物品栏。 */
public final class LadderEquipment {
    private LadderEquipment(){}
    private record Provider(Method available,Method items,Method sync){}
    private static final ClassValue<Optional<Provider>> PROVIDERS=new ClassValue<>(){
        @Override protected Optional<Provider> computeValue(Class<?> type){
            try{
                Class<?> api=Class.forName("com.mc_xiaoming.GoetyLadder.api.magic.ISpellProvider",false,type.getClassLoader());
                if(!api.isAssignableFrom(type))return Optional.empty();
                return Optional.of(new Provider(api.getMethod("isSpellSourceAvailable",ItemStack.class,LivingEntity.class),
                        api.getMethod("getProvidedFocusItems",ItemStack.class),api.getMethod("syncEnchantmentsToFocus",ItemStack.class,ItemStack.class)));
            }catch(ReflectiveOperationException|LinkageError e){return Optional.empty();}
        }
    };
    private record Virtual(ItemStack source,ItemStack focus) implements FocusSource {
        public ItemStack get(){return focus;}
        public void set(ItemStack ignored){}
    }
    private record Snapshot(int tick,List<Virtual> entries){}
    private static final Map<PlayerMobServant,Snapshot> CACHE=Collections.synchronizedMap(new WeakHashMap<>());
    private static List<Virtual> scan(PlayerMobServant mob){
        var result=new LinkedHashMap<Item,Virtual>();
        for(var slot:EquipmentSlot.values())collect(mob,mob.getItemBySlot(slot),result);
        CuriosApi.getCuriosInventory(mob).ifPresent(inv->{
            var equipment=inv.getEquippedCurios();
            for(int i=0;i<equipment.getSlots();i++)collect(mob,equipment.getStackInSlot(i),result);
        });
        return List.copyOf(result.values());
    }
    private static void collect(PlayerMobServant mob,ItemStack stack,Map<Item,Virtual> result){
        if(stack.isEmpty())return;
        provide(mob,stack,result);
        if(stack.getItem() instanceof IWand){var focus=IWand.getFocus(stack);if(focus!=null&&!focus.isEmpty())provide(mob,focus,result);}
    }
    private static void provide(PlayerMobServant mob,ItemStack source,Map<Item,Virtual> result){
        Item item=source.getItem();var api=PROVIDERS.get(item.getClass()).orElse(null);
        if(api==null)return;
        try{
            if(!Boolean.TRUE.equals(api.available.invoke(item,source,mob)))return;
            if(api.items.invoke(item,source) instanceof List<?> items)for(Object value:items){
                if(value instanceof Item focus && focus instanceof IFocus && !result.containsKey(focus)){
                    var temporary=new ItemStack(focus);api.sync.invoke(item,source,temporary);
                    result.put(focus,new Virtual(source,temporary));
                }
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){/* 不支持非玩家的装备不参与候选。 */}
    }
    public static void append(PlayerMobServant mob,ItemStack wand,List<FocusEntry> result){
        if(!ModList.get().isLoaded("goety_ladder") || mob.level().isClientSide)return;
        var data=CACHE.get(mob);
        if(data==null||data.tick!=mob.tickCount){data=new Snapshot(mob.tickCount,scan(mob));CACHE.put(mob,data);}
        for(var v:data.entries){
            if(result.stream().anyMatch(e->e.item()==v.focus.getItem()))continue;
            var spell=((IFocus)v.focus.getItem()).getSpell();if(spell==null)continue;
            var entry=new FocusEntry(v.focus,spell,v,false,-1,wand);
            if(entry.enabled())result.add(entry);
        }
    }
    public static boolean virtual(FocusSource source){return source instanceof Virtual;}
    public static boolean valid(PlayerMobServant mob,ItemStack focus){
        if(!ModList.get().isLoaded("goety_ladder"))return false;
        return scan(mob).stream().anyMatch(v->ItemStack.isSameItemSameTags(v.focus,focus));
    }
}
