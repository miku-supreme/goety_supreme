package cn.blockforge.generated.goetysupreme.compat;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import cn.blockforge.generated.goetysupreme.compat.BerserkJadeClientProvider;
import cn.blockforge.generated.goetysupreme.compat.JerotesJadeCompat;
import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.entity.MagmaGolem;
import cn.blockforge.generated.goetysupreme.compat.MagmaGolemJadeClientProvider;
import cn.blockforge.generated.goetysupreme.compat.MagmaGolemJadePlugin;
import cn.blockforge.generated.goetysupreme.entity.MutantZombieServant;
import cn.blockforge.generated.goetysupreme.entity.SedimentLordServant;
import cn.blockforge.generated.goetysupreme.entity.SerponCombatExecuter;

@WailaPlugin
public class MagmaGolemJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(MagmaGolemJadeClientProvider.INSTANCE, MagmaGolem.class);
        if(MutantMonstersCompat.isLoaded()) MutantHooks.register(registration);
        // 杰罗特斯联动必须惰性调用：JerotesJadeCompat 内部引用了 jerotes 的 InventoryEntity，
        // 没装杰罗特斯时直接调它会抛 NoClassDefFoundError，整个 Jade 插件加载失败 ——
        // 游戏里的表现就是 Jade 显示「发生错误，请反馈至 …」。
        if (JerotesVillageCompat.isJerotesVillageLoaded()) {
            JerotesHooks.register(registration);
        }
    }

    /** 两组可选模组分别延迟链接，允许单独安装。 */
    private static final class MutantHooks {
        static void register(IWailaClientRegistration registration){
            registration.registerEntityComponent(BerserkJadeClientProvider.INSTANCE,MutantZombieServant.class);
            registration.registerEntityComponent(MutantLivesJade.INSTANCE,MutantZombieServant.class);
            registration.registerEntityComponent(MutantLivesJade.INSTANCE,fuzs.mutantmonsters.world.entity.mutant.MutantZombie.class);
        }
    }
    private static final class JerotesHooks {
        private static void register(IWailaClientRegistration registration) {
            registration.registerEntityComponent(BerserkJadeClientProvider.INSTANCE,SedimentLordServant.class);
            JerotesJadeCompat.registerSerponCombatExecuter(registration);
        }
    }
}
