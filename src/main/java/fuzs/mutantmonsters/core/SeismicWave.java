package fuzs.mutantmonsters.core;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class SeismicWave extends BlockPos {
    public SeismicWave(int x, int y, int z, boolean first, boolean affectsTerrain) {
        super(x, y, z);
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public boolean isFirst() {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public boolean affectsTerrain() {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public static void createWaves(Level world, List<SeismicWave> list, int x1, int z1, int x2, int z2, int y) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }

    public void affectBlocks(Level world, Entity entity) {
        throw new IllegalStateException("Replaced by the Mutant Monsters class at runtime");
    }
}
