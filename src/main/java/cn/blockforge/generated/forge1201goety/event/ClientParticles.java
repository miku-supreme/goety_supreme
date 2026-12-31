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
public final class ClientParticles {

    private ClientParticles() {
    }

    @SubscribeEvent
    public static void registerParticleProviders(
            net.minecraftforge.client.event.RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(GeneratedMod.FIELD_SHIELD_AURA.get(), FieldShieldAuraProvider::new);
        event.registerSpriteSet(GeneratedMod.BOUND_GREEN_SOUL.get(), sprites -> {
            var provider = new net.minecraft.client.particle.SoulParticle.Provider(sprites);
            return (type, world, x, y, z, dx, dy, dz) -> {
                var particle = provider.createParticle(type, world, x, y, z, dx, dy, dz);
                if (particle != null) particle.setColor(302/689F, 1F, 167/689F);
                return particle;
            };
        });
        event.registerSpriteSet(GeneratedMod.SOUL_SWEEP.get(),
                cn.blockforge.generated.goetysupreme.client.particles.SoulSweepParticle.Provider::new);
        event.registerSpriteSet(GeneratedMod.WILD_TOTEM_EFFECT.get(),
                net.minecraft.client.particle.SpellParticle.Provider::new);
        event.registerSpriteSet(GeneratedMod.GREEN_TOTEM_EFFECT.get(),
                net.minecraft.client.particle.SpellParticle.Provider::new);
        event.registerSpriteSet(GeneratedMod.SOUL_TOTEM_EFFECT.get(),
                net.minecraft.client.particle.SpellParticle.Provider::new);
        event.registerSpriteSet(GeneratedMod.TINTED_TOTEM_EFFECT.get(), TintedTotemEffectParticle.Provider::new);
        event.registerSpriteSet(GeneratedMod.CORRUPTED_LASER_SPARK.get(),
                CorruptedLaserParticle.SparkProvider::new);
        event.registerSpriteSet(GeneratedMod.CORRUPTED_LASER_GLOW.get(),
                CorruptedLaserParticle.GlowProvider::new);
        event.registerSpriteSet(GeneratedMod.NAMELESS_LASER_GLOW.get(),
                CorruptedLaserParticle.NamelessGlowProvider::new);
        event.registerSpriteSet(GeneratedMod.NAMELESS_GATHER.get(),
                CorruptedLaserParticle.NamelessGlowProvider::new);
        event.registerSpriteSet(GeneratedMod.NAMELESS_SOUL.get(),
                net.minecraft.client.particle.SoulParticle.Provider::new);
        event.registerSpriteSet(GeneratedMod.NAMELESS_FLAME.get(),
                net.minecraft.client.particle.SoulParticle.Provider::new);
        event.registerSpriteSet(GeneratedMod.ROAR_WAVE.get(), RoarWaveParticle.Provider::new);
        event.registerSpriteSet(GeneratedMod.ASTRAL_SKULL_SPARK.get(), AstralSkullParticle.Provider::new);
        event.registerSpecial(GeneratedMod.ASTRAL_IMPACT.get(),
                cn.blockforge.generated.goetysupreme.renderer.ClientMissileEffects::impact);
        event.registerSpecial(GeneratedMod.SCYTHE_ARC.get(),
                cn.blockforge.generated.goetysupreme.renderer.AttackTrails::sweep);
        event.registerSpecial(GeneratedMod.SNOW_IMPACT.get(),
                cn.blockforge.generated.goetysupreme.renderer.ClientMissileEffects::snowImpact);
        event.registerSpriteSet(GeneratedMod.SKULL_CLOUD_SMOKE.get(), SkullCloudSmokeParticle.Provider::new);
        event.registerSpecial(GeneratedMod.SUPREME_SOUL_EMITTER.get(),
                new cn.blockforge.generated.goetysupreme.client.particles.SupremeSoulEmitterParticle.Provider());
        event.registerSpecial(GeneratedMod.SUPREME_SOUL_DUST.get(),
                new cn.blockforge.generated.goetysupreme.client.particles.SupremeSoulDustParticle.Provider());
        event.registerSpecial(GeneratedMod.SUPREME_SOUL_SPARK.get(),
                new cn.blockforge.generated.goetysupreme.client.particles.SupremeSoulPixelParticle.SparkProvider());
        event.registerSpecial(GeneratedMod.SUPREME_SOUL_BURST.get(),
                new cn.blockforge.generated.goetysupreme.client.particles.SupremeSoulLeaderParticle.Provider(
                        cn.blockforge.generated.goetysupreme.client.particles.SupremeSoulLeaderParticle.Behaviour.BURST));
        event.registerSpecial(GeneratedMod.SUPREME_SOUL_STREAK.get(),
                new cn.blockforge.generated.goetysupreme.client.particles.SupremeSoulPixelParticle.Provider(
                        cn.blockforge.generated.goetysupreme.client.particles.SupremeSoulPixelParticle.Mode.STREAK));
        registerTintedRoarWave(event);

        event.registerSpecial(GeneratedMod.SUPREME_SOUL_LAVA.get(),
                new cn.blockforge.generated.goetysupreme.client.particles.SupremeEruptionParticle.Provider(1.0F, 1.0F, 1.0F));
    }

    private static void registerTintedRoarWave(
            net.minecraftforge.client.event.RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(GeneratedMod.TINTED_ROAR_WAVE.get(),
                cn.blockforge.generated.goetysupreme.renderer.RoarWaveParticle.TintedProvider::new);
    }
}
