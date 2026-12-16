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
public final class ClientModEvents {

    public static final net.minecraft.client.KeyMapping INFERNAL_MASK_SUMMON =
            new net.minecraft.client.KeyMapping("key.goety_supreme.infernal_mask_summon",
                    com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
                    org.lwjgl.glfw.GLFW.GLFW_KEY_G, "key.categories.goety_supreme");

    /** 骑乘海晶石巨像时按 R 主动咆哮（用户 2026-12-08）。 */
    public static final net.minecraft.client.KeyMapping PRISMARINE_GOLEM_ROAR =
            new net.minecraft.client.KeyMapping("key.goety_supreme.prismarine_golem_roar",
                    com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
                    org.lwjgl.glfw.GLFW.GLFW_KEY_R, "key.categories.goety_supreme");

    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void registerScreens(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.PLAYER_MOB_INVENTORY.get(),
                    PlayerMobServantInventoryScreen::new);
            PlayerMobServantSkinFolder.ensureFolder();
        });
    }

    @SubscribeEvent
    public static void registerHornTint(net.minecraftforge.client.event.RegisterColorHandlersEvent.Item event) {
        // 直接继承 Goety 炽烈号角的模型，仅对狂化号角的底层着色。
        event.register((stack, layer) -> layer == 0 ? 0xFFFF475C : -1, GeneratedMod.ENRAGING_HORN.get());
    }

    @SubscribeEvent
    public static void registerItemProperties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(
                    GeneratedMod.HELLFIRE_SABER.get(),
                    ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "guarding"),
                    (stack, level, entity, seed) ->
                            entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                                    ? 1.0F : 0.0F);
            registerGuiIcon(GeneratedMod.HELLFIRE_SABER.get());
            registerGuiIcon(GeneratedMod.WITHERING_SABER.get());
            registerBowPullProperties();
        });
    }

    private static void registerBowPullProperties() {
        // 原版只给 Items.SHIELD 注册了 blocking，自定义盾不注册就永远不切举盾模型，
        // 第一人称举起来的方向会一直是普通握持姿势。
        ItemProperties.register(GeneratedMod.FELL_SHIELD.get(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "blocking"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem()
                        && entity.getUseItem() == stack ? 1.0F : 0.0F);
        ItemProperties.register(GeneratedMod.FELL_BOW.get(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "pull"),
                (stack, level, entity, seed) -> {
                    if (entity == null) {
                        return 0.0F;
                    }
                    return entity.getUseItem() != stack ? 0.0F
                            : (float) (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
                });
        ItemProperties.register(GeneratedMod.FELL_BOW.get(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "pulling"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
        // 原版的 pull / pulling 只注册在 Items.BOW 和 Items.CROSSBOW 这两个具体物品上，
        // 自定义弓不自己注册的话 predicate 恒为 0，模型永远停在 standby——海晶弓之前就是漏了这段。
        ItemProperties.register(GeneratedMod.PRISMARINE_BOW.get(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "pull"),
                (stack, level, entity, seed) -> {
                    if (entity == null) {
                        return 0.0F;
                    }
                    return entity.getUseItem() != stack ? 0.0F
                            : (float) (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
                });
        ItemProperties.register(GeneratedMod.PRISMARINE_BOW.get(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "pulling"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
        ItemProperties.register(GeneratedMod.FELL_CROSSBOW.get(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "pull"),
                (stack, level, entity, seed) -> {
                    if (entity == null) {
                        return 0.0F;
                    }
                    return CrossbowItem.isCharged(stack) ? 0.0F
                            : (float) (stack.getUseDuration() - entity.getUseItemRemainingTicks())
                                    / (float) CrossbowItem.getChargeDuration(stack);
                });
        ItemProperties.register(GeneratedMod.FELL_CROSSBOW.get(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "pulling"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem()
                        && entity.getUseItem() == stack && !CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
        ItemProperties.register(GeneratedMod.FELL_CROSSBOW.get(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "charged"),
                (stack, level, entity, seed) ->
                        entity != null && CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
    }

    private static void registerGuiIcon(net.minecraft.world.item.Item item) {
        ItemProperties.register(
                item,
                ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID, "gui"),
                (stack, level, entity, seed) -> GuiItemRenderContext.isGuiItemRender() ? 1.0F : 0.0F);
    }

}
