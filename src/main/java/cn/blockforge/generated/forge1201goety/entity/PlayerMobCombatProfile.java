package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.util.*;
import net.minecraft.world.item.*;

/** 职责只看携带的法术，不因冷却或临时收杖改变。 */
public record PlayerMobCombatProfile(boolean mainWand, boolean support, boolean caster, boolean area,
                                     boolean melee, boolean ranged, boolean sword, boolean shield) {
    public static boolean ranged(ItemStack s) {
        return s.getItem() instanceof BowItem || s.getItem() instanceof CrossbowItem || PlayerMobServant.isTridentLike(s);
    }
    public static boolean utility(PlayerMobWandCasting.FocusEntry e) {
        return !e.isSummon() && (e.isControl() || e.isUtility() || e.isSelfBuff() || e.isDisplacement()
                || e.isHeal() || e.isCharge() || e.isChill() || e.isWeakening() || e.isNecroShield());
    }
    static PlayerMobCombatProfile inspect(PlayerMobServant m) {
        boolean main=m.hasArcaneScroll() && m.isWandInMainHand();
        boolean off=m.hasArcaneScroll() && (GoetyStaffGuard.isGoetyStaff(m.getOffhandItem())
                || m.meleeWandStashed && !m.meleeWandStack().isEmpty());
        boolean any=false, output=false, area=false;
        if(main || off) for(var wand:PlayerMobWandArsenal.wands(m)) {
            for(var e:PlayerMobWandCasting.catalog(m,wand)) {
                any=true;
                if(!utility(e)) { output=true;area|=e.isAoe() && !m.isWandFocusOnCooldown(e.itemId()); }
            }
        }
        boolean melee=false,ranged=false,sword=false,shield=PlayerMobServant.isShieldItem(m.getOffhandItem());
        for(int i=-1;i<m.getActiveStorageSize();i++) {
            ItemStack s=i<0?m.getMainHandItem():m.getServantStorage().getItem(i);
            if(s.isEmpty())continue;
            melee|=PlayerMobServant.isMeleeWeapon(s) || PlayerMobServant.isTridentLike(s);
            ranged|=ranged(s);sword|=s.is(net.minecraft.tags.ItemTags.SWORDS);
            shield|=off && PlayerMobServant.isShieldItem(s);
        }
        // 没有主手武器时，副手独杖也要负责走位；剑杖、弓杖才交由主武器接管。
        boolean soleWand=(main || off) && m.isPureWandCasterSetup();
        return new PlayerMobCombatProfile(main, !soleWand && off && any && !output, soleWand || off && output,
                area,melee,ranged,sword,shield && m.getShieldDisableTicks()==0);
    }
}
