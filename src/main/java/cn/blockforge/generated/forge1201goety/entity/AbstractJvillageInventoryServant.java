package cn.blockforge.generated.goetysupreme.entity;

import com.jerotes.jerotes.entity.Interface.InventoryEntity;
import com.jerotes.jerotes.util.Main;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import cn.blockforge.generated.goetysupreme.entity.AbstractJerotesServant;
import cn.blockforge.generated.goetysupreme.entity.AbstractJvillageInventoryServant;
import cn.blockforge.generated.goetysupreme.GeneratedMod;

public abstract class AbstractJvillageInventoryServant extends AbstractJerotesServant
        implements InventoryEntity {

    public static final int INVENTORY_COUNT = 8;

    private static final EntityDataAccessor<Boolean> DATA_CAN_CHANGE_INVENTORY =
            SynchedEntityData.defineId(AbstractJvillageInventoryServant.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_CAN_CHANGE_MELEE_OR_RANGE =
            SynchedEntityData.defineId(AbstractJvillageInventoryServant.class, EntityDataSerializers.BOOLEAN);

    private final SimpleContainer servantInventory = new SimpleContainer(INVENTORY_COUNT);

    private boolean inventoryDropped;

    private boolean coolingShieldStored;

    public AbstractJvillageInventoryServant(
            EntityType<? extends AbstractJvillageInventoryServant> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_CAN_CHANGE_INVENTORY, Boolean.TRUE);
        entityData.define(DATA_CAN_CHANGE_MELEE_OR_RANGE, Boolean.TRUE);
    }

    @Override
    public SimpleContainer mobInventory() {
        return servantInventory;
    }

    // 原仓库每次最多交换一格。换甲属永久升级，主副手的战术切换则保留实物。
    @Override public void changeInventory(net.minecraft.world.entity.Mob entity){
        // 仓库原生换装会写入护甲槽，锁甲兵种不能从背包自动穿戴。
        if(this instanceof FlamoarServant || this instanceof SerponRioter)return;
        if(entity!=this || level().isClientSide){InventoryEntity.super.changeInventory(entity);return;}
        var prior=new java.util.ArrayList<ItemStack>();
        for(var old:getArmorSlots())if(cn.blockforge.generated.goetysupreme.util.FocusIssued.locked(old))prior.add(old);
        InventoryEntity.super.changeInventory(entity);
        if(!prior.isEmpty())for(int i=0;i<inventoryCount();i++){
            ItemStack item=mobInventory().getItem(i);
            if(!item.isEmpty() && prior.stream().anyMatch(old->old==item))mobInventory().setItem(i,ItemStack.EMPTY);
        }
    }

    @Override
    public int inventoryCount() {
        return INVENTORY_COUNT;
    }

    @Override
    public void tick() {
        boolean shieldCoolingWithTwoHandedWeapon = !level().isClientSide()
                && hasBlockableTwoHandedWeapon() && !shieldCanUseForThisServant();
        if (shieldCoolingWithTwoHandedWeapon && getOffhandItem().getItem() instanceof ShieldItem) {
            coolingShieldStored = storeCoolingShield() || coolingShieldStored;
        }
        super.tick();
        if (level().isClientSide()) {
            return;
        }
        // 只有本功能确实把冷却盾放入库存后才调用原生换装逻辑，避免扩展到其他 J 村仆从。
        if (!coolingShieldStored || shieldCoolingWithTwoHandedWeapon) {
            return;
        }
        if (!getOffhandItem().isEmpty()) {
            return;
        }
        if (!hasCoolingShieldInInventory()) {
            coolingShieldStored = false;
            return;
        }
        if (!shieldCanUseForThisServant()) {
            return;
        }
        cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat.changeInventory(this);
        if (getOffhandItem().getItem() instanceof ShieldItem) {
            coolingShieldStored = false;
        }
    }

    private boolean hasBlockableTwoHandedWeapon() {
        return cn.blockforge.generated.goetysupreme.compat.JerotesVillageCompat
                .isBlockableTwoHandedWeapon(getMainHandItem());
    }

    private boolean shieldCanUseForThisServant() {
        if (this instanceof AbstractSerpon serpon) {
            return serpon.shieldCanUse();
        }
        if (this instanceof AbstractSedimentServant sediment) {
            return sediment.shieldCanUse();
        }
        return true;
    }

    private boolean storeCoolingShield() {
        for (int i = 0; i < inventoryCount(); ++i) {
            if (mobInventory().getItem(i).isEmpty()) {
                ItemStack shield = getOffhandItem();
                if (!(shield.getItem() instanceof ShieldItem)) {
                    return false;
                }
                if (isUsingItem()) {
                    stopUsingItem();
                }
                setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                mobInventory().setItem(i, shield);
                return true;
            }
        }
        return false;
    }

    private boolean hasCoolingShieldInInventory() {
        for (int i = 0; i < inventoryCount(); ++i) {
            if (mobInventory().getItem(i).getItem() instanceof ShieldItem) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isCanChangeInventory() {
        return entityData.get(DATA_CAN_CHANGE_INVENTORY);
    }

    @Override
    public void setCanChangeInventory(boolean value) {
        entityData.set(DATA_CAN_CHANGE_INVENTORY, value);
    }

    @Override
    public boolean isCanChangeMeleeOrRange() {
        return entityData.get(DATA_CAN_CHANGE_MELEE_OR_RANGE);
    }

    @Override
    public void setCanChangeMeleeOrRange(boolean value) {
        entityData.set(DATA_CAN_CHANGE_MELEE_OR_RANGE, value);
    }

    public boolean openServantInventory(Player player, InteractionHand hand) {
        if(cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(this))return true;
        if (hand != InteractionHand.MAIN_HAND || !player.isSecondaryUseActive()
                || !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()
                || !isAlive()) {
            return false;
        }
        if (!level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
            // 仅这两种锁槽仆从允许创造编辑；J 村还会独立检查原装备能否取下。
            boolean creativeEdit=serverPlayer.isCreative() && (this instanceof FlamoarServant || this instanceof SerponRioter);
            boolean hands=creativeEdit || !(this instanceof FlamoarServant);
            boolean armor=creativeEdit || (hands && !(this instanceof SerponRioter));
            Main.openMobInventoryGui(serverPlayer,this,creativeEdit,true,hands,hands,armor,armor,armor,armor);
        }
        return true;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide() && !inventoryDropped && !cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(this)) {
            inventoryDropped = true;
            cn.blockforge.generated.goetysupreme.util.FocusIssued.discardIssued(servantInventory);
            Containers.dropContents(level(), this, servantInventory);
            servantInventory.clearContent();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("ServantInventory", servantInventory.createTag());
        tag.putBoolean("CoolingShieldStored", coolingShieldStored);
        tag.putBoolean("CanChangeInventory", isCanChangeInventory());
        tag.putBoolean("CanChangeMeleeOrRange", isCanChangeMeleeOrRange());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ServantInventory")) {
            servantInventory.fromTag(tag.getList("ServantInventory", Tag.TAG_COMPOUND));
        }
        coolingShieldStored = tag.getBoolean("CoolingShieldStored");
        if (tag.contains("CanChangeInventory")) {
            setCanChangeInventory(tag.getBoolean("CanChangeInventory"));
        }
        if (tag.contains("CanChangeMeleeOrRange")) {
            setCanChangeMeleeOrRange(tag.getBoolean("CanChangeMeleeOrRange"));
        }
    }
}
