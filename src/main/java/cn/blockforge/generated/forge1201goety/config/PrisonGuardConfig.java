package cn.blockforge.generated.goetysupreme.config;

import net.minecraftforge.common.ForgeConfigSpec.*;

public final class PrisonGuardConfig {
    public static DoubleValue HEALTH, ARMOR, TOUGHNESS, RESISTANCE, SPEED, DAMAGE;
    public static IntValue COOLDOWN, LIMIT, CHANCE, LIFE;
    static void build(Builder b){
        b.push("prison_guard");
        b.defineInRange("equipment_revision",80,80,Integer.MAX_VALUE);
        HEALTH=b.defineInRange("max_health",60D,1D,Double.MAX_VALUE);
        ARMOR=b.defineInRange("armor",15D,0D,Double.MAX_VALUE);
        TOUGHNESS=b.defineInRange("armor_toughness",6D,0D,Double.MAX_VALUE);
        RESISTANCE=b.defineInRange("knockback_resistance",1D,0D,1D);
        SPEED=b.defineInRange("movement_speed",0.33D,0D,Double.MAX_VALUE);
        DAMAGE=b.defineInRange("attack_damage",12D,0D,Double.MAX_VALUE);
        COOLDOWN=b.defineInRange("whistle_cooldown",400,0,Integer.MAX_VALUE);
        LIMIT=b.defineInRange("guard_health_limit",35,1,Integer.MAX_VALUE);
        CHANCE=b.defineInRange("guard_capture_percent",20,0,100);
        LIFE=b.defineInRange("guard_life_percent",25,1,100);
        b.pop();
    }
}
