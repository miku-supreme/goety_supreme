package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import cn.blockforge.generated.goetysupreme.entity.AbstractJerotesServant;
import cn.blockforge.generated.goetysupreme.entity.DroughtFireballServantEntity;
import cn.blockforge.generated.goetysupreme.compat.JerotesMagicDamage;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.util.UnholyHellfireSupport;

public class DroughtFireballServantEntity extends SmallFireball implements net.minecraftforge.entity.IEntityAdditionalSpawnData {

    private static final int MAX_LIFE_TICKS = 90;

    private int burnSeconds = 6;

    private float damageBonus;

    /** 强效（POTENCY）等级：每级命中时多掷一个 d4（照 J 村 GemstoneMalignasaurBombEntity#rollDice）。 */
    private int potencyDice;

    public DroughtFireballServantEntity(EntityType<? extends DroughtFireballServantEntity> entityType,
            Level level) {
        super(entityType, level);
    }

    public DroughtFireballServantEntity(Level level, LivingEntity shooter, Vec3 direction, int burnSeconds) {
        super(ModEntityTypes.DROUGHT_FIREBALL_SERVANT.get(), level);
        setOwner(shooter);
        setPos(shooter.getX(), shooter.getY(1.0D), shooter.getZ());
        setDeltaMovement(direction);
        this.burnSeconds = burnSeconds;
        setItem(droughtFireballItem());
    }

    public void setJerotesAcceleration() {
        Vec3 power = getDeltaMovement().normalize().scale(0.1D);
        this.xPower = power.x;
        this.yPower = power.y;
        this.zPower = power.z;
    }

    public float getDamageBonus() {
        return damageBonus;
    }

    public void setDamageBonus(float damageBonus) {
        this.damageBonus = damageBonus;
    }

    public void setPotencyDice(int potencyDice) {
        this.potencyDice = potencyDice;
    }

    /**
     * 强效骰：每级一个 d4，累加进伤害（J 村 {@code GemstoneMalignasaurBombEntity#rollDice} 同款）。
     * 焦燃飞弹原本只有 {@code 2 + d8}，强效附魔声明了却完全没接进来。
     */
    private float rollPotencyDice() {
        int total = 0;
        for (int i = 0; i < Math.max(0, this.potencyDice); ++i) {
            total += this.random.nextInt(4) + 1;
        }
        return total;
    }

    private static ItemStack droughtFireballItem() {
        ItemStack stack = AbstractJerotesServant.jerotesItem("drought_fireball");
        return stack.isEmpty() ? new ItemStack(Items.BLAZE_POWDER) : stack;
    }

    @Override
    public float getInertia() {
        return 1.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount > MAX_LIFE_TICKS) {
            discard();
            return;
        }
    }

    @Override public net.minecraft.core.particles.ParticleOptions getTrailParticle(){return ParticleTypes.SMOKE;}

    @Override
    public boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) {
            return false;
        }
        return !(getOwner() instanceof AbstractJerotesServant shooter && shooter.isAlliedTo(target));
    }

    @Override
    public void onHitEntity(EntityHitResult result) {
        Entity hit = result.getEntity();
        if (level().isClientSide || !(hit instanceof LivingEntity target)) {
            return;
        }
        Entity owner = getOwner();
        if (owner == target || (owner != null && owner.isAlliedTo(target))) {
            return;
        }
        float damage = 1.0F + random.nextInt(8) + 1.0F;
        if (target.hurt(JerotesMagicDamage.fireMagic(this, owner), damage)) {
            target.setSecondsOnFire(burnSeconds);
        } else {
            target.hurt(damageSources().indirectMagic(this, owner), damage);
        }
        discard();
    }

    @Override
    public void onHitBlock(BlockHitResult result) {
        if (level() instanceof ServerLevel serverLevel) {
            BlockPos hitPos = result.getBlockPos();
            BlockPos adjacent = hitPos.relative(result.getDirection());
            igniteBlock(serverLevel, hitPos, getOwner());
            igniteBlock(serverLevel, adjacent, getOwner());
            placeFire(serverLevel, hitPos, getOwner());
            placeFire(serverLevel, adjacent, getOwner());
        }
        discard();
    }

    private static void igniteBlock(ServerLevel level, BlockPos pos, Entity owner) {
        if (owner instanceof net.minecraft.world.entity.Mob
                && !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOFIRETICK)) {
            return;
        }
        net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
        if (state.hasProperty(net.minecraft.world.level.block.CampfireBlock.LIT)
                && !state.getValue(net.minecraft.world.level.block.CampfireBlock.LIT)) {
            level.setBlock(pos, state.setValue(net.minecraft.world.level.block.CampfireBlock.LIT, true), 3);
            return;
        }
        if (state.hasProperty(net.minecraft.world.level.block.AbstractCandleBlock.LIT)
                && !state.getValue(net.minecraft.world.level.block.AbstractCandleBlock.LIT)) {
            level.setBlock(pos, state.setValue(net.minecraft.world.level.block.AbstractCandleBlock.LIT, true), 3);
        }
    }

    private static void placeFire(ServerLevel level, BlockPos pos, Entity owner) {
        if (owner instanceof net.minecraft.world.entity.Mob
                && !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOFIRETICK)) {
            return;
        }
        if (level.isEmptyBlock(pos)
                && net.minecraft.world.level.block.BaseFireBlock.canBePlacedAt(
                        level, pos, net.minecraft.core.Direction.UP)) {
            if (UnholyHellfireSupport.hasUnholySet(owner)) {
                UnholyHellfireSupport.spawn(level, pos, owner);
            } else {
                level.setBlockAndUpdate(pos,
                        net.minecraft.world.level.block.BaseFireBlock.getState(level, pos));
            }
        }
    }
    @Override public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getAddEntityPacket(){
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }
    @Override public void writeSpawnData(net.minecraft.network.FriendlyByteBuf buffer){
        buffer.writeInt(getOwner()==null?0:getOwner().getId());
        Vec3 v=getDeltaMovement();buffer.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
        buffer.writeDouble(xPower).writeDouble(yPower).writeDouble(zPower);
    }
    @Override public void readSpawnData(net.minecraft.network.FriendlyByteBuf buffer){
        int ownerId=buffer.readInt();if(ownerId!=0)setOwner(level().getEntity(ownerId));
        setDeltaMovement(buffer.readDouble(),buffer.readDouble(),buffer.readDouble());
        xPower=buffer.readDouble();yPower=buffer.readDouble();zPower=buffer.readDouble();
    }
}
