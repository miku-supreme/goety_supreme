package cn.blockforge.generated.goetysupreme.util;

import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.registries.ForgeRegistries;
import cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat;
import cn.blockforge.generated.goetysupreme.entity.AbstractJerotesServant;
import cn.blockforge.generated.goetysupreme.entity.SerponChariotServant;
import cn.blockforge.generated.goetysupreme.entity.SerponCrossbowTurretServant;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;

/**
 * 蛇龙战车 / 蛇龙弩台「机器仆从」的共用召唤工具。
 *
 * <p>这两台机器有两个来源：
 * <ul>
 *   <li>原版 J 村的 {@code jerotesvillage:serpon_chariot_item} / {@code serpon_crossbow_turret_item}
 *       （右键生成对应实体）；</li>
 *   <li>本模组新增的机器聚晶（{@code SerponMachineSummonSpell}）。</li>
 * </ul>
 * 两条路都要产出<b>同一个</b>仆从实体、共用<b>同一个</b>名额，所以判定 / 计数 / 生成
 * 全部收在这里，避免两份实现各算各的。
 *
 * <p>软依赖：本类不引用任何 {@code com.jerotes.*} 类型，J 村的物品 / 实体 / 效果全部按
 * {@link ResourceLocation} 到注册表里查；未装 J 村时所有方法都直接返回 null / 0 / false。
 */
public final class SerponMachineSummons {

    /**
     * 「这台机器是本模组召唤出来的」标记，写在实体的 {@code getPersistentData()} 里。
     *
     * <p>用途：父级事件 / 拦截逻辑需要区分「我们生成的仆从」和「J 村原版生成的同种机器」，
     * 读这个布尔值即可，不必再比对实体类型 + 主人。
     */
    public static final String MARKER_NBT = "GoetySupremeSerponMachine";

    /**
     * 两种机器各自共享的名额上限。
     *
     * <p>用户口径（2026-12-12）：<b>每种种类的上限都是 4</b>，原版物品召唤与聚晶召唤
     * 共用同一个计数。这里写死常量而不读 config，是因为本轮不允许改
     * {@code config/}；如果要接 config，把 {@link #SHARED_CAP} 换成对应配置项即可，
     * 其余调用点不用动。
     */
    public static final int SHARED_CAP = 4;

    /** J 村 {@code serpon_credential} 效果：详见 {@code SerponCredential}（JV :23-53）。 */
    private static final ResourceLocation SERPON_CREDENTIAL_EFFECT =
            new ResourceLocation(JerotesVillageCompat.JEROTES_VILLAGE_MOD_ID, "serpon_credential");

    /** 上限提示：沿用本工程既有键（zh_cn / en_us 都有）。 */
    public static final String LIMIT_MESSAGE_KEY = "msg.goety_supreme.servant_limit_reached";

    /** 带标记的原版机器物品的说明行；父级需在 lang 里补这个键（本文件范围不含资源）。 */
    public static final String TOOLTIP_KEY = "tooltip.goety_supreme.serpon_machine_item";

    private SerponMachineSummons() {
    }

    /**
     * 两种机器。
     *
     * <p>原版 id 照 J 村注册表：
     * {@code JerotesVillageItems#SERPON_CHARIOT_ITEM}（:705）、
     * {@code #SERPON_CROSSBOW_TURRET_ITEM}（:707）；
     * 实体 id 照 {@code JerotesVillageEntityType}（:516 / :519）。
     */
    public enum Kind {
        CHARIOT("serpon_chariot_item", "serpon_chariot"),
        TURRET("serpon_crossbow_turret_item", "serpon_crossbow_turret");

        private final ResourceLocation originalItemId;
        private final ResourceLocation originalEntityId;

        Kind(String itemPath, String entityPath) {
            this.originalItemId =
                    new ResourceLocation(JerotesVillageCompat.JEROTES_VILLAGE_MOD_ID, itemPath);
            this.originalEntityId =
                    new ResourceLocation(JerotesVillageCompat.JEROTES_VILLAGE_MOD_ID, entityPath);
        }

        /** J 村生成该机器用的物品，例如 {@code jerotesvillage:serpon_chariot_item}。 */
        public ResourceLocation originalItemId() {
            return this.originalItemId;
        }

        /** J 村该机器自己的实体 id，例如 {@code jerotesvillage:serpon_chariot}。 */
        public ResourceLocation originalEntityId() {
            return this.originalEntityId;
        }

