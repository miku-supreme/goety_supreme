package cn.blockforge.generated.goetysupreme.entity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathFinder;

/**
 * 突变雪傀儡仆从的专用地面寻路。
 * 原版地面寻路本身支持一格上升；这里按原版与突变生物 8.0.8 的初始化约定，
 * 让导航和 PathFinder 持有同一个节点评估器，不把跨步问题归因于「只认平地」。
 */
public class MutantServantPathNavigation extends GroundPathNavigation {

    public MutantServantPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        this.nodeEvaluator = new MutantServantWalkNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }
}
