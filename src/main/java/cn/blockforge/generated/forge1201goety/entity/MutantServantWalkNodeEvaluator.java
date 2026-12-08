package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

/**
 * 突变雪傀儡仆从的地面节点评估器入口，保留原版完整支撑与危险类型判定。
 * 空气或水上方的 OPEN 节点不代表脚下有地面，不能强行转换成 WALKABLE。
 * 此处不宣称复刻突变生物的额外材质避让规则；一格跨步由实体 maxUpStep 处理。
 */
public class MutantServantWalkNodeEvaluator extends WalkNodeEvaluator {

    @Override
    public BlockPathTypes getBlockPathType(BlockGetter level, int x, int y, int z) {
        return super.getBlockPathType(level, x, y, z);
    }
}
