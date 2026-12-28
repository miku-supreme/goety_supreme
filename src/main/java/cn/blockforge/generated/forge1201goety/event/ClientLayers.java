package cn.blockforge.generated.goetysupreme.event;

import com.Polarice3.Goety.client.render.IceSpikeRenderer;
import com.Polarice3.Goety.client.render.NecroBoltRenderer;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.golem.RedstoneMonstrosity;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CrossbowItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import cn.blockforge.generated.goetysupreme.model.AbominableSnowGolemModel;
import cn.blockforge.generated.goetysupreme.renderer.AncientSecondRounderArrowRenderer;
import cn.blockforge.generated.goetysupreme.renderer.AstralSkullParticle;
import cn.blockforge.generated.goetysupreme.model.BitterColdWindModel;
import cn.blockforge.generated.goetysupreme.renderer.BitterColdWindRenderer;
import cn.blockforge.generated.goetysupreme.renderer.BoneScoutArrowRenderer;
import cn.blockforge.generated.goetysupreme.renderer.BulgeBulletServantRenderer;
import cn.blockforge.generated.goetysupreme.model.BulgeServantModel;
import cn.blockforge.generated.goetysupreme.renderer.BulgeServantRenderer;
import cn.blockforge.generated.goetysupreme.event.ClientModEvents;
import cn.blockforge.generated.goetysupreme.renderer.CorrosiverBreathAreaRenderer;
import cn.blockforge.generated.goetysupreme.model.CorrosiverServantModel;
import cn.blockforge.generated.goetysupreme.renderer.CorrosiverServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.CorruptedLaserParticle;
import cn.blockforge.generated.goetysupreme.renderer.CryptIceStormRenderer;
import cn.blockforge.generated.goetysupreme.model.CryptNecromancerModel;
import cn.blockforge.generated.goetysupreme.model.HauntSoulBoltModel;
import cn.blockforge.generated.goetysupreme.renderer.CryptNecromancerRenderer;
import cn.blockforge.generated.goetysupreme.model.DoomFiveHeadSharkModel;
import cn.blockforge.generated.goetysupreme.renderer.DoomFiveHeadSharkRenderer;
import cn.blockforge.generated.goetysupreme.renderer.DroughtBlazeServantRenderer;
import cn.blockforge.generated.goetysupreme.model.DroughtFireballModel;
import cn.blockforge.generated.goetysupreme.renderer.DroughtFireballServantRenderer;
import cn.blockforge.generated.goetysupreme.model.DroughtWildfireServantModel;
import cn.blockforge.generated.goetysupreme.renderer.DroughtWildfireServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.EndermanServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.EnderStowawayServantRenderer;
import cn.blockforge.generated.goetysupreme.model.EngenderGolemServantModel;
import cn.blockforge.generated.goetysupreme.renderer.EnhancedWitherSkullRenderer;
import cn.blockforge.generated.goetysupreme.renderer.FieldShieldAuraParticle;
import cn.blockforge.generated.goetysupreme.util.FieldShieldAuraProvider;
import cn.blockforge.generated.goetysupreme.model.FlamoarServantModel;
import cn.blockforge.generated.goetysupreme.renderer.FlamoarServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.FlungBlockRenderer;
import cn.blockforge.generated.goetysupreme.model.FlyingFireballServantModel;
import cn.blockforge.generated.goetysupreme.renderer.FlyingFireballServantRenderer;
import cn.blockforge.generated.goetysupreme.model.FrostYetiServantModel;
import cn.blockforge.generated.goetysupreme.renderer.FrostYetiServantRenderer;
import cn.blockforge.generated.goetysupreme.model.FurnaceGolemModel;
import cn.blockforge.generated.goetysupreme.renderer.FurnaceGolemRenderer;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.renderer.GoetySkeletonServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.GoetyZombieServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.GreenFireRenderer;
import cn.blockforge.generated.goetysupreme.renderer.GreenSmithLaserRenderer;
import cn.blockforge.generated.goetysupreme.renderer.NamelessLaserRenderer;
import cn.blockforge.generated.goetysupreme.model.GreenSmithModel;
import cn.blockforge.generated.goetysupreme.renderer.GreenSmithRenderer;
import cn.blockforge.generated.goetysupreme.util.GuiItemRenderContext;
import cn.blockforge.generated.goetysupreme.entity.HeavyArmoredSedimentGuardServant;
import cn.blockforge.generated.goetysupreme.model.HorseServantModel;
import cn.blockforge.generated.goetysupreme.model.IceGolemServantModel;
import cn.blockforge.generated.goetysupreme.renderer.IceGolemServantRenderer;
import cn.blockforge.generated.goetysupreme.entity.IfritClone;
import cn.blockforge.generated.goetysupreme.model.IfritModel;
import cn.blockforge.generated.goetysupreme.renderer.IfritRenderer;
import cn.blockforge.generated.goetysupreme.renderer.InvisibleRenderer;
import cn.blockforge.generated.goetysupreme.renderer.IronGolemServantRenderer;
import cn.blockforge.generated.goetysupreme.model.IronTeethServantModel;
import cn.blockforge.generated.goetysupreme.renderer.IronTeethServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.JerotesShootRenderer;
import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.renderer.LightningBoltBeamRenderer;
import cn.blockforge.generated.goetysupreme.model.LightningWormBodyModel;
import cn.blockforge.generated.goetysupreme.renderer.LightningWormPartRenderer;
import cn.blockforge.generated.goetysupreme.model.LightningWormServantModel;
import cn.blockforge.generated.goetysupreme.renderer.LightningWormServantRenderer;
import cn.blockforge.generated.goetysupreme.model.MagmaGolemModel;
import cn.blockforge.generated.goetysupreme.renderer.MagmaGolemRenderer;
import cn.blockforge.generated.goetysupreme.renderer.MalignasaurBombRenderer;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.util.ModMenus;
import cn.blockforge.generated.goetysupreme.compat.MutantMonstersCompat;
import cn.blockforge.generated.goetysupreme.compat.MutantMonstersCompatManager;
import cn.blockforge.generated.goetysupreme.renderer.OceanCurrentBreathAreaRenderer;
import cn.blockforge.generated.goetysupreme.gui.PlayerMobServantInventoryScreen;
import cn.blockforge.generated.goetysupreme.model.PlayerMobServantModel;
import cn.blockforge.generated.goetysupreme.renderer.PlayerMobServantRenderer;
import cn.blockforge.generated.goetysupreme.util.PlayerMobServantSkinFolder;
import cn.blockforge.generated.goetysupreme.util.PlayerMobServantSkinLayers;
import cn.blockforge.generated.goetysupreme.model.PrimordierServantModel;
import cn.blockforge.generated.goetysupreme.renderer.PrimordierServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.PrismarineArrowRenderer;
import cn.blockforge.generated.goetysupreme.renderer.PrismarineBladeSlashRenderer;
import cn.blockforge.generated.goetysupreme.model.PrismarineSoldierModel;
import cn.blockforge.generated.goetysupreme.renderer.PrismarineSoldierRenderer;
import cn.blockforge.generated.goetysupreme.model.PrisonGolemModel;
import cn.blockforge.generated.goetysupreme.renderer.PrisonGolemRenderer;
import cn.blockforge.generated.goetysupreme.model.RagingMonstrosityModel;
import cn.blockforge.generated.goetysupreme.renderer.RagingMonstrosityRenderer;
import cn.blockforge.generated.goetysupreme.renderer.ReaperBladeRenderer;
import cn.blockforge.generated.goetysupreme.model.ReaperNecromancerModel;
import cn.blockforge.generated.goetysupreme.renderer.ReaperNecromancerRenderer;
import cn.blockforge.generated.goetysupreme.model.ReaperScytheModel;
import cn.blockforge.generated.goetysupreme.renderer.ReaperSpinRenderer;
import cn.blockforge.generated.goetysupreme.renderer.RoarWaveParticle;
import cn.blockforge.generated.goetysupreme.renderer.RoyalWarPythonPartRenderer;
import cn.blockforge.generated.goetysupreme.renderer.RoyalWarPythonRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SakuraSpiritRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SakuraSpiritSlashRenderer;
import cn.blockforge.generated.goetysupreme.renderer.ScaledSummonCircleRenderer;
import cn.blockforge.generated.goetysupreme.model.ScorchbackModel;
import cn.blockforge.generated.goetysupreme.renderer.ScorchbackQuillRenderer;
import cn.blockforge.generated.goetysupreme.renderer.ScorchbackRenderer;
import cn.blockforge.generated.goetysupreme.renderer.ScorchbackSpikeRenderer;
import cn.blockforge.generated.goetysupreme.model.SeaWaveServantModel;
import cn.blockforge.generated.goetysupreme.renderer.SecondRounderAnimatedArmorServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SecondRounderSkeletonServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SecondRounderSpiderServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SecondRounderZombieServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SedimentGuardArrowRenderer;
import cn.blockforge.generated.goetysupreme.entity.SedimentGuardServant;
import cn.blockforge.generated.goetysupreme.renderer.SedimentLordServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SedimentMissileRenderer;
import cn.blockforge.generated.goetysupreme.model.SedimentServantModel;
import cn.blockforge.generated.goetysupreme.renderer.SedimentServantRenderer;
import cn.blockforge.generated.goetysupreme.entity.SedimentSoulStabilizerServant;
import cn.blockforge.generated.goetysupreme.renderer.SerpenperthMeteorRenderer;
import cn.blockforge.generated.goetysupreme.model.SerponColonialSoldierModel;
import cn.blockforge.generated.goetysupreme.model.SerponColonialSoldierOtherModel;
import cn.blockforge.generated.goetysupreme.model.SerponCombatExecuterModel;
import cn.blockforge.generated.goetysupreme.renderer.SerponCombatExecuterRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SerponDartRenderer;
import cn.blockforge.generated.goetysupreme.model.SerponFireApostleModel;
import cn.blockforge.generated.goetysupreme.renderer.SerponFireApostleRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SerponFireballRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SerponFlamesRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SerponFlamesServantRenderer;
import cn.blockforge.generated.goetysupreme.model.SerponJavelinModel;
import cn.blockforge.generated.goetysupreme.renderer.SerponJavelinRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SerponRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SerponSiroccoRenderer;
import cn.blockforge.generated.goetysupreme.renderer.ServantTridentRenderer;
import cn.blockforge.generated.goetysupreme.renderer.ServantWitherSkullRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SkeletonHorseServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SkullCloudSmokeParticle;
import cn.blockforge.generated.goetysupreme.renderer.SnowGolemServantRenderer;
import cn.blockforge.generated.goetysupreme.model.SoulCoffinModel;
import cn.blockforge.generated.goetysupreme.renderer.SoulCoffinRenderer;
import cn.blockforge.generated.goetysupreme.model.SoulReaperModel;
import cn.blockforge.generated.goetysupreme.renderer.SoulReaperRenderer;
import cn.blockforge.generated.goetysupreme.renderer.TintedTotemEffectParticle;
import cn.blockforge.generated.goetysupreme.renderer.WarlordBladeTrailRenderer;
import cn.blockforge.generated.goetysupreme.renderer.WarlordHellfireSlashRenderer;
import cn.blockforge.generated.goetysupreme.model.WarPythonBodyModel;
import cn.blockforge.generated.goetysupreme.model.WarPythonModel;
import cn.blockforge.generated.goetysupreme.renderer.WarPythonPartRenderer;
import cn.blockforge.generated.goetysupreme.renderer.WarPythonRenderer;
import cn.blockforge.generated.goetysupreme.model.WildMageModel;
import cn.blockforge.generated.goetysupreme.renderer.WildMageRenderer;
import cn.blockforge.generated.goetysupreme.model.WitherServantModel;
import cn.blockforge.generated.goetysupreme.model.NamelessWitherModel;
import cn.blockforge.generated.goetysupreme.renderer.NamelessWitherRenderer;
import cn.blockforge.generated.goetysupreme.renderer.WitherServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.WitherSkeletonHorseServantRenderer;
import cn.blockforge.generated.goetysupreme.item.WitherWarlordHelmetItem;
import cn.blockforge.generated.goetysupreme.entity.WitherWarlordHelmetLayer;
import cn.blockforge.generated.goetysupreme.model.WitherWarlordHelmetModel;
import cn.blockforge.generated.goetysupreme.model.WitherWarlordModel;
import cn.blockforge.generated.goetysupreme.renderer.WitherWarlordRenderer;
import cn.blockforge.generated.goetysupreme.renderer.WitherWarlordServantRenderer;
import cn.blockforge.generated.goetysupreme.mixin.GuiItemRenderContextMixin;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientLayers {

    private ClientLayers() {
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(
                cn.blockforge.generated.goetysupreme.model.SoarWingModel.LAYER_LOCATION,
                cn.blockforge.generated.goetysupreme.model.SoarWingModel::createBodyLayer);

        event.registerLayerDefinition(
                cn.blockforge.generated.goetysupreme.model.HeartlessBulwarkGuardModel.LAYER_LOCATION,
                cn.blockforge.generated.goetysupreme.model.HeartlessBulwarkGuardModel::createBodyLayer);

        event.registerLayerDefinition(
                cn.blockforge.generated.goetysupreme.client.model.PrismarineGolemModel.LAYER_LOCATION,
                cn.blockforge.generated.goetysupreme.client.model.PrismarineGolemModel::createBodyLayer);

        event.registerLayerDefinition(
                cn.blockforge.generated.goetysupreme.client.model.PrismarineGolemSkullModel.LAYER_LOCATION,
                cn.blockforge.generated.goetysupreme.client.model.PrismarineGolemSkullModel::createBodyLayer);

        event.registerLayerDefinition(
                PlayerMobServantModel.LAYER_3D,
                () -> PlayerMobServantModel.create3DSkinLayer(false));
        event.registerLayerDefinition(
                PlayerMobServantModel.LAYER_SLIM_3D,
                () -> PlayerMobServantModel.create3DSkinLayer(true));
        event.registerLayerDefinition(
                PlayerMobServantModel.LAYER_PREVIEW,
                () -> PlayerMobServantModel.createPreviewLayer(false));
        event.registerLayerDefinition(
                PlayerMobServantModel.LAYER_SLIM_PREVIEW,
                () -> PlayerMobServantModel.createPreviewLayer(true));
        event.registerLayerDefinition(
                HorseServantModel.LAYER,
                HorseServantModel::createBodyLayer);
        event.registerLayerDefinition(
                FurnaceGolemModel.LAYER,
                FurnaceGolemModel::createBodyLayer);
        event.registerLayerDefinition(
                RagingMonstrosityModel.LAYER,
                RagingMonstrosityModel::createBodyLayer);
        event.registerLayerDefinition(
                WildMageModel.LAYER_LOCATION,
                WildMageModel::createBodyLayer);
        event.registerLayerDefinition(
                ReaperNecromancerModel.LAYER_LOCATION,
                ReaperNecromancerModel::createBodyLayer);
        event.registerLayerDefinition(
                ReaperScytheModel.LAYER_LOCATION,
                ReaperScytheModel::createBodyLayer);
        event.registerLayerDefinition(
                SoulReaperModel.LAYER_LOCATION,
                SoulReaperModel::createBodyLayer);
        event.registerLayerDefinition(
                SoulCoffinModel.LAYER_LOCATION,
                SoulCoffinModel::createBodyLayer);
        event.registerLayerDefinition(
                CryptNecromancerModel.LAYER_LOCATION,
                CryptNecromancerModel::createBodyLayer
                  );
        event.registerLayerDefinition(
                cn.blockforge.generated.goetysupreme.model.GraveSoulNecromancerModel.LAYER_LOCATION,
                 cn.blockforge.generated.goetysupreme.model.GraveSoulNecromancerModel::createBodyLayer);
         event.registerLayerDefinition(
                 GreenSmithModel.LAYER_LOCATION,
                GreenSmithModel::createBodyLayer);
        event.registerLayerDefinition(
                DoomFiveHeadSharkModel.LAYER,
                DoomFiveHeadSharkModel::createBodyLayer);
        event.registerLayerDefinition(
                ScorchbackModel.LAYER,
                ScorchbackModel::createBodyLayer);
        event.registerLayerDefinition(
                IfritModel.LAYER,
                IfritModel::createBodyLayer);
        event.registerLayerDefinition(
                MagmaGolemModel.LAYER,
                MagmaGolemModel::createBodyLayer);
        event.registerLayerDefinition(
                PrisonGolemModel.LAYER,
                PrisonGolemModel::createBodyLayer);
        event.registerLayerDefinition(cn.blockforge.generated.goetysupreme.model.PrisonDetectorModel.LAYER,
                cn.blockforge.generated.goetysupreme.model.PrisonDetectorModel::layer);
        event.registerLayerDefinition(
                WitherWarlordModel.LAYER,
                WitherWarlordModel::createBodyLayer);
        event.registerLayerDefinition(
                WitherWarlordHelmetModel.LAYER,
                WitherWarlordHelmetModel::createBodyLayer);
        event.registerLayerDefinition(
                EngenderGolemServantModel.LAYER,
                EngenderGolemServantModel::createBodyLayer);
        event.registerLayerDefinition(
                IceGolemServantModel.LAYER_LOCATION,
                IceGolemServantModel::createBodyLayer);
        event.registerLayerDefinition(
                AbominableSnowGolemModel.LAYER,
                AbominableSnowGolemModel::createBodyLayer);
        event.registerLayerDefinition(
                WitherServantModel.LAYER,
                WitherServantModel::createBodyLayer);
            event.registerLayerDefinition(
                NamelessWitherModel.LAYER,
                NamelessWitherModel::createBodyLayer);
        event.registerLayerDefinition(
                PrismarineSoldierModel.LAYER,
                PrismarineSoldierModel::createBodyLayer);
        if (JerotesVillageCompat.isJerotesVillageLoaded()) {
            event.registerLayerDefinition(
                    SedimentServantModel.LAYER,
                    SedimentServantModel::createBodyLayer);
            event.registerLayerDefinition(
                    BulgeServantModel.LAYER,
                    BulgeServantModel::createBodyLayer);
            event.registerLayerDefinition(
                    SeaWaveServantModel.LAYER,
                    SeaWaveServantModel::createBodyLayer);
            event.registerLayerDefinition(
                    DroughtWildfireServantModel.LAYER,
                    DroughtWildfireServantModel::createBodyLayer);
            event.registerLayerDefinition(
                    DroughtFireballModel.LAYER_LOCATION,
                    DroughtFireballModel::createBodyLayer);
            event.registerLayerDefinition(
                    SerponColonialSoldierModel.LAYER,
                    SerponColonialSoldierModel::createBodyLayer);
            event.registerLayerDefinition(
                    SerponColonialSoldierOtherModel.LAYER,
                    SerponColonialSoldierOtherModel::createBodyLayer);
            event.registerLayerDefinition(
                    SerponCombatExecuterModel.LAYER,
                    SerponCombatExecuterModel::createBodyLayer);
            event.registerLayerDefinition(
                    SerponFireApostleModel.LAYER,
                    SerponFireApostleModel::createBodyLayer);
            event.registerLayerDefinition(
                    SerponJavelinModel.LAYER,
                    SerponJavelinModel::createBodyLayer);
            event.registerLayerDefinition(
                    WarPythonModel.LAYER_LOCATION,
                    WarPythonModel::createBodyLayer);
            event.registerLayerDefinition(
                    WarPythonBodyModel.LAYER_LOCATION,
                    WarPythonBodyModel::createBodyLayer);
            event.registerLayerDefinition(
                    CorrosiverServantModel.LAYER_LOCATION,
                    CorrosiverServantModel::createBodyLayer);
            event.registerLayerDefinition(
                    LightningWormServantModel.LAYER_LOCATION,
                    LightningWormServantModel::createBodyLayer);
            event.registerLayerDefinition(
                    LightningWormBodyModel.LAYER_LOCATION,
                    LightningWormBodyModel::createBodyLayer);
            event.registerLayerDefinition(
                    BitterColdWindModel.LAYER,
                    BitterColdWindModel::createBodyLayer);
            event.registerLayerDefinition(
                    FlamoarServantModel.LAYER_LOCATION,
                    FlamoarServantModel::createBodyLayer);
            event.registerLayerDefinition(
                    FlamoarServantModel.LADY_LAYER_LOCATION,
                    FlamoarServantModel::createLadyBodyLayer);
            event.registerLayerDefinition(
                    PrimordierServantModel.LAYER_LOCATION,
                    PrimordierServantModel::createBodyLayer);
            event.registerLayerDefinition(
                    FrostYetiServantModel.LAYER_LOCATION,
                    FrostYetiServantModel::createBodyLayer);
            event.registerLayerDefinition(
                    FlyingFireballServantModel.LAYER,
                    FlyingFireballServantModel::createBodyLayer);
            event.registerLayerDefinition(
                    IronTeethServantModel.LAYER,
                    IronTeethServantModel::createBodyLayer);
        }
        event.registerLayerDefinition(
                cn.blockforge.generated.goetysupreme.model.CoalGolemModel.LAYER_LOCATION,
                cn.blockforge.generated.goetysupreme.model.CoalGolemModel::createBodyLayer);
        // 「pro golem」形态的独立模型（128×128，骨骼名与本体不同）
        event.registerLayerDefinition(
                cn.blockforge.generated.goetysupreme.model.IronGolemServantModel.PRO_LAYER_LOCATION,
                cn.blockforge.generated.goetysupreme.model.IronGolemServantModel::createProBodyLayer);
        // 「pro coal golem」形态的独立模型（256×256 图集，多一副眼镜）
        event.registerLayerDefinition(
                cn.blockforge.generated.goetysupreme.model.CoalGolemModel.PRO_LAYER_LOCATION,
                cn.blockforge.generated.goetysupreme.model.CoalGolemModel::createProBodyLayer);
        // 海晶石套装的自定义穿戴模型（64×64 贴图，形制来自提供的 Blockbench 导出）
        event.registerLayerDefinition(
                cn.blockforge.generated.goetysupreme.model.PrismarineArmorModel.LAYER,
                cn.blockforge.generated.goetysupreme.model.PrismarineArmorModel::createBodyLayer);
        event.registerLayerDefinition(
                cn.blockforge.generated.goetysupreme.model.PrismarineLeggingsModel.LAYER,
                cn.blockforge.generated.goetysupreme.model.PrismarineLeggingsModel::createBodyLayer);
        // 蛇龙战车 / 弩台（仆从版）：只在装了 J 村时注册（实体本身也在闸门后）
        if (cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat.isJerotesVillageLoaded()) {
            event.registerLayerDefinition(
                    cn.blockforge.generated.goetysupreme.model.SerponChariotModel.LAYER,
                    cn.blockforge.generated.goetysupreme.model.SerponChariotModel::createBodyLayer);
            event.registerLayerDefinition(
                    cn.blockforge.generated.goetysupreme.model.SerponCrossbowTurretModel.LAYER,
                    cn.blockforge.generated.goetysupreme.model.SerponCrossbowTurretModel::createBodyLayer);
            event.registerLayerDefinition(
                    cn.blockforge.generated.goetysupreme.model.SerponCrossbowTurretArrowModel.LAYER,
                    cn.blockforge.generated.goetysupreme.model.SerponCrossbowTurretArrowModel::createBodyLayer);
        }
        if (MutantMonstersCompat.isLoaded()) {
            MutantMonstersCompatManager.registerLayerDefinitions(event);
        }
    }

}
