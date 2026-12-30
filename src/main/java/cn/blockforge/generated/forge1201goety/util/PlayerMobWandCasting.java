package cn.blockforge.generated.goetysupreme.util;

import com.Polarice3.Goety.api.items.magic.IFocus;
import cn.blockforge.generated.goetysupreme.focus.*;
import static cn.blockforge.generated.goetysupreme.focus.FocusProfile.*;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.SummonSpell;
import com.Polarice3.Goety.init.ModAttributes;
import com.Polarice3.Goety.utils.MobUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import cn.blockforge.generated.goetysupreme.ai.PlayerMobWandSpellGoal;
import cn.blockforge.generated.goetysupreme.spell.EndermanHandFocusSpell;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.util.PlayerMobWandCasting;
import cn.blockforge.generated.goetysupreme.util.TargetImmunity;

public final class PlayerMobWandCasting {

    private static final int BUFF_REFRESH_TICKS = 200;

    private static final float SELF_HEAL_RATIO = 0.75F;
    private static final float ALLY_HEAL_RATIO = 0.5F;

    private static final Set<String> AOE_SPELLS = Set.of(
            "ShockwaveSpell", "SonicBoomSpell", "FangSpell", "TeethSpell", "FeastSpell", "SpikeSpell",
            "QuakingSpell", "EarthFistSpell", "EruptionSpell", "WarStompSpell", "ScatterSpell",
            "RotationSpell", "PulverizeSpell", "SmackStoneSpell",
            "FireBlastSpell", "LavaballSpell", "MagmaSpell", "MeteorShowerSpell", "FireballSpell",
            "IgniteSpell", "BombardmentSpell", "FlameStrikeSpell",
            "BlizzardSpell", "IceStormSpell", "HailSpell", "FrostNovaSpell", "IceBouquetSpell",
            "ThunderstormSpell", "MonsoonSpell", "DischargeSpell", "LightningSpell", "ThunderboltSpell",
            "CycloneSpell", "WhirlwindSpell", "RazorWindSpell", "UpdraftSpell", "WindBlastSpell",
            "WindHornSpell", "BlossomSpell", "OvergrowthSpell", "EntanglingSpell", "SwarmSpell",
            "TidalSpell", "GulfTentacleSpell", "WaterJetSpell", "TridentStormSpell", "GuardianSpell",
            "WeakeningSpell", "CorruptedBeamSpell", "HauntedSkullSpell", "VoidRiftSpell",
            "VoidShockSpell", "VoidBombSpell", "BioMineSpell", "PrismaBeamSpell", "ShockingSpell");

    private static final Set<String> SELF_BUFF_SPELLS = Set.of(
            "IronHideSpell", "BulwarkSpell", "WardingSpell", "IllusionSpell", "FeastSpell",
            "CushionSpell", "FlyingSpell", "ChillHideSpell");

    private static final Set<String> DISPLACEMENT_SPELLS = Set.of(
            "BlinkSpell", "LaunchSpell", "BoltingSpell", "EndermanHandFocusSpell");

    private static final Set<String> SELF_CENTERED_AOE_SPELLS = Set.of(
            "WeakeningSpell", "WindHornSpell", "WhirlwindSpell", "ShockwaveSpell", "FrostNovaSpell",
            "DischargeSpell", "FireBlastSpell", "WarStompSpell", "FeastSpell", "TridentStormSpell",
            "TemblorClapSpell",
            "EMPSpell", "AmethystClusterSpell", "EarthShakeSpell", "DesertCrushSpell",
            "SandstormSpell", "ThunderRageSpell", "BattlefieldSpell",
            "HogChargeSpell");

    private static final Set<String> CONE_SPELLS = Set.of(
            "FireBreathSpell", "FrostBreathSpell", "WindBlastSpell", "SonicBoomSpell",
            "AshenBreathSpell", "VoidRuneSpell",
            "WitherBreathSpell");

    private static final Set<String> RANGED_SPELLS = Set.of(
            "ArrowRainSpell", "BioMineSpell", "BlizzardSpell", "BurrowingSpell", "EarthFistSpell",
            "ElectroOrbSpell", "EntanglingSpell", "EruptionSpell", "FangSpell", "FlameStrikeSpell",
            "GulfTentacleSpell", "HailSpell", "IceBouquetSpell", "IceChunkSpell",
            "LeechingSpell", "LightningSpell", "MeteorShowerSpell", "MonsoonSpell", "OvergrowthSpell",
            "QuakingSpell", "ShockingSpell", "SpikeSpell", "SwarmSpell", "TeethSpell",
            "ThunderboltSpell", "TidalSpell", "UpdraftSpell", "VoidRiftSpell", "WaterJetSpell",
            "BarricadeSpell",
            "StormSerpentSpell",
            "RunePrisonSpell");

