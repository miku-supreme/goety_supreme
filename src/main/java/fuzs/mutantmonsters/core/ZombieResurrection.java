package fuzs.mutantmonsters.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

public class ZombieResurrection extends BlockPos {
    public ZombieResurrection(Level world, int x, int y, int z) {
        super(x, y, z);
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public ZombieResurrection(Level world, BlockPos pos, int tick) {
        super(pos);
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public ZombieResurrection(int x, int y, int z) {
        super(x, y, z);
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public static int getSuitableGround(Level world, int x, int y, int z) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public static int getSuitableGround(Level world, int x, int y, int z, int range, boolean checkDay) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public static EntityType<? extends Zombie> getZombieByLocation(Level world, BlockPos pos) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }
}
