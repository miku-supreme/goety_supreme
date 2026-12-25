package cn.blockforge.generated.goetysupreme.gui;

import java.util.function.Predicate;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.ClickType;
import cn.blockforge.generated.goetysupreme.entity.PickupPolicy;
import cn.blockforge.generated.goetysupreme.entity.ServantExperience;
import cn.blockforge.generated.goetysupreme.data.SquadBook;
import cn.blockforge.generated.goetysupreme.data.Squads;
import cn.blockforge.generated.goetysupreme.network.ServantPanel;
import cn.blockforge.generated.goetysupreme.network.ModNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import cn.blockforge.generated.goetysupreme.util.GoetyStaffGuard;
import cn.blockforge.generated.goetysupreme.util.ModMenus;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import cn.blockforge.generated.goetysupreme.gui.PlayerMobServantInventoryMenu;

public final class PlayerMobServantInventoryMenu extends AbstractContainerMenu {

    public static final int STORAGE_SIZE = PlayerMobServant.STORAGE_SIZE;

    public static final int ARCANE_STORAGE_SIZE = PlayerMobServant.ARCANE_STORAGE_SIZE;

    public static final int STORAGE_X = 140;
    public static final int STORAGE_Y = 45;
    public static final int ARMOR_X = 12;
    public static final int HAND_X = STORAGE_X-22;
    public static final int FLAG_X = HAND_X;

    private static final int STORAGE_COLUMNS = 5;

    private final Inventory playerInventory;
    @Nullable
    private final PlayerMobServant servant;

    private final int storageSize;
    private final int slotArmorFirst;
    private final int slotHandFirst;
    private final int slotPlayerFirst;
    public int page;
    private int amount=1;
    private boolean all,replaceAmount=true;
    private static final int[] PRESETS={1,10,100,1000};
    private int transferResult;
    public CompoundTag panel=new CompoundTag();
    private boolean global,confirm;
    private int offset;
    private UUID selected,confirmTeam;
    public static final int ROWS=5;
    public static final int INVENTORY_X=44;

    public PlayerMobServantInventoryMenu(int windowId, Inventory playerInventory, PlayerMobServant servant) {
        super(ModMenus.PLAYER_MOB_INVENTORY.get(), windowId);
        this.playerInventory = playerInventory;
        this.servant = servant;
        this.storageSize = servant == null ? STORAGE_SIZE : servant.getActiveStorageSize();
        SimpleContainer storage = servant == null
                ? new SimpleContainer(ARCANE_STORAGE_SIZE)
                : servant.getServantStorage();
        EquipmentSlot[] armorOrder = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET};

