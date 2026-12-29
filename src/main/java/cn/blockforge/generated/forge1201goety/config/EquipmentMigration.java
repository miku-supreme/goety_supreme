package cn.blockforge.generated.goetysupreme.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import net.minecraftforge.common.ForgeConfigSpec;
import java.nio.file.*;
import java.io.IOException;
import java.util.List;

/** 必须早于 Forge 自动修正，否则平铺的旧键会被当作未知键清掉。 */
public final class EquipmentMigration {
    private EquipmentMigration(){}
    public static void beforeRegistration(Path dir,ForgeConfigSpec spec){
        migrate(dir.resolve("servants.toml"),"player_mob_servant",spec);
        migrate(dir.resolve("mobs.toml"),"prison_guard",spec);
    }
    private static void migrate(Path path,String section,ForgeConfigSpec spec){
        if(!Files.isRegularFile(path))return;
        try(var file=CommentedFileConfig.builder(path).sync().build()){
            file.load();
            if(!(file.get(section) instanceof CommentedConfig old))return;
            if(section.equals("prison_guard")){
                if(old.contains("equipment_revision"))return;
                if(old.get("max_health") instanceof Number n && n.doubleValue()==48D)old.set("max_health",60D);
                if(old.get("attack_damage") instanceof Number n && n.doubleValue()==9D)old.set("attack_damage",12D);
                old.set("equipment_revision",80);
            }else{
                UnmodifiableConfig schema=spec.getValues().get(section);
                if(!move(old,schema,"" ) && !old.contains("Force Items Spawn") && !old.contains("Spawn Items"))return;
                if(Boolean.TRUE.equals(old.get("slim_arms")))old.set("appearance.model","SLIM");
                String prefix="starting_equipment.";
                if(old.get("Offhand Spawn Chance") instanceof Number chance && !old.contains(prefix+"shield_chance"))
                    old.set(prefix+"shield_chance",(int)Math.round(Math.max(0,Math.min(1,chance.doubleValue()))*100));
                custom(old,"Spawn Items",prefix+"custom_mainhand",PlayerMobServantConfig.DEFAULT_SPAWN_ITEMS);
                custom(old,"Spawn Items Offhand",prefix+"custom_offhand",PlayerMobServantConfig.DEFAULT_SPAWN_ITEMS_OFFHAND);
                if(!old.contains("debug.battle_diagnostics"))old.set("debug.battle_diagnostics",false);
                for(String k:List.of("slim_arms","Force Items Spawn","Offhand Spawn Chance","Offhand Spawn Difficulty","Spawn Items","Spawn Items Offhand","battle_diagnostics"))old.remove(k);
            }
            Path backup=path.resolveSibling(path.getFileName()+".pre80.bak");
            if(!Files.exists(backup))Files.copy(path,backup);
            file.save();
        }catch(IOException|RuntimeException ex){throw new IllegalStateException("无法安全迁移 "+path+"，请检查配置及备份",ex);}
    }
    private static void custom(CommentedConfig c,String old,String dest,List<String> defaults){
        if(c.get(old) instanceof List<?> list && !defaults.equals(list) && !c.contains(dest)){
            c.set(dest,list);
            if(list.isEmpty())c.set("starting_equipment."+(old.endsWith("Offhand")?"shield_chance":"weapon_chance"),0);
        }
    }
    private static boolean move(CommentedConfig root,UnmodifiableConfig schema,String prefix){
        boolean changed=false;
        for(var e:schema.entrySet()){
            String key=e.getKey(),dest=prefix+key;
            if(e.getValue() instanceof UnmodifiableConfig child)changed|=move(root,child,dest+".");
            else if(!prefix.isEmpty() && !key.equals("battle_diagnostics") && root.contains(key)){
                Object value=root.remove(key);
                if(!root.contains(dest))root.set(dest,value);
                changed=true;
            }
        }
        return changed;
    }
}
