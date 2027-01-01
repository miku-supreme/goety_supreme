package cn.blockforge.generated.goetysupreme.compat;

import cn.blockforge.generated.goetysupreme.entity.MutantZombieServant;
import fuzs.mutantmonsters.world.entity.mutant.MutantZombie;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

enum MutantLivesJade implements IEntityComponentProvider {
    INSTANCE;
    private static final ResourceLocation UID=new ResourceLocation("goety_supreme","mutant_lives");
    @Override public ResourceLocation getUid(){return UID;}
    @Override public void appendTooltip(ITooltip tip, EntityAccessor accessor, IPluginConfig config){
        int remaining,total;
        if(accessor.getEntity() instanceof MutantZombieServant servant){
            remaining=servant.getLives();total=servant.totalLives();
        }else if(accessor.getEntity() instanceof MutantZombie wild){
            remaining=wild.getLives();
            // Mutant Monsters 的 defineSynchedData 将野生个体 LIVES 初始化为 3。
            total=Math.max(3,remaining);
        }else return;
        if(total>0)tip.add(Component.translatable("jade.goety_supreme.remaining_lives",remaining,total));
    }
}
