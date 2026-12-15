package cn.blockforge.generated.goetysupreme.model;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.math.Transformation;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.QuadTransformers;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** 保留作者逐面 UV 和任意多轴旋转；原版方块模型只支持单轴的离散旋转。 */
@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public final class WitherWarlordHelmetGeometry implements IUnbakedGeometry<WitherWarlordHelmetGeometry> {
    private final JsonArray elements;

    private WitherWarlordHelmetGeometry(JsonArray elements) {
        this.elements = elements.deepCopy();
    }

    @SubscribeEvent
    public static void registerLoader(ModelEvent.RegisterGeometryLoaders event) {
        event.register("warlord_helmet", new IGeometryLoader<WitherWarlordHelmetGeometry>() {
            @Override
            public WitherWarlordHelmetGeometry read(JsonObject json, JsonDeserializationContext context) {
                if (!json.has("geometry")) {
                    throw new JsonParseException("黑大帅头盔缺少原始 geometry 数据");
                }
                return new WitherWarlordHelmetGeometry(json.getAsJsonObject("geometry").getAsJsonArray("elements"));
            }
        });
    }

    @Override
    public BakedModel bake(IGeometryBakingContext context, ModelBaker baker,
            Function<Material, TextureAtlasSprite> sprites, ModelState modelState,
            ItemOverrides overrides, ResourceLocation location) {
        TextureAtlasSprite sprite = sprites.apply(context.getMaterial("0"));
        SimpleBakedModel.Builder result = new SimpleBakedModel.Builder(false, context.useBlockLight(),
                context.isGui3d(), context.getTransforms(), overrides).particle(sprite);
        FaceBakery bakery = new FaceBakery();
        for (var value : elements) {
            JsonObject element = value.getAsJsonObject();
            // FaceBakery 内部执行像素 / 16；这里只归一化后续旋转用的 pivot。
            Vector3f from = vector(element.getAsJsonArray("from"));
            Vector3f to = vector(element.getAsJsonArray("to"));
            Matrix4f transform = new Matrix4f();
            if (element.has("rotation")) {
                JsonObject rotation = element.getAsJsonObject("rotation");
                Vector3f pivot = vector(rotation.getAsJsonArray("origin")).div(16.0F);
                Vector3f angles = new Vector3f();
                if (rotation.has("angle")) {
                    float angle = rotation.get("angle").getAsFloat();
                    switch (rotation.get("axis").getAsString()) {
                        case "x" -> angles.x = angle;
                        case "y" -> angles.y = angle;
                        case "z" -> angles.z = angle;
                        default -> throw new JsonParseException("未知头盔旋转轴");
                    }
                } else {
                    angles.set(rotation.get("x").getAsFloat(), rotation.get("y").getAsFloat(),
                            rotation.get("z").getAsFloat());
                }
                angles.mul((float) Math.PI / 180.0F);
                // Blockbench bedrock_block 的 euler_order 为 ZYX，与源预览一致。
                transform.translate(pivot).rotateZYX(angles.z, angles.y, angles.x)
                        .translate(-pivot.x, -pivot.y, -pivot.z);
            }
            transform = new Matrix4f(modelState.getRotation().getMatrix()).mul(transform);
            var transformer = QuadTransformers.applying(new Transformation(transform));
            JsonObject faces = element.getAsJsonObject("faces");
            for (Direction direction : Direction.values()) {
                if (!faces.has(direction.getName())) continue;
                JsonObject face = faces.getAsJsonObject(direction.getName());
                JsonArray uv = face.getAsJsonArray("uv");
                BlockElementFace definition = new BlockElementFace(null, -1, "#0",
                        new BlockFaceUV(new float[]{uv.get(0).getAsFloat(), uv.get(1).getAsFloat(),
                                uv.get(2).getAsFloat(), uv.get(3).getAsFloat()},
                                face.has("rotation") ? face.get("rotation").getAsInt() : 0));
                BakedQuad quad = bakery.bakeQuad(from, to, definition, sprite, direction,
                        BlockModelRotation.X0_Y0, null, true, location);
                quad = transformer.process(quad);
                // 面朝向在旋转后重新计算；顶点、逐面 UV 和法线由 Forge 变换器保留。
                result.addUnculledFace(new BakedQuad(quad.getVertices(), quad.getTintIndex(),
                        FaceBakery.calculateFacing(quad.getVertices()), sprite, true));
            }
        }
        return result.build(context.getRenderType(ResourceLocation.withDefaultNamespace("cutout")));
    }

    private static Vector3f vector(JsonArray value) {
        return new Vector3f(value.get(0).getAsFloat(), value.get(1).getAsFloat(), value.get(2).getAsFloat());
    }
}
