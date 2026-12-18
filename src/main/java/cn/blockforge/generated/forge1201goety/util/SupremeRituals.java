package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.common.ritual.ModRitualFactory;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import cn.blockforge.generated.goetysupreme.entity.AbstractSedimentServant;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.LichCheckRitual;
import cn.blockforge.generated.goetysupreme.entity.NamelessWitherRitual;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobSummonRitual;
import cn.blockforge.generated.goetysupreme.entity.SedimentWeaponRitual;
import cn.blockforge.generated.goetysupreme.util.SupremeRituals;

public final class SupremeRituals {

    private static final ResourceLocation RITUAL_REGISTRY =
            ResourceLocation.fromNamespaceAndPath("goety", "ritual_factory");

    public static final DeferredRegister<ModRitualFactory> RITUALS =
            DeferredRegister.create(RITUAL_REGISTRY, GeneratedMod.MOD_ID);

    public static final RegistryObject<ModRitualFactory> SUMMON_PLAYER_MOB =
            RITUALS.register("summon_player_mob", () -> new ModRitualFactory(PlayerMobSummonRitual::new));

    public static final RegistryObject<ModRitualFactory> SUMMON_SEDIMENT_WEAPON =
            RITUALS.register("summon_sediment_weapon",
                    () -> new ModRitualFactory(SedimentWeaponRitual::new));

    public static final RegistryObject<ModRitualFactory> LICH_CHECK =
            RITUALS.register("lich_check",
                    () -> new ModRitualFactory(LichCheckRitual::new));

    public static final RegistryObject<ModRitualFactory> NAMELESS_WITHER =
            RITUALS.register("nameless_wither",
                    () -> new ModRitualFactory(NamelessWitherRitual::new));

    /**
     * 带「转换目标必须在场」前置检查的转换仪式。
     *
     * <p>Goety 的实体检查排在 {@code research == forbidden} 分支之后，research 是
     * forbidden 的转换仪式会绕过它、开局后吞材料；这两个类型把检查搬进
     * {@code isValid}，开始前就拦住。</p>
     */
    public static final RegistryObject<ModRitualFactory> CONVERT_TAMED_CHECKED =
            RITUALS.register("convert_tamed_checked",
                    () -> new ModRitualFactory(
                            r -> new cn.blockforge.generated.goetysupreme.entity.CheckedConvertRitual(r, true, false)));

    public static final RegistryObject<ModRitualFactory> CONVERT_COMPLETE_TAMED_CHECKED =
            RITUALS.register("convert_complete_tamed_checked",
                    () -> new ModRitualFactory(
                            r -> new cn.blockforge.generated.goetysupreme.entity.CheckedConvertRitual(r, true, true)));

    public static final RegistryObject<ModRitualFactory> MAX_NECROMANCER =
            RITUALS.register("max_necromancer", () -> new ModRitualFactory(
                    r -> new cn.blockforge.generated.goetysupreme.entity.CheckedConvertRitual(r,true,true)));

    public static final RegistryObject<ModRitualFactory> SOAR_WING_CONVERT =
            RITUALS.register("soar_wing_convert",
                    () -> new ModRitualFactory(
                            cn.blockforge.generated.goetysupreme.entity.SoarWingConvertRitual::new));

    private SupremeRituals() {
    }
}