    private static final Map<String, Double> SELF_CENTERED_FIXED_RADIUS = Map.ofEntries(
            Map.entry("TridentStormSpell", 8.0D),
            Map.entry("EMPSpell", 5.0D),
            Map.entry("AmethystClusterSpell", 10.0D),
            Map.entry("EarthShakeSpell", 15.0D),
            Map.entry("DesertCrushSpell", 12.0D),
            Map.entry("SandstormSpell", 8.0D),
            Map.entry("HogChargeSpell", 6.0D),
            Map.entry("ThunderRageSpell", 18.0D),
            Map.entry("BattlefieldSpell", 12.0D));

    private static final Map<String, Double> RANGED_FIXED_RANGE = Map.of("StormSerpentSpell",8.0D);

    private static final Set<String> SNEAK_SELF_CENTERED_SPELLS = Set.of("VoidRuneSpell", "TeethSpell");

    private static final Set<String> CLOSE_RANGE_SELF_CENTERED_SPELLS = Set.of(
            "DesertCrushSpell", "EarthShakeSpell", "AmethystClusterSpell");

    private static final Set<String> CLOSE_RANGE_WINDUP_SPELLS = Set.of("FlameStrikeSpell");

    public static final String INVASION_NS = "goety_invasion";
    public static final String INVOKER_FANGS_FOCUS = "invoker_fangs_focus";
    public static final String ILL_NECROMANCER_SHIELD_FOCUS = "ill_necromancer_shield_focus";

    private static final Set<String> UTILITY_SPELLS = Set.of(
            "EnderChestSpell", "CraftingSpell", "GlowLightSpell", "SoulLightSpell", "IlluminateSpell",
            "CommandSpell", "CallSpell", "TroopSpell", "RecallSpell", "SensingSpell",
            "FlyingSpell", "CushionSpell", "BlinkSpell", "EndWalkSpell", "TunnelSpell",
            "GrappleSpell", "TelekinesisSpell", "BanishSpell");

    private PlayerMobWandCasting() {
    }

    /** 已验证的旧战术映射。只认原命名空间，避免同名附属类意外继承。数据包在此之后覆盖。 */
    public static FocusProfile knownProfile(String id,Class<?> type,FocusProfile auto){
        String name=type.getSimpleName();
        boolean original=type.getName().startsWith("com.Polarice3.Goety.");
        boolean known=original || type.getName().startsWith("cn.blockforge.generated.goetysupreme.")
                || id.startsWith("goety_cataclysm:") || id.startsWith("goety_invasion:") || id.startsWith("goetyawaken:");
        if(!known)return auto;
        if(auto.evidence().contains("玩家强转") || auto.mode()==Mode.TOGGLE || auto.mode()==Mode.STAGED)return auto;
        if(auto.evidence().contains("玩家限定") && !name.equals("SakuraSpiritSummonSpell") && !name.equals("EndermanHandFocusSpell"))return auto;
        Role role;
        Target target=Target.ENEMY;
        Shape shape=auto.shape();
        if(original && Set.of("PulverizeSpell","RotationSpell","BurrowingSpell","CommandSpell","SensingSpell").contains(name)){
            role=Role.UTILITY;target=Target.NONE;
        }else if(SummonSpell.class.isAssignableFrom(type)){
            if(!auto.blocked().isEmpty() && !name.equals("SakuraSpiritSummonSpell"))return auto;
            role=Role.SUMMON;target=Target.GROUND;shape=Shape.GROUND;
        }else if(name.equals("SoulHealSpell")){role=Role.HEAL;target=Target.ALLY;shape=Shape.SELF_AREA;}
        else if(name.equals("WeakeningSpell")){role=Role.DEBUFF;shape=Shape.SELF_AREA;}
        else if(name.equals("ChargeSpell")){role=Role.CHARGE;target=Target.ALLY;shape=Shape.TOUCH;}
        else if(DISPLACEMENT_SPELLS.contains(name)){role=Role.DISPLACEMENT;target=Target.SELF;}
        else if(SELF_BUFF_SPELLS.contains(name)){role=Role.BUFF;target=Target.SELF;shape=Shape.NONE;}
        else if(UTILITY_SPELLS.contains(name)){role=Role.UTILITY;target=Target.NONE;}
        else if(name.equals("WindHornSpell")||name.equals("WindBlastSpell"))role=Role.CONTROL;
        else if(id.equals(INVASION_NS+":"+ILL_NECROMANCER_SHIELD_FOCUS))role=Role.SHIELD;
        else if(AOE_SPELLS.contains(name)||RANGED_SPELLS.contains(name)||CONE_SPELLS.contains(name)||SELF_CENTERED_AOE_SPELLS.contains(name))role=Role.DAMAGE;
        else return auto;
        if(role==Role.DAMAGE || role==Role.CONTROL){
            if(SELF_CENTERED_AOE_SPELLS.contains(name))shape=Shape.SELF_AREA;
            else if(CONE_SPELLS.contains(name))shape=Shape.CONE;
            else if(RANGED_SPELLS.contains(name))shape=Shape.LOCK;
        }
        var roles=java.util.EnumSet.of(role);
        if(name.equals("LeechingSpell"))roles.add(Role.DRAIN);
        String block=name.equals("WardingSpell")?"仅玩家可获得护卫值":"";
        return new FocusProfile(roles,target,shape,auto.mode(),block,null,null,auto.evidence(),"内置战术");
    }

