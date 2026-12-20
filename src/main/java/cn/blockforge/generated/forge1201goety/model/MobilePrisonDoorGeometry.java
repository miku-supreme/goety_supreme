package cn.blockforge.generated.goetysupreme.model;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.ElementsModel;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** 原版 JSON 不能表示 11.25 度的中间档。按原门轴直接烘焙整扇门，不改变碰撞或开关逻辑。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class MobilePrisonDoorGeometry implements IGeometryLoader<ElementsModel> {
    @SubscribeEvent public static void register(ModelEvent.RegisterGeometryLoaders event){
        event.register("prison_door",new MobilePrisonDoorGeometry());
    }

    @Override public ElementsModel read(JsonObject json, JsonDeserializationContext context){
        var elements=new ArrayList<BlockElement>();
        var pivot=json.getAsJsonArray("hinge");
        var origin=new Vector3f(pivot.get(0).getAsFloat(),pivot.get(1).getAsFloat(),pivot.get(2).getAsFloat()).div(16);
        var rotation=new BlockElementRotation(origin,Direction.Axis.Y,json.get("stage").getAsInt()*90F/8,false);
        var boxes=new ArrayList<net.minecraft.world.phys.AABB>();
        for(var value:json.getAsJsonArray("parts")){
            BlockElement part=context.deserialize(value,BlockElement.class);
            boolean leaf=value.getAsJsonObject().has("leaf");
            if (leaf && json.has("pick_segment")) {
                boxes.add(new net.minecraft.world.phys.AABB(part.from.x/16,part.from.y/16,part.from.z/16,
                        part.to.x/16,part.to.y/16,part.to.z/16));
            }
            elements.add(leaf
                    ?new BlockElement(part.from,part.to,part.faces,rotation,part.shade):part);
        }
        if (json.has("pick_segment")) {
            PrisonDoorPick.register(json.get("pick_segment").getAsInt(),
                    new net.minecraft.world.phys.Vec3(origin.x,origin.y,origin.z),boxes);
        }
        return new ElementsModel(elements);
    }
}
