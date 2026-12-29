package cn.blockforge.generated.goetysupreme.focus;

import java.util.Set;

/** 不持有物品栈、世界、施法者或动态附魔。战术标签可以并存，距离未知不表示无限。 */
public record FocusProfile(Set<Role> roles, Target target, Shape shape, Mode mode, String blocked,
                           Double range, Double radius, Set<String> evidence, String source) {
    public enum Role { DAMAGE, DRAIN, HEAL, BUFF, DEBUFF, CONTROL, SUMMON, SHIELD, DISPLACEMENT, CHARGE, UTILITY, PASSIVE }
    public enum Target { SELF, ALLY, ENEMY, GROUND, NONE, UNKNOWN }
    public enum Shape { SELF_AREA, LOCK, RAY, PROJECTILE, CONE, GROUND, TOUCH, CHAIN, NONE, UNKNOWN }
    public enum Mode { NORMAL, CHANNEL, STAGED, TOGGLE }
    public FocusProfile {
        roles=Set.copyOf(roles);
        evidence=Set.copyOf(evidence);
    }
    public boolean has(Role role){return roles.contains(role);}
    public boolean usable(){
        if(!blocked.isEmpty() || roles.isEmpty() || has(Role.PASSIVE) || has(Role.UTILITY))return false;
        if(has(Role.DAMAGE) && (shape==Shape.UNKNOWN || shape==Shape.NONE || target!=Target.ENEMY))return false;
        return !has(Role.DEBUFF) || target==Target.ENEMY && shape!=Shape.UNKNOWN;
    }
    public String reason(){
        if(!blocked.isEmpty())return blocked;
        if(roles.isEmpty())return "未判明用途";
        if(!usable())return has(Role.UTILITY)||has(Role.PASSIVE)?"非主动战斗聚晶":"缺少有效的目标或空间规则";
        return "可进入战术判断";
    }
}