    public record FocusEntry(ItemStack stack, ISpell spell, FocusSource source, boolean fromWand,
            int boundPackSlot, ItemStack wand, String itemId,FocusProfile profile) {

        public FocusEntry(ItemStack stack,ISpell spell,FocusSource source,boolean fromWand,int boundPackSlot,ItemStack wand){
            this(stack,spell,source,fromWand,boundPackSlot,wand,BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),null);
        }
        public FocusEntry {
            // 同一轮决策中的多次角色查询不再构造新键；预热和重载后下次收集即使用新档案。
            profile=FocusProfiles.get(itemId,spell);
        }

        public FocusEntry(ItemStack stack, ISpell spell, FocusSource source, boolean fromWand) {
            this(stack, spell, source, fromWand, -1,ItemStack.EMPTY);
        }

        public FocusEntry(ItemStack stack, ISpell spell, FocusSource source, boolean fromWand,int boundPackSlot) {
            this(stack,spell,source,fromWand,boundPackSlot,ItemStack.EMPTY);
        }

        public boolean rightStaff(){
            return !wand.isEmpty() && spell instanceof com.Polarice3.Goety.common.magic.Spell standard && standard.rightStaff(wand);
        }

        public boolean isBoundPackFocus() {
            return boundPackSlot >= 0;
        }

        public Item item() {
            return stack.getItem();
        }

        public boolean enabled(){return profile().usable();}
        public boolean isDamage(){return enabled() && profile().has(Role.DAMAGE);}
        public boolean isSummon() {
            return profile().has(Role.SUMMON);
        }

        public boolean isHeal() {
            return profile().has(Role.HEAL);
        }

        public boolean isChill() {
            return "ChillHideSpell".equals(spellName(spell));
        }

        public boolean isWeakening() {
            return profile().has(Role.DEBUFF) && !profile().has(Role.DAMAGE);
        }

        public boolean isCharge() {
            return profile().has(Role.CHARGE);
        }

        public boolean isSelfBuff() {
            return profile().has(Role.BUFF) && !isHeal() && !isDamage();
        }

        public boolean isDisplacement() {
            return profile().has(Role.DISPLACEMENT);
        }

        public boolean isTeleportDisplacement() {
            return "BlinkSpell".equals(spellName(spell))
                    || "EndermanHandFocusSpell".equals(spellName(spell));
        }

        public boolean isDashCharge() {
            return "BoltingSpell".equals(spellName(spell)) || cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.HOG.equals(itemId());
        }

        public boolean isSelfCenteredAoe() {
            return profile().shape()==Shape.SELF_AREA && !isHeal();
        }

        public boolean isConeSpell() {
            return profile().shape()==Shape.CONE;
        }

        public boolean isRangedSpell() {
            return switch(profile().shape()){
                case LOCK,RAY,CHAIN,PROJECTILE -> true;
                case GROUND -> !isSummon();
                default -> false;
            };
        }

