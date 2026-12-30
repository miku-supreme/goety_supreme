package cn.blockforge.generated.goetysupreme.focus;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.magic.ISpell;
import com.google.gson.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import static cn.blockforge.generated.goetysupreme.focus.FocusProfile.*;

/** 注意：数据包只能提供声明式信息，不加载包中指定的任意类，也不能解除危险分支保护。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class FocusProfiles {
    private FocusProfiles(){}
    private record Key(String id,Class<?> impl){}
    private record Rule(String kind,String match,JsonObject json,String source){}
    private record Index(Map<Class<?>,FocusProfile> auto,List<Rule> rules,Map<Key,FocusProfile> resolved){}
    private static Index empty(){return new Index(Map.of(),List.of(),new ConcurrentHashMap<>());}
    private static volatile Index index=empty();
    private static final FocusProfile UNKNOWN=new FocusProfile(Set.of(),Target.UNKNOWN,Shape.UNKNOWN,Mode.NORMAL,"",null,null,Set.of(),"无类信息");
    static FocusProfile automatic(ISpell spell){return index.auto.getOrDefault(spell.getClass(),UNKNOWN);}
    public static FocusProfile get(String id,ISpell spell){
        if(spell==null)return UNKNOWN;
        Index snapshot=index;
        var key=new Key(id,spell.getClass());
        return snapshot.resolved.computeIfAbsent(key,k->resolve(snapshot,k));
    }
    private static boolean family(Class<?> type,String match){
        if(type==null)return false;
        if(type.getName().equals(match))return true;
        for(var it:type.getInterfaces())if(family(it,match))return true;
        return family(type.getSuperclass(),match);
    }
    private static FocusProfile resolve(Index snapshot,Key key){
        FocusProfile p=cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting.knownProfile(
                key.id,key.impl,snapshot.auto.getOrDefault(key.impl,UNKNOWN));
        if(key.id.equals(cn.blockforge.generated.goetysupreme.compat.LadderCannon.ID)
                && cn.blockforge.generated.goetysupreme.compat.LadderCannon.supports(key.impl))
            p=cn.blockforge.generated.goetysupreme.compat.LadderCannon.profile(p);
        if(cn.blockforge.generated.goetysupreme.compat.LadderPassives.supports(key.id,key.impl))
            p=cn.blockforge.generated.goetysupreme.compat.LadderPassives.profile(p);
        p=cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.profile(key.id,key.impl,p);
        for(Rule r:snapshot.rules){
            boolean matches=switch(r.kind){
                case "focus"->key.id.equals(r.match);
                case "spell"->key.impl.getName().equals(r.match);
                default->family(key.impl,r.match);
            };
            if(matches)p=override(p,r);
        }
        return p;
    }
    private static Double number(JsonObject o,String field,Double fallback){
        if(!o.has(field))return fallback;
        double n=o.get(field).getAsDouble();
        if(!Double.isFinite(n)||n<=0)throw new IllegalArgumentException(field);
        return n;
    }
    private static FocusProfile override(FocusProfile p,Rule r){
        var o=r.json;
        Set<Role> roles=p.roles();
        if(o.has("roles")){
            roles=EnumSet.noneOf(Role.class);
            for(var v:o.getAsJsonArray("roles"))roles.add(Role.valueOf(v.getAsString().toUpperCase(Locale.ROOT)));
        }
        var target=o.has("target")?Target.valueOf(o.get("target").getAsString().toUpperCase(Locale.ROOT)):p.target();
        var shape=o.has("shape")?Shape.valueOf(o.get("shape").getAsString().toUpperCase(Locale.ROOT)):p.shape();
        String block=p.blocked();
        if(block.startsWith("须核对") && target!=Target.UNKNOWN && shape!=Shape.UNKNOWN && o.has("roles"))block="";
        if(o.has("disabled") && o.get("disabled").getAsBoolean())block="数据包禁用";
        return new FocusProfile(roles,target,shape,p.mode(),block,number(o,"range",p.range()),number(o,"radius",p.radius()),p.evidence(),r.source);
    }
    private static List<Rule> parse(Map<ResourceLocation,JsonElement> resources){
        List<Rule> rules=new ArrayList<>();
        var kinds=List.of("family","spell","focus");
        for(var entry:new TreeMap<>(resources).entrySet()){
            var root=entry.getValue();
            Iterable<JsonElement> values=root.isJsonArray()?root.getAsJsonArray():List.of(root);
            for(var value:values){
                JsonObject o=value.getAsJsonObject();
                var selectors=kinds.stream().filter(o::has).toList();
                if(selectors.size()!=1)throw new JsonParseException("聚晶规则需要唯一选择器："+entry.getKey());
                String kind=selectors.get(0),match=o.get(kind).getAsString();
                if(match.isBlank() || kind.equals("focus")&&ResourceLocation.tryParse(match)==null)throw new JsonParseException("聚晶选择器无效："+entry.getKey());
                var rule=new Rule(kind,match,o,entry.getKey().toString());
                override(UNKNOWN,rule);
                rules.add(rule);
            }
        }
        rules.sort(Comparator.comparingInt(r->kinds.indexOf(r.kind)));
        return List.copyOf(rules);
    }
    @SubscribeEvent public static void reload(AddReloadListenerEvent event){
        event.addListener(new SimpleJsonResourceReloadListener(new Gson(),"focus_profiles"){
            @Override protected void apply(Map<ResourceLocation,JsonElement> data,ResourceManager manager,ProfilerFiller profiler){
                index=new Index(index.auto,parse(data),new ConcurrentHashMap<>());
            }
        });
    }
    @SubscribeEvent public static void warm(ServerStartedEvent event){
        Map<Class<?>,FocusProfile> auto=new HashMap<>();
        var analyzer=new FocusAnalyzer(path->FocusProfiles.class.getClassLoader().getResourceAsStream(path));
        int errors=0;
        for(Item item:ForgeRegistries.ITEMS.getValues())if(item instanceof IFocus focus){
            try{
                var spell=focus.getSpell();
                if(spell!=null)auto.computeIfAbsent(spell.getClass(),type->analyzer.analyze(type.getName()));
            }catch(RuntimeException|LinkageError e){
                errors++;
                com.mojang.logging.LogUtils.getLogger().warn("无法预读聚晶 {}：{}",ForgeRegistries.ITEMS.getKey(item),e.toString());
            }
        }
        index=new Index(Map.copyOf(auto),index.rules,new ConcurrentHashMap<>());
        com.mojang.logging.LogUtils.getLogger().info("至高聚晶档案：实现类 {}，覆盖规则 {}，预读异常 {}",auto.size(),index.rules.size(),errors);
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event){index=empty();}
}