        /** 我们自己的仆从实体类型；未装 J 村（延迟注册未注册）时返回 null。 */
        @Nullable
        public EntityType<? extends Mob> servantType() {
            if (!JerotesVillageCompat.isJerotesVillageLoaded()) {
                return null;
            }
            switch (this) {
                case CHARIOT:
                    return ModEntityTypes.SERPON_CHARIOT_SERVANT.isPresent()
                            ? ModEntityTypes.SERPON_CHARIOT_SERVANT.get()
                            : null;
                case TURRET:
                    return ModEntityTypes.SERPON_CROSSBOW_TURRET_SERVANT.isPresent()
                            ? ModEntityTypes.SERPON_CROSSBOW_TURRET_SERVANT.get()
                            : null;
                default:
                    return null;
            }
        }

        /** 实体类型是否属于「本种类」。 */
        public boolean matches(EntityType<?> type) {
            EntityType<? extends Mob> own = servantType();
            return own != null && own == type;
        }

        /**
         * 生成之后要补的两件事：
         * <ol>
         *   <li>弩台：把原物品上的多重射击 / 快速装填 / 穿透等级搬到实体上
         *       （照 {@code SerponCrossbowTurretItem#useOn}，JV :35-42）；</li>
         *   <li><b>聚晶召唤 + 施法者身上有 {@code serpon_credential} 效果</b>时，机器直接进入自主模式：
         *       战车 {@code setAutoPilot(true)}、弩台 {@code setAutoTargeting(true)}。</li>
         * </ol>
         *
         * <p>注意（用户 2026-12-12 纠正）：<b>不给机器本身加任何效果</b>。credential 是
         * <b>施法者</b>身上的标记，只用来决定“要不要一召唤就自主”。
         *
         * @param sourceStack 原版物品堆叠；聚晶召唤时传 {@link ItemStack#EMPTY}
         * @param summoner    召唤者（物品路径 = 玩家，聚晶路径 = 施法者）
         * @param focusSummon 是否来自聚晶；只有聚晶召唤才会读 credential 自动激活
         */
        public void activate(AbstractJerotesServant servant, @Nullable ItemStack sourceStack,
                @Nullable LivingEntity summoner, boolean focusSummon) {
            if (servant == null) {
                return;
            }
            if (this == TURRET && servant instanceof SerponCrossbowTurretServant turret
                    && sourceStack != null && !sourceStack.isEmpty()) {
                turret.setMultishotLevel(sourceStack.getEnchantmentLevel(Enchantments.MULTISHOT));
                turret.setQuickChargeLevel(sourceStack.getEnchantmentLevel(Enchantments.QUICK_CHARGE));
                turret.setPiercingLevel(sourceStack.getEnchantmentLevel(Enchantments.PIERCING));
            }
            if (!focusSummon || summoner == null || !hasSerponCredential(summoner)) {
                return;
            }
            if (servant instanceof SerponChariotServant chariot) {
                chariot.setAutoPilot(true);
            } else if (servant instanceof SerponCrossbowTurretServant turret) {
                turret.setAutoTargeting(true);
            }
        }

        /** 按原版物品 id 反查种类；不是这两种机器物品时返回 null。 */
        @Nullable
        public static Kind byOriginalItem(@Nullable ItemStack stack) {
            if (stack == null || stack.isEmpty()) {
                return null;
            }
            return byOriginalItemId(ForgeRegistries.ITEMS.getKey(stack.getItem()));
        }

        /** 按原版物品 id 反查种类。 */
        @Nullable
        public static Kind byOriginalItemId(@Nullable ResourceLocation id) {
            if (id == null) {
                return null;
            }
            for (Kind kind : values()) {
                if (kind.originalItemId.equals(id)) {
                    return kind;
                }
            }
            return null;
        }

        /** 按 J 村原版实体 id 反查种类。 */
        @Nullable
        public static Kind byOriginalEntityId(@Nullable ResourceLocation id) {
            if (id == null) {
                return null;
            }
            for (Kind kind : values()) {
                if (kind.originalEntityId.equals(id)) {
                    return kind;
                }
            }
            return null;
        }

