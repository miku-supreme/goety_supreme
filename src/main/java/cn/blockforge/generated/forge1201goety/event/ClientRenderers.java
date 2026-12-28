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
import cn.blockforge.generated.goetysupreme.renderer.SerponChariotServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SerponCrossbowTurretServantRenderer;
import cn.blockforge.generated.goetysupreme.renderer.SerponCrossbowTurretArrowServantRenderer;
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
public final class ClientRenderers {

    /** 绿色弹体渲染器借用的绿豆贴图（从 ClientModEvents 拆出来时一并带过来）。 */
    private static final ResourceLocation GREEN_SMITH_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,
                    "textures/entity/green_smith.png");

    private ClientRenderers() {
    }

    @SubscribeEvent
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.SNOW_GOLEM_SERVANT.get(),
                SnowGolemServantRenderer::new);
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.IRON_GOLEM_SERVANT.get(),
                IronGolemServantRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.COAL_GOLEM.get(),
                cn.blockforge.generated.goetysupreme.renderer.CoalGolemRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.HOSTILE_COAL_GOLEM.get(),
                context -> new cn.blockforge.generated.goetysupreme.renderer.CoalGolemRenderer<>(context));
        // 煤炭傀儡手炮炮弹：和 Goety 的 ScatterBomb 同一套模型/贴图
        event.registerEntityRenderer(ModEntityTypes.COAL_CANNON_SHELL.get(),
                cn.blockforge.generated.goetysupreme.renderer.CoalCannonShellRenderer::new);
        // 巨型雪傀儡（已从突变生物条件注册里解耦）
        event.registerEntityRenderer(ModEntityTypes.ABOMINABLE_SNOW_GOLEM_SERVANT.get(),
                cn.blockforge.generated.goetysupreme.renderer.AbominableSnowGolemServantRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.ABOMINABLE_SNOW_GOLEM_SNOW_BLOCK.get(),
                cn.blockforge.generated.goetysupreme.renderer.AbominableSnowGolemSnowBlockRenderer::new);
        // 煤炭傀儡头骨：用我们自己的 BER（Goety 那个固定用红石傀儡头骨贴图）
        event.registerBlockEntityRenderer(
                cn.blockforge.generated.goetysupreme.GeneratedMod.COAL_GOLEM_SKULL_BLOCK_ENTITY.get(),
                cn.blockforge.generated.goetysupreme.renderer.CoalGolemSkullBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(
                cn.blockforge.generated.goetysupreme.GeneratedMod.PRISMARINE_GOLEM_SKULL_BLOCK_ENTITY.get(),
                cn.blockforge.generated.goetysupreme.renderer.PrismarineGolemSkullBlockEntityRenderer::new);
        // 青苹果宝箱：几何复用 Goety 的 ModBlockLayer.LOFTY_CHEST，只有贴图换色
        event.registerBlockEntityRenderer(
                cn.blockforge.generated.goetysupreme.GeneratedMod.GREEN_SMITH_CHEST_BLOCK_ENTITY.get(),
                cn.blockforge.generated.goetysupreme.renderer.GreenSmithChestRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SKELETON_HORSE_SERVANT.get(),
                SkeletonHorseServantRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.WITHER_SKELETON_HORSE_SERVANT.get(),
                WitherSkeletonHorseServantRenderer::new);
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.ENDERMAN_SERVANT.get(),
                EndermanServantRenderer::new);
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.GOETY_ZOMBIE_SERVANT.get(),
                GoetyZombieServantRenderer::new);
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.GOETY_SKELETON_SERVANT.get(),
                GoetySkeletonServantRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.BONE_SCOUT_ARROW.get(), BoneScoutArrowRenderer::new);
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.PLAYER_MOB_SERVANT.get(),
                PlayerMobServantRenderer::new);
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.SAKURA_SPIRIT.get(),
                SakuraSpiritRenderer::new);
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.SAKURA_SPIRIT_SERVANT.get(),
                SakuraSpiritRenderer::new);
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.SAKURA_SPIRIT_SLASH.get(),
                SakuraSpiritSlashRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.WITHER_SERVANT.get(), WitherServantRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.NAMELESS_WITHER.get(), NamelessWitherRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.NAMELESS_BEAM.get(), NecroBoltRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SERVANT_WITHER_SKULL.get(),
                ServantWitherSkullRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.ENHANCED_WITHER_SKULL.get(),
                EnhancedWitherSkullRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SERVANT_THROWN_TRIDENT.get(),
                ServantTridentRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.FURNACE_GOLEM.get(), FurnaceGolemRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.MAGMA_GOLEM.get(), MagmaGolemRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.MAGMA_FIREBALL.get(),
                context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context, 1.5F, true));
        event.registerEntityRenderer(ModEntityTypes.PRISON_GOLEM.get(), PrisonGolemRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.PRISON_DETECTOR.get(), cn.blockforge.generated.goetysupreme.renderer.PrisonDetectorRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.PRISON_GUARD.get(),cn.blockforge.generated.goetysupreme.renderer.PrisonGuardRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.PRISON_ZOMBIE.get(),cn.blockforge.generated.goetysupreme.renderer.PrisonZombieRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.PRISON_ZOMBIE_SERVANT.get(),cn.blockforge.generated.goetysupreme.renderer.PrisonZombieRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.PRISMARINE_GOLEM.get(),
                cn.blockforge.generated.goetysupreme.renderer.PrismarineGolemRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.WITHER_WARLORD.get(), WitherWarlordRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.WITHER_WARLORD_SERVANT.get(),
                WitherWarlordServantRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.ICE_GOLEM_SERVANT.get(), IceGolemServantRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.HARMFUL_SNOWBALL.get(),
                context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context, 1.0F, true));
        event.registerEntityRenderer(ModEntityTypes.PRISMARINE_SOLDIER.get(),
                PrismarineSoldierRenderer::new);
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.WILD_MAGE.get(),
                (net.minecraft.client.renderer.entity.EntityRendererProvider) context -> new WildMageRenderer(context));
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.WILD_MAGE_SERVANT.get(),
                (net.minecraft.client.renderer.entity.EntityRendererProvider) context -> new WildMageRenderer(context));
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.REAPER_NECROMANCER.get(),
                (net.minecraft.client.renderer.entity.EntityRendererProvider) context -> new ReaperNecromancerRenderer(context));
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.REAPER_NECROMANCER_SERVANT.get(),
                (net.minecraft.client.renderer.entity.EntityRendererProvider) context -> new ReaperNecromancerRenderer(context));
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.SOUL_REAPER.get(),
                (net.minecraft.client.renderer.entity.EntityRendererProvider) context -> new SoulReaperRenderer(context));
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.SOUL_REAPER_SERVANT.get(),
                (net.minecraft.client.renderer.entity.EntityRendererProvider) context -> new SoulReaperRenderer(context));
        event.registerEntityRenderer(ModEntityTypes.SOUL_COFFIN.get(), SoulCoffinRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SCALED_SUMMON_CIRCLE.get(),
                ScaledSummonCircleRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.HAUNT_NECROMANCER_SERVANT.get(),
                 cn.blockforge.generated.goetysupreme.renderer.GraveSoulNecromancerRenderer::new);
         event.registerEntityRenderer(ModEntityTypes.CRYPT_NECROMANCER_SERVANT.get(),
                CryptNecromancerRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.CRYPT_ICE_STORM.get(),
                CryptIceStormRenderer::new);
        event.registerEntityRenderer((net.minecraft.world.entity.EntityType) ModEntityTypes.TRACKING_ICE_SPIKE.get(),
                (net.minecraft.client.renderer.entity.EntityRendererProvider) context -> new IceSpikeRenderer(context));
        event.registerEntityRenderer(ModEntityTypes.REAPER_BLADE.get(),
                ReaperBladeRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.REAPER_SPIN.get(),
                ReaperSpinRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.GREEN_SMITH.get(),
                GreenSmithRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.GREEN_SMITH_SERVANT.get(),
                GreenSmithRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.DOOM_FIVE_HEAD_SHARK.get(),
                DoomFiveHeadSharkRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.IFRIT.get(),
                IfritRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.IFRIT_CLONE.get(),
                context -> (net.minecraft.client.renderer.entity.EntityRenderer<IfritClone>)
                        (net.minecraft.client.renderer.entity.EntityRenderer<?>) new IfritRenderer(context));
        event.registerEntityRenderer(ModEntityTypes.SCORCHBACK.get(),
                ScorchbackRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SCORCHBACK_SPIKE.get(),
                ScorchbackSpikeRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SCORCHBACK_QUILL.get(),
                ScorchbackQuillRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.GREEN_BOLT.get(),
                context -> new InvisibleRenderer<>(context, GREEN_SMITH_TEXTURE));
        event.registerEntityRenderer(ModEntityTypes.GREEN_FIRE.get(),
                GreenFireRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.GREEN_SMITH_LASER.get(),
                GreenSmithLaserRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.NAMELESS_LASER.get(),
                NamelessLaserRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.PRISMARINE_ARROW.get(),
                PrismarineArrowRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.PRISMARINE_BLADE_SLASH.get(),
                PrismarineBladeSlashRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.WARLORD_HELLFIRE_SLASH.get(),
                WarlordHellfireSlashRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.WARLORD_BLADE_TRAIL.get(),
                WarlordBladeTrailRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.FLUNG_BLOCK.get(),
                FlungBlockRenderer::new);
        if (JerotesVillageCompat.isJerotesVillageLoaded()) {
            event.registerEntityRenderer(ModEntityTypes.SEDIMENT_GUARD_SERVANT.get(),
                    context -> new SedimentServantRenderer<SedimentGuardServant>(context));
            event.registerEntityRenderer(ModEntityTypes.SEDIMENT_SOUL_STABILIZER_SERVANT.get(),
                    context -> new SedimentServantRenderer<SedimentSoulStabilizerServant>(context));
            event.registerEntityRenderer(ModEntityTypes.HEAVY_ARMORED_SEDIMENT_GUARD_SERVANT.get(),
                    context -> new SedimentServantRenderer<HeavyArmoredSedimentGuardServant>(context));
            event.registerEntityRenderer(ModEntityTypes.SEDIMENT_LORD_SERVANT.get(),
                    SedimentLordServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SEDIMENT_MISSILE.get(),
                    SedimentMissileRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SEDIMENT_GUARD_ARROW.get(),
                    SedimentGuardArrowRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.ANCIENT_SECOND_ROUNDER_ARROW.get(),
                    AncientSecondRounderArrowRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.BULGE_SERVANT.get(),
                    BulgeServantRenderer.Bulge::new);
            event.registerEntityRenderer(ModEntityTypes.SEA_WAVE_SERVANT.get(),
                    BulgeServantRenderer.SeaWave::new);
            event.registerEntityRenderer(ModEntityTypes.BULGE_BULLET_SERVANT.get(),
                    BulgeBulletServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.DROUGHT_WILDFIRE_SERVANT.get(),
                    DroughtWildfireServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.DROUGHT_BLAZE_SERVANT.get(),
                    DroughtBlazeServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.DROUGHT_FIREBALL_SERVANT.get(),
                    DroughtFireballServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SECOND_ROUNDER_ZOMBIE_SERVANT.get(),
                    SecondRounderZombieServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SECOND_ROUNDER_SKELETON_SERVANT.get(),
                    SecondRounderSkeletonServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SECOND_ROUNDER_SPIDER_SERVANT.get(),
                    SecondRounderSpiderServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.ENDER_STOWAWAY_SERVANT.get(),
                    EnderStowawayServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPON_COLONIAL_SOLDIER.get(),
                    context -> new SerponRenderer<>(context,
                            serponTexture("serpon_colonial_soldier_other"),
                            serponTexture("serpon_colonial_soldier_glow")));
            event.registerEntityRenderer(ModEntityTypes.SERPON_RIOTER.get(),
                    context -> new SerponRenderer<>(context,
                            serponTexture("serpon_rioter_other"),
                            serponTexture("serpon_rioter_glow")));
            event.registerEntityRenderer(ModEntityTypes.SERPON_PIONEER.get(),
                    context -> new SerponRenderer<>(context,
                            serponTexture("serpon_pioneer_other"),
                            serponTexture("serpon_pioneer_glow")));
            event.registerEntityRenderer(ModEntityTypes.SERPON_FIRE_APOSTLE.get(),
                    SerponFireApostleRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPON_INTRUDER.get(),
                    context -> new SerponRenderer<>(context,
                            serponTexture("serpon_intruder_other"),
                            serponTexture("serpon_intruder_glow")));
            event.registerEntityRenderer(ModEntityTypes.SERPON_FLAME_WIZARD.get(),
                    context -> new SerponRenderer<>(context,
                            serponTexture("serpon_flame_wizard_other"),
                            serponTexture("serpon_flame_wizard_glow")));
            event.registerEntityRenderer(ModEntityTypes.SERPON_FLAMES.get(),
                    SerponFlamesRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPON_FIREBALL.get(),
                    SerponFireballRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.WAR_PYTHON_SERVANT.get(),
                    WarPythonRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.WAR_PYTHON_PART.get(),
                    WarPythonPartRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.ROYAL_WAR_PYTHON_SERVANT.get(),
                    RoyalWarPythonRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.ROYAL_WAR_PYTHON_PART.get(),
                    RoyalWarPythonPartRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPON_COMBAT_EXECUTER.get(),
                    SerponCombatExecuterRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SECOND_ROUNDER_ANIMATED_ARMOR_SERVANT.get(),
                    SecondRounderAnimatedArmorServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPON_JAVELIN.get(),
                    SerponJavelinRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPON_DART.get(),
                    SerponDartRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPON_FLAMES_SERVANT.get(),
                    SerponFlamesServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPON_SIROCCO.get(),
                    SerponSiroccoRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPENPERTH_METEOR.get(),
                    SerpenperthMeteorRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.CORROSIVER_SERVANT.get(),
                    CorrosiverServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.GEMSTONE_MALIGNASAUR_BOMB.get(),
                    MalignasaurBombRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.GEMSTONE_MALIGNASAUR_BREATH.get(),
                    context -> new JerotesShootRenderer<>(context, "ocean_current_breath"));
            event.registerEntityRenderer(ModEntityTypes.GEMSTONE_MALIGNASAUR_WHIRLPOOL.get(),
                    context -> new JerotesShootRenderer<>(context, "whirlpool"));
            event.registerEntityRenderer(ModEntityTypes.LIGHTNING_WORM_SERVANT.get(),
                    LightningWormServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.LIGHTNING_WORM_PART.get(),
                    LightningWormPartRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.LIGHTNING_WORM_THUNDERSTORM.get(),
                    context -> new LightningBoltBeamRenderer<>(context, 80, 0.3F));
            event.registerEntityRenderer(ModEntityTypes.LIGHTNING_WORM_CHAIN_LIGHTNING.get(),
                    context -> new LightningBoltBeamRenderer<>(context, 40, 0.3F));
            event.registerEntityRenderer(ModEntityTypes.BITTER_COLD_WIND_SERVANT.get(),
                    BitterColdWindRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.FLAMOAR_SERVANT.get(),
                    FlamoarServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.PRIMORDIER_SERVANT.get(),
                    PrimordierServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.FROST_YETI_SERVANT.get(),
                    FrostYetiServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.FLYING_FIREBALL_SERVANT.get(),
                    FlyingFireballServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.IRON_TEETH_SERVANT.get(),
                    IronTeethServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPON_CHARIOT_SERVANT.get(),
                    SerponChariotServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPON_CROSSBOW_TURRET_SERVANT.get(),
                    SerponCrossbowTurretServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SERPON_CROSSBOW_TURRET_ARROW_SERVANT.get(),
                    SerponCrossbowTurretArrowServantRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.CORROSIVER_BREATH_SERVANT.get(),
                    context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context, 1.0F, true));
            event.registerEntityRenderer(ModEntityTypes.CORROSIVE_ICE_SPIKE_SERVANT.get(),
                    context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context, 1.0F, true));
            event.registerEntityRenderer(ModEntityTypes.CORROSIVER_BREATH_AREA_SERVANT.get(),
                    CorrosiverBreathAreaRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.CORROSIVE_SNOW_CLOUD_SERVANT.get(),
                    net.minecraft.client.renderer.entity.NoopRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.GEMSTONE_MALIGNASAUR_BREATH_AREA.get(),
                    OceanCurrentBreathAreaRenderer::new);
        }
        if (MutantMonstersCompat.isLoaded()) {
            MutantMonstersCompatManager.registerRenderers(event);
        }
        // 凌翅（2026-12-02 恢复）
        event.registerEntityRenderer(ModEntityTypes.SOAR_WING.get(),
                cn.blockforge.generated.goetysupreme.renderer.SoarWingRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SOAR_WING_SERVANT.get(),
                cn.blockforge.generated.goetysupreme.renderer.SoarWingRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SOAR_SOUL_FLIGHT.get(),
                context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context,1.0F,true));
        event.registerEntityRenderer(ModEntityTypes.SOAR_WING_WIND_BLADE.get(),
                com.Polarice3.Goety.client.render.RazorWindRenderer::new);

        // 无心盾卫（hostile + servant 共用一套渲染器）
        event.registerEntityRenderer(ModEntityTypes.HEARTLESS_BULWARK_GUARD.get(),
                cn.blockforge.generated.goetysupreme.renderer.HeartlessBulwarkGuardRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.HEARTLESS_BULWARK_GUARD_SERVANT.get(),
                cn.blockforge.generated.goetysupreme.renderer.HeartlessBulwarkGuardRenderer::new);

    }


    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerRagingMonstrosityRenderer(EntityRenderersEvent.RegisterRenderers event) {
        net.minecraft.world.entity.EntityType<RedstoneMonstrosity> type =
                ModEntityType.REDSTONE_MONSTROSITY.get();
        event.registerEntityRenderer(type, context -> new RagingMonstrosityRenderer(context));
    }

    private static ResourceLocation serponTexture(String name) {
        return ResourceLocation.fromNamespaceAndPath("jerotesvillage",
                "textures/entity/serpon/" + name + ".png");
    }
}