        int rows = this.getStorageRows();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < STORAGE_COLUMNS; col++) {
                addSlot(new Slot(storage, row * STORAGE_COLUMNS + col,
                        STORAGE_X + col * 18, STORAGE_Y + row * 18){@Override public boolean isActive(){return page==0;}});
            }
        }
        this.slotArmorFirst = this.storageSize;
        if (servant != null) {
            for (int i = 0; i < 4; i++) {
                EquipmentSlot slot = armorOrder[i];
                addSlot(new MobEquipSlot(servant, slot, ARMOR_X, STORAGE_Y + i * 18,
                        stack -> isArmorForSlot(stack, slot)));
            }
            addSlot(new MobEquipSlot(servant, EquipmentSlot.MAINHAND, HAND_X, this.getHandY(),
                    stack -> !isArmor(stack)));
            addSlot(new MobEquipSlot(servant, EquipmentSlot.OFFHAND, HAND_X, this.getHandY()+18,
                    stack -> !isArmor(stack)));
        } else {
            SimpleContainer fallback = new SimpleContainer(6);
            for (int i = 0; i < 4; i++) {
                addSlot(new Slot(fallback, i, ARMOR_X, STORAGE_Y + i * 18));
            }
            addSlot(new Slot(fallback, 4, HAND_X, this.getHandY()));
            addSlot(new Slot(fallback, 5, HAND_X, this.getHandY()+18));
        }
        this.slotHandFirst = this.slotArmorFirst + 4;
        addSlot(new Slot(servant==null?new SimpleContainer(1):servant.commandBannerSlot(),0,FLAG_X,getHandY()+54){
            @Override public boolean isActive(){return page==0;}
            @Override public boolean mayPlace(ItemStack stack){return isBanner(stack);}
            @Override public int getMaxStackSize(){return 1;}
        });
        this.slotPlayerFirst = this.slotHandFirst + 3;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        INVENTORY_X + col * 18, this.getPlayerInvY() + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, INVENTORY_X + col * 18, this.getHotbarY()));
        }
    }

    public int getStorageSize() {
        return this.storageSize;
    }

    public int getStorageRows() {
        return this.storageSize / STORAGE_COLUMNS;
    }

    public int getSlotArmorFirst() {
        return this.slotArmorFirst;
    }

    public int getSlotHandFirst() {
        return this.slotHandFirst;
    }

    public int getHandY() {
        return STORAGE_Y;
    }

    public int getPlayerInvY() {
        return 154;
    }

    public int getHotbarY() {
        return this.getPlayerInvY() + 58;
    }

    public int getImageHeight() {
        return this.getHotbarY() + 26;
    }

    public int getInventoryLabelY() {
        return this.getPlayerInvY() - 11;
    }

    public PlayerMobServantInventoryMenu(int windowId, Inventory playerInventory, FriendlyByteBuf buf) {
        this(windowId, playerInventory, resolveServant(playerInventory, buf.readInt()));
    }

    @Nullable
    private static PlayerMobServant resolveServant(Inventory playerInventory, int entityId) {
        Player player = playerInventory.player;
        if (player.level().isClientSide) {
            net.minecraft.world.entity.Entity entity = player.level().getEntity(entityId);
            return entity instanceof PlayerMobServant servant ? servant : null;
        }
        return null;
    }

    @Nullable
    public PlayerMobServant getServant() {
        return servant;
    }

    @Override public void clicked(int slot,int button,ClickType type,Player player){
        if(!stillValid(player) || page!=0 && (slot>=0 && slot<slotPlayerFirst || type==ClickType.PICKUP_ALL || type==ClickType.QUICK_CRAFT))return;
        super.clicked(slot,button,type,player);
    }
    @Override public boolean canTakeItemForPickAll(ItemStack stack,Slot slot){return slot.isActive() && super.canTakeItemForPickAll(stack,slot);}
    @Override public boolean canDragTo(Slot slot){return slot.isActive() && super.canDragTo(slot);}

    @Override public boolean clickMenuButton(Player player,int id){
        if(!(player instanceof ServerPlayer p) || p.containerMenu!=this || !stillValid(p) || p.isSpectator())return false;
        if(id>=0 && id<4 || id==45){
            if(page==4 && id==2)global=false;
            page=id==45?4:id;confirm=false;selected=null;offset=0;transferResult=0;replaceAmount=true;
        }
        else if(page==4){
            transferResult=0;
            if(id>=90 && id<=99){
                long value=(replaceAmount?0:amount)*10L+id-90;
                if(value>Integer.MAX_VALUE)return false;
                amount=(int)value;replaceAmount=false;all=false;
            }else if(id==100){amount=all?0:amount/10;all=false;replaceAmount=false;}
            else if(id>=101 && id<=105){all=id==105;amount=all?0:PRESETS[id-101];replaceAmount=true;}
            else if(id==106 || id==107){
                transferResult=servant.experience.transfer(p,amount,id==106,all)?1:-1;
                replaceAmount=true;
            }else if(id==108 || id==109){
                amount=(int)Math.max(0L,Math.min(Integer.MAX_VALUE,(long)amount+(id==108?-1:1)));
                all=false;replaceAmount=true;
            }else return false;
        }
        else if(page==1){
            var book=SquadBook.get(p.serverLevel());var team=book.leading(servant.getUUID());
            if(team==null || !team.owner.equals(p.getUUID()))return false;
            if(id==8 || id==6){
                if(id==6 && confirm && team.id.equals(confirmTeam)){
                    Squads.disband(p.serverLevel(),p,servant);confirm=false;selected=null;
                }else if(id==8){confirm=true;confirmTeam=team.id;}else return false;
            }else{
                confirm=false;
                if(id==4 || id==5){offset=Math.max(0,Math.min(team.size()-ROWS,offset+(id==4?-1:1)));selected=null;}
                else if(id>=10 && id<10+ROWS){
                    var row=panel.getCompound("row"+(id-10));if(!row.hasUUID("id"))return false;
                    UUID key=row.getUUID("id");if(book.assigned(key)!=team)return false;selected=key;
                }else if(id==7 && selected!=null && book.assigned(selected)==team){
                    book.leave(selected);
                    for(var level:p.server.getAllLevels())if(level.getEntity(selected) instanceof Mob m)Squads.clearAssignment(m);
                    selected=null;
                }else if(id!=9)return false;
            }
        }else if(page==2){
            var storage=global?PickupPolicy.personal(p):servant.getPersistentData();
            if(id==20)global=!global;
            else if(id==21){storage.remove(PickupPolicy.KEY);if(!global)storage.remove(ServantExperience.LOCAL_RETAIN);}
            else if(id==44 && !global)storage.putBoolean(ServantExperience.LOCAL_RETAIN,!servant.experience.retain(p));
            else{
                CompoundTag policy=PickupPolicy.effective(servant,p,global).copy();
                if(id>=24 && id<=24+PickupPolicy.RETAIN)policy.putInt("Mask",policy.getInt("Mask")^(1<<(id-24)));
                else if(id>=50 && id<50+PickupPolicy.SIZE && !getCarried().isEmpty()){
                    String key=net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(getCarried().getItem()).toString();
                    for(int i=0;i<PickupPolicy.SIZE;i++)if(key.equals(policy.getString("i"+i)))policy.remove("i"+i);
                    policy.putString("i"+(id-50),key);
                }else if(id>=70 && id<70+PickupPolicy.SIZE)policy.remove("i"+(id-70));
                else return false;
                storage.put(PickupPolicy.KEY,policy);
            }
        }else return false;
        sync(p);return true;
    }
    @Override public void broadcastChanges(){
        super.broadcastChanges();
        if(playerInventory.player instanceof ServerPlayer p && p.containerMenu==this && stillValid(p))sync(p);
    }
    private java.util.List<UUID> roster=java.util.List.of();
    private SquadBook.Team rosterTeam;
    private long rosterRevision=-1;
    private void sync(ServerPlayer p){
        CompoundTag now=new CompoundTag();now.putInt("page",page);
        if(page==4){
            now.putInt("balance",servant.experience.balance());now.putInt("wallet",ServantExperience.available(p));
            now.putInt("amount",amount);now.putBoolean("all",all);now.putInt("result",transferResult);
            now.putBoolean("retain",servant.experience.retain(p));
        }else if(page==2){
            now.putBoolean("global",global);
            now.putBoolean("custom",(global?PickupPolicy.personal(p):servant.getPersistentData()).contains(PickupPolicy.KEY,10)
                    || !global && servant.getPersistentData().contains(ServantExperience.LOCAL_RETAIN));
            now.putBoolean("keep",global?PickupPolicy.bit(PickupPolicy.effective(servant,p,true),PickupPolicy.RETAIN):servant.experience.retain(p));
            now.putBoolean("master",cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig.AUTO_PICKUP_ENABLED.get());
            now.put("filter",PickupPolicy.effective(servant,p,global).copy());
        }else{
            var book=SquadBook.get(p.serverLevel());var team=book.leading(servant.getUUID());
            if(team!=null && team.owner.equals(p.getUUID())){
                now.putInt("members",team.size());now.putBoolean("active",!servant.commandBanner().isEmpty());
                if(page==1){
                    if(rosterTeam!=team || rosterRevision!=team.revision()){
                        roster=team.roster();rosterTeam=team;rosterRevision=team.revision();
                        if(selected!=null && book.assigned(selected)!=team)selected=null;
                    }
                    offset=Math.max(0,Math.min(offset,roster.size()-ROWS));now.putInt("offset",offset);now.putBoolean("confirm",confirm);
                    if(selected!=null)now.putUUID("selected",selected);
                    for(int i=0;i<ROWS && i+offset<roster.size();i++){
                        UUID id=roster.get(i+offset);CompoundTag row=new CompoundTag();row.putUUID("id",id);
                        for(var level:p.server.getAllLevels())if(level.getEntity(id) instanceof Mob mob && mob.isAlive()
                                && mob instanceof com.Polarice3.Goety.api.entities.ally.IServant owned && p.getUUID().equals(owned.getOwnerId())){
                            row.putString("name",mob.getDisplayName().getString());row.putFloat("hp",mob.getHealth());row.putFloat("max",mob.getMaxHealth());
                            row.putString("mode",level!=p.serverLevel()?"异维度":mob.getTarget()!=null?"战斗":owned.isCommanded()?"执行命令":owned.isStaying()?"待命":owned.isPatrolling()?"巡逻":owned.isGuardingArea()?"驻守":owned.isWandering()?"游荡":"跟随");break;
                        }
                        now.put("row"+i,row);
                    }
                }
            }else if((team=book.assigned(servant.getUUID()))!=null && team.owner.equals(p.getUUID()))now.putString("captain",team.name);
            if(page==3){
                now.putString("owner",p.getGameProfile().getName());
                now.putString("mode",servant.isCommanded()?"执行命令":servant.isStaying()?"待命":servant.isPatrolling()?"巡逻":servant.isGuardingArea()?"驻守":servant.isWandering()?"游荡":"跟随");
                var attrs=new net.minecraft.world.entity.ai.attributes.Attribute[]{net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,net.minecraft.world.entity.ai.attributes.Attributes.ARMOR,net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS,net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED,net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE};
                for(int i=0;i<attrs.length;i++)if(servant.getAttribute(attrs[i])!=null)now.putDouble("a"+i,servant.getAttributeValue(attrs[i]));
            }
        }
        if(!now.equals(panel)){
            panel=now;ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(()->p),new ServantPanel(containerId,now));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        if (servant == null || cn.blockforge.generated.goetysupreme.util.ProjectionGuard.is(servant)) {
            return false;
        }
        return servant.isAlive() && !servant.isRemoved() && servant.level()==player.level() && player.getUUID().equals(servant.getOwnerId())
                && servant.getActiveStorageSize()==storageSize
                && player.distanceToSqr(servant) <= 64.0D;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if(!stillValid(player) || page!=0 || index<0 || index>=slots.size())return ItemStack.EMPTY;
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player) || !player.isCreative() && cn.blockforge.generated.goetysupreme.util.FocusIssued.locked(slot.getItem())) {
            return result;
        }
        ItemStack stack = slot.getItem();
        result = stack.copy();
        if (index < this.slotPlayerFirst) {
            if (!moveItemStackTo(stack, this.slotPlayerFirst, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!tryMoveToServant(stack)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    private boolean tryMoveToServant(ItemStack stack) {
        if (servant != null) {
            if(isBanner(stack) && servant.commandBannerSlot().isEmpty()
                    && moveItemStackTo(stack,slotPlayerFirst-1,slotPlayerFirst,false))return true;
            if (GoetyStaffGuard.isGoetyStaff(stack)) {
                if (servant.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()
                        && moveItemStackTo(stack, this.slotHandFirst, this.slotHandFirst + 1, false)) {
                    return true;
                }
                if (servant.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty()
                        && moveItemStackTo(stack, this.slotHandFirst + 1, this.slotHandFirst + 2, false)) {
                    return true;
                }
                return moveItemStackTo(stack, 0, this.storageSize, false);
            }
            EquipmentSlot slot = armorSlotFor(stack);
            if (slot != null && servant.getItemBySlot(slot).isEmpty()) {
                int menuIndex = armorMenuIndex(slot);
                if (menuIndex >= 0 && moveItemStackTo(stack, menuIndex, menuIndex + 1, false)) {
                    return true;
                }
            }
        }
        return moveItemStackTo(stack, 0, this.storageSize, false);
    }

    private int armorMenuIndex(EquipmentSlot slot) {
        switch (slot) {
            case HEAD:
                return this.slotArmorFirst;
            case CHEST:
                return this.slotArmorFirst + 1;
            case LEGS:
                return this.slotArmorFirst + 2;
            case FEET:
                return this.slotArmorFirst + 3;
            default:
                return -1;
        }
    }

    @Nullable
    private static EquipmentSlot armorSlotFor(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armor)) {
            return null;
        }
        EquipmentSlot slot = armor.getEquipmentSlot();
        return slot.getType() == EquipmentSlot.Type.ARMOR ? slot : null;
    }

    private static boolean isArmorForSlot(ItemStack stack, EquipmentSlot target) {
        // 头盔栏额外允许放旗帜（玩家要求的「旗子戴头上」）。
        if (target == EquipmentSlot.HEAD && isBanner(stack)) {
            return true;
        }
        return target == armorSlotFor(stack);
    }

    public static boolean isBanner(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof net.minecraft.world.item.BannerItem;
    }

    private static boolean isArmor(ItemStack stack) {
        EquipmentSlot slot = armorSlotFor(stack);
        return slot != null;
    }

    private final class MobEquipSlot extends Slot {
        @Override public boolean isActive(){return page==0;}
        private final PlayerMobServant servant;
        private final EquipmentSlot equipmentSlot;
        private final Predicate<ItemStack> allowed;

        private MobEquipSlot(PlayerMobServant servant, EquipmentSlot equipmentSlot, int x, int y,
                Predicate<ItemStack> allowed) {
            super(new SimpleContainer(1), 0, x, y);
            this.servant = servant;
            this.equipmentSlot = equipmentSlot;
            this.allowed = allowed;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return allowed.test(stack) && mayPickup(playerInventory.player);
        }

        @Override
        public boolean mayPickup(Player player) {
            return player.isCreative() || !servant.boundArmor(equipmentSlot);
        }

        @Override
        public ItemStack getItem() {
            return servant.getItemBySlot(equipmentSlot);
        }

        @Override
        public void set(ItemStack stack) {
            servant.setItemSlot(equipmentSlot, stack);
            if (!stack.isEmpty()) {
                servant.markEquipDropOnDeath(equipmentSlot);
            }
            setChanged();
        }

        @Override
        public ItemStack remove(int amount) {
            ItemStack equipped = servant.getItemBySlot(equipmentSlot);
            if (equipped.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack removed = equipped.split(amount);
            servant.setItemSlot(equipmentSlot, equipped);
            return removed;
        }

        @Override
        public void setChanged() {
        }

        @Override
        public int getMaxStackSize() {
            return equipmentSlot.getType() == EquipmentSlot.Type.ARMOR ? 1 : 64;
        }
    }
}