        /** 按 J 村原版实体反查种类。 */
        @Nullable
        public static Kind byOriginalEntity(@Nullable Entity entity) {
            if (entity == null) {
                return null;
            }
            return byOriginalEntityId(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()));
        }
    }

    /** 未装 J 村时并不存在这两种机器，所有入口先过这一关。 */
    public static boolean isAvailable() {
        return JerotesVillageCompat.isJerotesVillageLoaded();
    }

    /** 该玩家名下某一类机器已有的数量（原版物品召唤 + 聚晶召唤一起算）。 */
    public static int countOwned(ServerLevel level, @Nullable UUID owner, Kind kind) {
        if (level == null || owner == null || kind == null || !isAvailable()) {
            return 0;
        }
        Predicate<EntityType<?>> matches = kind::matches;
        return ServantLimits.countOwned(level, owner, matches);
    }

    /** 该玩家这一类机器还能再召几台（0 ~ {@link #SHARED_CAP}）。 */
    public static int remainingSlots(ServerLevel level, @Nullable UUID owner, Kind kind) {
        return Math.max(0, Math.min(SHARED_CAP, SHARED_CAP - countOwned(level, owner, kind)));
    }

    /** 名额是否还有空位。 */
    public static boolean hasRoom(ServerLevel level, @Nullable UUID owner, Kind kind) {
        return remainingSlots(level, owner, kind) > 0;
    }

    /**
     * 组装一台机器仆从：摆位置、落地、<b>finalizeSpawn 前后各给一次 owner</b>、强制持久化、写标记、
     * 再补 {@link Kind#activate} 的额外数据。<b>不</b>加入世界，方便调用方在 add 之前继续调
     * {@code setLimitedLife} 等（照 {@code SerponSummonSpell#summon} 的顺序）。
     */
    @Nullable
    public static AbstractJerotesServant prepare(ServerLevel level, Kind kind,
            double x, double y, double z, float yRot,
            @Nullable LivingEntity owner, @Nullable ItemStack sourceStack, boolean focusSummon) {
        if (level == null || kind == null || !isAvailable()) {
            return null;
        }
        EntityType<? extends Mob> type = kind.servantType();
        if (type == null) {
            return null;
        }
        Entity created = type.create(level);
        if (!(created instanceof AbstractJerotesServant servant)) {
            return null;
        }
        servant.moveTo(x, y, z, yRot, 0.0F);
        // 不做 moveDownToGround：原版物品是「点哪放哪、Y+1」，聚晶路径由调用方自己决定是否吸地。
        // owner 顺序照 PORTING_RULES「召唤机制规则」：finalizeSpawn 之前先设，之后补一次。
        if (owner != null) {
            servant.setTrueOwner(owner);
        }
        servant.finalizeSpawn(level, level.getCurrentDifficultyAt(servant.blockPosition()),
                MobSpawnType.MOB_SUMMONED, null, null);
        if (owner != null) {
            servant.setTrueOwner(owner);
        }
        servant.setPersistenceRequired();
        servant.setHasLifespan(false);
        CompoundTag data = servant.getPersistentData();
        data.putBoolean(MARKER_NBT, true);
        kind.activate(servant, sourceStack, owner, focusSummon);
        return servant;
    }

    /**
     * {@link #prepare} + 加入世界，失败时丢弃。给「原版物品 / 刷怪蛋 / 命令」这类
     * 一次性生成一条龙的入口用。
     */
    @Nullable
    public static AbstractJerotesServant spawn(ServerLevel level, Kind kind,
            double x, double y, double z, float yRot,
            @Nullable LivingEntity owner, @Nullable ItemStack sourceStack, boolean focusSummon) {
        AbstractJerotesServant servant =
                prepare(level, kind, x, y, z, yRot, owner, sourceStack, focusSummon);
        if (servant == null) {
            return null;
        }
        if (!level.addFreshEntity(servant)) {
            servant.discard();
            return null;
        }
        return servant;
    }

    /** 实体身上是否带本模组的机器标记。 */
    public static boolean isMarked(@Nullable Entity entity) {
        if (entity == null) {
            return false;
        }
        CompoundTag data = entity.getPersistentData();
        return data.getBoolean(MARKER_NBT);
    }

    /**
     * 施法者身上是否带 J 村 {@code serpon_credential} 效果。
     *
     * <p>用户口径（2026-12-12）：这个效果只当「一召唤就让机器自主」的开关用，
     * <b>不会</b>被复制到机器身上。
     */
    public static boolean hasSerponCredential(@Nullable LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        MobEffect credential = ForgeRegistries.MOB_EFFECTS.getValue(SERPON_CREDENTIAL_EFFECT);
        return credential != null && entity.hasEffect(credential);
    }
}
