package fuzs.mutantmonsters.world.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EndersoulFragment extends Entity {
    public EndersoulFragment(EntityType<? extends EndersoulFragment> type, Level level) {
        super(type, level);
    }

    public void setTamed(boolean tamed) {
    }

    public Player getOwner() {
        return null;
    }

    public InteractionResult interact(Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    protected void m_8097_() {
    }

    protected void m_7380_(CompoundTag tag) {
    }

    protected void m_7378_(CompoundTag tag) {
    }
}
