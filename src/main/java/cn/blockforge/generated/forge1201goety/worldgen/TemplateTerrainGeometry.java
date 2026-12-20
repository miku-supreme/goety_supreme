package cn.blockforge.generated.goetysupreme.worldgen;

import java.util.Arrays;

/** 根据模板实心方块的包络保留室内空气，丢弃截取模板时带入的外围空气。 */
public final class TemplateTerrainGeometry {
    private final int width;
    private final int depth;
    private final int[] bottom;
    private final int[] top;
    private final int[] minX;
    private final int[] maxX;
    private final int[] minZ;
    private final int[] maxZ;

    public TemplateTerrainGeometry(int width, int height, int depth) {
        this.width = width;
        this.depth = depth;
        this.bottom = new int[width * depth];
        this.top = new int[width * depth];
        this.minX = new int[height * depth];
        this.maxX = new int[height * depth];
        this.minZ = new int[height * width];
        this.maxZ = new int[height * width];
        Arrays.fill(bottom, Integer.MAX_VALUE);
        Arrays.fill(top, Integer.MIN_VALUE);
        Arrays.fill(minX, Integer.MAX_VALUE);
        Arrays.fill(maxX, Integer.MIN_VALUE);
        Arrays.fill(minZ, Integer.MAX_VALUE);
        Arrays.fill(maxZ, Integer.MIN_VALUE);
    }

    public void include(int x, int y, int z) {
        int column = z * width + x;
        bottom[column] = Math.min(bottom[column], y);
        top[column] = Math.max(top[column], y);
        int row = y * depth + z;
        minX[row] = Math.min(minX[row], x);
        maxX[row] = Math.max(maxX[row], x);
        int cross = y * width + x;
        minZ[cross] = Math.min(minZ[cross], z);
        maxZ[cross] = Math.max(maxZ[cross], z);
    }

    public boolean hasSuperstructure(int x, int z) {
        return top[z * width + x] > 0;
    }

    public boolean isInteriorAir(int x, int y, int z) {
        int column = z * width + x;
        // 屋顶与地板之间必须清空，包括通向外界的门洞和地下通道。
        if (y > bottom[column] && y < top[column]) {
            return true;
        }
        // 没有屋顶的中庭、矿坑开口由同层四周的墙体界定。
        int row = y * depth + z;
        int cross = y * width + x;
        return x > minX[row] && x < maxX[row]
                && z > minZ[cross] && z < maxZ[cross];
    }

    /** 取占地采样中位数，单个河岸低角不会把整栋建筑拖入地下。 */
    public static int medianGround(int[] samples) {
        if (samples.length == 0) {
            throw new IllegalArgumentException("地面采样不能为空");
        }
        int[] sorted = samples.clone();
        Arrays.sort(sorted);
        return sorted[sorted.length / 2];
    }
}