        public boolean isWindBlast() {
            return "WindBlastSpell".equals(spellName(spell));
        }

        public boolean isControl() {
            return profile().has(Role.CONTROL) && !isWeakening() && !isDamage();
        }

        public boolean isUtility() {
            return !enabled() || profile().has(Role.UTILITY);
        }

        public boolean isAoe() {
            return isSelfCenteredAoe() || isConeSpell() || AOE_SPELLS.contains(spellName(spell));
        }

        public boolean isSneakSelfCentered() {
            return SNEAK_SELF_CENTERED_SPELLS.contains(spellName(spell));
        }

        public boolean isCloseRangeSelfCentered() {
            return CLOSE_RANGE_SELF_CENTERED_SPELLS.contains(spellName(spell));
        }

        public boolean isCloseRangeWindup() {
            return CLOSE_RANGE_WINDUP_SPELLS.contains(spellName(spell));
        }

        public boolean isNecroShield() {
            return isItem(INVASION_NS, ILL_NECROMANCER_SHIELD_FOCUS);
        }

        public boolean isItem(String namespace, String path) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item());
            return id != null && id.getNamespace().equals(namespace) && id.getPath().equals(path);
        }
    }

    public static boolean isItem(ItemStack stack, String namespace, String path) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && id.getNamespace().equals(namespace) && id.getPath().equals(path);
    }

    public static boolean isGoetyItem(ItemStack stack, String path) {
        return isItem(stack, "goety", path);
    }

    public static boolean isNamespace(ItemStack stack, String namespace) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && id.getNamespace().equals(namespace);
    }

    public interface FocusSource {
        ItemStack get();

        void set(ItemStack stack);

        static FocusSource of(Supplier<ItemStack> getter, Consumer<ItemStack> setter) {
            return new FocusSource() {
                @Override
                public ItemStack get() {
                    ItemStack stack = getter.get();
                    return stack == null ? ItemStack.EMPTY : stack;
                }

                @Override
                public void set(ItemStack stack) {
                    setter.accept(stack == null ? ItemStack.EMPTY : stack);
                }
            };
        }
    }

    private static String spellName(ISpell spell) {
        return spell == null ? "" : spell.getClass().getSimpleName();
    }

    public static List<FocusEntry> catalog(PlayerMobServant mob, ItemStack wand) {
        List<FocusEntry> entries = new ArrayList<>();
        if (wand == null || wand.isEmpty()) {
            return entries;
        }
        recoverLegacyWandFocus(mob, wand);
        ItemStack wandFocus = IWand.getFocus(wand);
        ItemStack boundPack = boundPackInWand(wand, wandFocus);
        if (boundPack != null) {
            addBoundPackFoci(entries, boundPack,wand);
        } else {
            addFocus(entries, wandFocus, null, true,wand);
        }

        var storage = mob.getServantStorage();
        for (int i = 0; i < mob.getActiveStorageSize(); i++) {
            int slot = i;
            ItemStack stack = storage.getItem(slot);
            if (addFocus(entries, stack, FocusSource.of(() -> storage.getItem(slot),
                    value -> storage.setItem(slot, value)), false,wand)) {
                continue;
            }
            addContainerFoci(entries, stack,wand);
        }
        cn.blockforge.generated.goetysupreme.compat.LadderEquipment.append(mob,wand,entries);
        return entries;
    }

    private static boolean addFocus(List<FocusEntry> entries, ItemStack stack, FocusSource source,
            boolean fromWand, ItemStack wand) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof IFocus focus)) {
            return false;
        }
        ISpell spell = focus.getSpell();
        if (spell == null) {
            return false;
        }
        FocusEntry entry=new FocusEntry(stack, spell, source, fromWand,-1,wand);
        if(entry.enabled())entries.add(entry);
        return true;
    }

    private static void addContainerFoci(List<FocusEntry> entries, ItemStack container,ItemStack wand) {
        if (container == null || container.isEmpty()) {
            return;
        }
        if (isBoundFocusPack(container)) {
            return;
        }
        IItemHandler handler = container.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (handler == null) {
            return;
        }
        for (int i = 0; i < handler.getSlots(); i++) {
            int slot = i;
            ItemStack inner = handler.getStackInSlot(slot);
            addFocus(entries, inner, FocusSource.of(() -> handler.getStackInSlot(slot), value -> {
                ItemStack current = handler.getStackInSlot(slot);
                if (!current.isEmpty()) {
                    handler.extractItem(slot, current.getCount(), false);
                }
                if (value != null && !value.isEmpty()) {
                    handler.insertItem(slot, value, false);
                }
            }), false,wand);
        }
    }

    private static IItemHandler wandHandler(ItemStack wand) {
        if (wand == null || wand.isEmpty()) {
            return null;
        }
        return wand.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
    }

    private static final String BOUND_FOCUS_PACK_NAMESPACE = "goeticlegacy";
    private static final String BOUND_FOCUS_PACK_PATH = "bound_focus_pack";

    private static final String BOUND_FOCUS_PACK_SELECTED_TAG = "SelectedSlot";

    public static boolean isBoundFocusPack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null
                && BOUND_FOCUS_PACK_NAMESPACE.equals(id.getNamespace())
                && BOUND_FOCUS_PACK_PATH.equals(id.getPath());
    }

    private static ItemStack boundPackInWand(ItemStack wand, ItemStack wandFocus) {
        IItemHandler handler = wandHandler(wand);
        if (handler != null && handler.getSlots() > 0) {
            ItemStack slot0 = handler.getStackInSlot(0);
            if (isBoundFocusPack(slot0)) {
                return slot0;
            }
        }
        return isBoundFocusPack(wandFocus) ? wandFocus : null;
    }

    private static void addBoundPackFoci(List<FocusEntry> entries, ItemStack pack,ItemStack wand) {
        IItemHandler handler = pack.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (handler == null) {
            return;
        }
        int selected = boundFocusPackSelectedSlot(pack, handler.getSlots());
        for (int i = 0; i < handler.getSlots(); i++) {
            int slot = i;
            ItemStack inner = handler.getStackInSlot(slot);
            if (inner == null || inner.isEmpty() || !(inner.getItem() instanceof IFocus focus)) {
                continue;
            }
            ISpell spell = focus.getSpell();
            if (spell == null) {
                continue;
            }
            FocusSource source = FocusSource.of(() -> handler.getStackInSlot(slot), value -> {
            });
            FocusEntry entry=new FocusEntry(inner, spell, source, slot == selected, slot,wand);
            if(entry.enabled())entries.add(entry);
        }
    }

    private static int boundFocusPackSelectedSlot(ItemStack pack, int slots) {
        CompoundTag tag = pack.getTag();
        int selected = tag != null && tag.contains(BOUND_FOCUS_PACK_SELECTED_TAG)
                ? tag.getInt(BOUND_FOCUS_PACK_SELECTED_TAG) : -1;
        return selected >= 0 && selected < slots ? selected : -1;
    }

    public static ItemStack boundFocusPackSelected(ItemStack pack) {
        if (!isBoundFocusPack(pack)) {
            return ItemStack.EMPTY;
        }
        IItemHandler handler = pack.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (handler == null) {
            return ItemStack.EMPTY;
        }
        int selected = boundFocusPackSelectedSlot(pack, handler.getSlots());
        if (selected < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = handler.getStackInSlot(selected);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    private static void recoverLegacyWandFocus(PlayerMobServant mob, ItemStack wand) {
        IItemHandler handler = wandHandler(wand);
        if (handler == null || handler.getSlots() <= 0) {
            return;
        }
        ItemStack embedded = handler.getStackInSlot(0);
        if (embedded.isEmpty() || !(embedded.getItem() instanceof IFocus)
                || isBoundFocusPack(embedded)) {
            return;
        }
        ItemStack recovery = handler.extractItem(0, embedded.getCount(), true).copy();
        if (recovery.isEmpty()) {
            return;
        }
        int count = recovery.getCount();
        mob.addStackToStorage(recovery);
        int moved = count - recovery.getCount();
        if (moved > 0) {
            handler.extractItem(0, moved, false);
        }
    }

    public static boolean isBuffFocus(PlayerMobServant mob, FocusEntry entry) {
        return entry != null && entry.enabled() && entry.isSelfBuff();
    }

    public static boolean isSupportOnlyCatalog(PlayerMobServant mob, ItemStack wand) {
        List<FocusEntry> entries = catalog(mob, wand);
        if (entries.isEmpty()) {
            return false;
        }
        for (FocusEntry entry : entries) {
            if (!(entry.isControl() || entry.isHeal() || entry.isChill() || entry.isWeakening() || entry.isCharge()
                    || entry.isDisplacement() || isBuffFocus(mob, entry))) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasUsableSupportFocus(PlayerMobServant mob, ItemStack wand) {
        for (FocusEntry entry : catalog(mob, wand)) {
            if (mob.isWandFocusOnCooldown(entry.itemId())) {
                continue;
            }
            if (entry.isHeal()) {
                if (healNeeded(mob, entry)) {
                    return true;
                }
            } else if (entry.isChill() || isBuffFocus(mob, entry)) {
                if (buffNeeded(mob, entry)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean selfHealNeeded(PlayerMobServant mob) {
        return mob.recoveryActive() || mob.getHealth() < mob.getMaxHealth() * SELF_HEAL_RATIO;
    }

    public static boolean healNeeded(PlayerMobServant mob, FocusEntry entry) {
        if (entry == null) {
            return false;
        }
        if(!selfHealNeeded(mob) && !allyHealNeeded(mob,entry))return false;
        if(entry.isItem("goety_ladder","soulhealpro_spell_focus")){
            // 阶梯直接以有效强效乘治疗量，没有额外的基础 1 级。不能把纯回魂当作急救。
            var owner=PlayerMobSoulAccount.owner(mob);
            if(owner==null)return false;
            int potency=entry.spell().defaultStats().getPotency()+ModAttributes.getPotency(owner,entry.spell())+mob.ladderPassives.potency(mob);
            try(var ignored=PlayerMobWandFocusContext.use(mob,entry.wand(),entry.stack())){
                if(com.Polarice3.Goety.utils.WandUtil.enchantedFocus(mob))potency+=com.Polarice3.Goety.utils.WandUtil.getPotencyLevel(mob);
            }
            if(potency<=0){
                cn.blockforge.generated.goetysupreme.entity.BattleTrace.note(mob,"治愈跳过","有效强效为零",entry.itemId());
                return false;
            }
        }
        return true;
    }

    public static boolean allyHealNeeded(PlayerMobServant mob, FocusEntry entry) {
        if (entry == null) {
            return false;
        }
        if(entry.profile().target()==Target.SELF)return false;
        boolean ladder=entry.isItem("goety_ladder","soulhealpro_spell_focus");
        double reach = ladder?32D:focusRadius(mob, entry) * 8.0D;
        if (reach <= 0.0D) {
            return false;
        }
        for (LivingEntity ally : mob.level().getEntitiesOfClass(LivingEntity.class,
                ladder?new net.minecraft.world.phys.AABB(mob.blockPosition()).inflate(reach):mob.getBoundingBox().inflate(reach))) {
            if (!ally.isAlive() || ally == mob || !isHealAlly(mob, ally)) {
                continue;
            }
            if (ally.getHealth() >= ally.getMaxHealth() * ALLY_HEAL_RATIO) {
                continue;
            }
            if (ladder || mob.distanceTo(ally) <= reach) {
                return true;
            }
        }
        return false;
    }

    public static boolean lowHealthAlly(PlayerMobServant mob, LivingEntity entity) {
        return entity != mob && isHealAlly(mob, entity) && entity.getHealth() < entity.getMaxHealth() * ALLY_HEAL_RATIO;
    }

    public static boolean isHealAlly(PlayerMobServant mob, LivingEntity entity) {
        if (entity == null || !entity.isAlive()) {
            return false;
        }
        if (entity == mob) {
            return true;
        }
        LivingEntity master = mob.getMasterOwner();
        if (master == null) {
            master = mob.getTrueOwner();
        }
        if (entity == master) {
            return true;
        }
        return MobUtil.areAllies(mob, entity) || MobUtil.getOwner(entity) == mob;
    }

    public static boolean buffNeeded(PlayerMobServant mob, FocusEntry entry) {
        if(entry.profile().mode()==Mode.TOGGLE)return mob.ladderPassives.wanted(mob,entry.spell());
        // Goety 的 WardingSpell 只为 Player 增加护卫值，生物施放不会产生效果。
        if (entry.spell().getClass() == com.Polarice3.Goety.common.magic.spells.WardingSpell.class) return false;
        if (entry.spell() instanceof com.Polarice3.Goety.common.magic.spells.IronHideSpell iron) {
            return mob.level() instanceof net.minecraft.server.level.ServerLevel server && iron.conditionsMet(server, mob);
        }
        // 壁垒的盾层由 Goety 的能力系统维护，不在药水效果列表中。
        if (entry.spell() instanceof com.Polarice3.Goety.common.magic.spells.BulwarkSpell bulwark) {
            return mob.level() instanceof net.minecraft.server.level.ServerLevel server && bulwark.conditionsMet(server, mob);
        }
        List<String> tracked = mob.getWandBuffEffects(entry.itemId());
        if (tracked.isEmpty()) {
            return true;
        }
        for (String id : tracked) {
            MobEffectInstance instance = effectById(mob, id);
            if (instance == null || instance.getDuration() <= BUFF_REFRESH_TICKS) {
                return true;
            }
        }
        return false;
    }

    private static MobEffectInstance effectById(LivingEntity mob, String id) {
        ResourceLocation wanted = ResourceLocation.tryParse(id);
        if (wanted == null) {
            return null;
        }
        for (MobEffectInstance instance : mob.getActiveEffects()) {
            if (wanted.equals(BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect()))) {
                return instance;
            }
        }
        return null;
    }

    public static boolean debuffNeeded(PlayerMobServant mob,FocusEntry entry,LivingEntity target){
        if(target==null || !target.isAlive() || isHealAlly(mob,target))return false;
        if(entry.isItem("goety_supreme","asphyxia_focus"))return target.getMobType()!=net.minecraft.world.entity.MobType.WATER
                && !target.hasEffect(MobEffects.WATER_BREATHING) && !target.hasEffect(MobEffects.CONDUIT_POWER)
                && !target.hasEffect(cn.blockforge.generated.goetysupreme.GeneratedMod.MALIGNASAUR_ASPHYXIA.get());
        if(!entry.isItem("goety_ladder","ill_deterrence_spell_focus") && !entry.isItem("goety_ladder","voidgravity_spell_focus")
                && !entry.isItem("goety_ladder","voidresonance_spell_focus"))return weakenNeeded(target);
        if(!net.minecraftforge.fml.ModList.get().isLoaded("goety_ladder"))return false;
        if(entry.isItem("goety_ladder","ill_deterrence_spell_focus")){
            try{
                if(!Boolean.TRUE.equals(entry.spell().getClass().getMethod("isValidTarget",LivingEntity.class,net.minecraft.world.entity.Entity.class)
                        .invoke(entry.spell(),mob,target)))return false;
            }catch(ReflectiveOperationException|LinkageError ex){return false;}
            return !target.hasEffect(MobEffects.WEAKNESS)||!target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
        }
        String effect=entry.isItem("goety_ladder","voidgravity_spell_focus")?"void_wane":"void_resonance";
        return effectById(target,"goety_ladder:"+effect)==null;
    }

    public static boolean weakenNeeded(LivingEntity target) {
        if (target == null || !target.isAlive()) {
            return false;
        }
        boolean hasSapped = GoetyEffects.SAPPED != null && target.hasEffect(GoetyEffects.SAPPED.get());
        if (hasSapped || target.hasEffect(MobEffects.WEAKNESS)) {
            return false;
        }
        return TargetImmunity.weakeningLands(target);
    }

    public static double focusRadius(PlayerMobServant mob, FocusEntry entry) {
        if(entry.isItem("goety_supreme","asphyxia_focus") && entry.spell() instanceof com.Polarice3.Goety.common.magic.Spell spell){
            LivingEntity owner=mob.getMasterOwner();
            return 8D*MalignasaurFocusAim.spellLevel(spell,buildStats(spell,owner!=null?owner:mob.getTrueOwner()),entry.wand(),
                    cn.blockforge.generated.goetysupreme.config.AsphyxiaFocusConfig.BASE_LEVEL.get(),
                    cn.blockforge.generated.goetysupreme.config.AsphyxiaFocusConfig.STAFF_LEVEL_BONUS.get());
        }
        if(entry.profile().radius()!=null)return entry.profile().radius();
        if(entry.isItem("goety_ladder","ill_deterrence_spell_focus")){
            if(!net.minecraftforge.fml.ModList.get().isLoaded("goety_ladder"))return 0;
            try{return ((Number)entry.spell().getClass().getMethod("areaRadius").invoke(entry.spell())).doubleValue()
                    +entry.stack().getEnchantmentLevel(ModEnchantments.RADIUS.get());}
            catch(ReflectiveOperationException|LinkageError ex){return 0;}
        }
        double base = entry.spell().defaultStats().getRadius();
        Double fixed = SELF_CENTERED_FIXED_RADIUS.get(spellName(entry.spell()));
        if (fixed != null) {
            base = fixed;
        }
        int enchant = entry.stack().getEnchantmentLevel(ModEnchantments.RADIUS.get());
        LivingEntity master = mob.getMasterOwner();
        if (master == null) {
            master = mob.getTrueOwner();
        }
        double attribute = master == null ? 0.0D : ModAttributes.getRadius(master);
        double radius=base+attribute+enchant;
        return switch(spellName(entry.spell())){
            case "AnnihilationOverloadSpell" -> cn.blockforge.generated.goetysupreme.compat.LadderAnnihilation.SLAM_RADIUS;
            case "RoundTeethSpell" -> radius+(entry.rightStaff()?1:0)+(entry.spell().typeStaff(entry.wand(),com.Polarice3.Goety.api.magic.SpellType.NETHER)?1:0);
            case "VoidVesselSpell" -> cn.blockforge.generated.goetysupreme.compat.ServantSpecialFocus.vesselRadius(entry,radius,focusRange(mob,entry));
            case "WindHornSpell" -> (int)radius*(entry.rightStaff()?2:1);
            case "QuakingSpell" -> (int)radius+(entry.rightStaff()?1:0);
            case "FrostNovaSpell","FireBlastSpell" -> radius+(entry.rightStaff()?0.5:0);
            case "VoidGravitySpell" -> entry.rightStaff()?radius*1.5:radius;
            case "VoidResonanceSpell" -> radius*(entry.rightStaff()?1.5:1)
                    +(!entry.wand().isEmpty() && entry.spell().typeStaff(entry.wand(),com.Polarice3.Goety.api.magic.SpellType.WIND)?3:0);
            default -> radius;
        };
    }

    public static double focusRange(PlayerMobServant mob, FocusEntry entry) {
        if(entry.isItem("goety_supreme","giant_hammer_focus"))return cn.blockforge.generated.goetysupreme.config.GiantHammerFocusConfig.RANGE.get();
        if(entry.profile().range()!=null && !entry.isItem("goety_supreme","ocean_breath_focus"))return entry.profile().range();
        String name = spellName(entry.spell());
        double base = entry.spell().defaultStats().getRange();
        Double fixed = entry.profile().range();
        if(fixed==null)fixed=RANGED_FIXED_RANGE.get(name);
        if (fixed != null) {
            base = fixed;
        }
        int enchant = entry.stack().getEnchantmentLevel(ModEnchantments.RANGE.get());
        LivingEntity master = mob.getMasterOwner();
        if (master == null) {
            master = mob.getTrueOwner();
        }
        double attribute = master == null ? 0.0D : ModAttributes.getRange(master);
        double reach=base+attribute;
        if(entry.isItem("goetyominous","atomic_bomb_focus"))return reach+5D*enchant;
        if(entry.isItem("goety_ladder","void_light_spell") || entry.isItem("goety_ladder","void_spell"))return 16D;
        if(entry.isItem("goety_supreme","ocean_breath_focus"))return reach+entry.spell().defaultStats().getRange()+enchant;
        if(entry.isWindBlast() && entry.rightStaff())reach*=2;
        return reach + (fixed != null ? enchant : enchant * 2);
    }

    public static double longestCastReach(PlayerMobServant mob, ItemStack wand) {
        double best = 0.0D;
        if (wand == null || wand.isEmpty()) {
            return best;
        }
        for (FocusEntry entry : catalog(mob, wand)) {
            if (entry.isDisplacement() || entry.isUtility()
                    || !(entry.isRangedSpell() || entry.isConeSpell())) {
                continue;
            }
            double reach = focusRange(mob, entry);
            if (reach > best) {
                best = reach;
            }
        }
        return best;
    }

    public static com.Polarice3.Goety.common.magic.SpellStat buildStats(ISpell spell,
            LivingEntity master) {
        var stats = spell.defaultStats();
        if (master == null) {
            return stats;
        }
        stats.increasePotency(ModAttributes.getPotency(master, spell));
        stats.increaseDuration(ModAttributes.getDuration(master));
        stats.increaseRange(ModAttributes.getRange(master));
        stats.increaseRadius(ModAttributes.getRadius(master));
        stats.increaseBurning(ModAttributes.getBurning(master));
        stats.increaseVelocity(ModAttributes.getVelocity(master));
        return stats;
    }
}
