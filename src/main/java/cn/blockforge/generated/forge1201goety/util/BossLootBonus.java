package cn.blockforge.generated.goetysupreme.util;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** 每级独立抽取一次；黑大帅通过宝箱战利品上下文获得抢夺等级。 */
public final class BossLootBonus implements LootItemFunction {
    public static final DeferredRegister<LootItemFunctionType> FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, GeneratedMod.MOD_ID);
    private static final RegistryObject<LootItemFunctionType> TYPE = FUNCTIONS.register("extra_per_level",
            () -> new LootItemFunctionType(new Serializer<BossLootBonus>() {
                @Override public void serialize(JsonObject json, BossLootBonus value, JsonSerializationContext ctx) {}
                @Override public BossLootBonus deserialize(JsonObject json, JsonDeserializationContext ctx) {
                    return new BossLootBonus();
                }
            }));

    private static final RegistryObject<LootItemFunctionType> LUCK = FUNCTIONS.register("watchtower_luck",
            () -> new LootItemFunctionType(new Serializer<ChestLuck>() {
                @Override public void serialize(JsonObject json,ChestLuck value,JsonSerializationContext ctx) {}
                @Override public ChestLuck deserialize(JsonObject json,JsonDeserializationContext ctx){return new ChestLuck();}
            }));
    private static final class ChestLuck implements LootItemFunction {
        @Override public LootItemFunctionType getType(){return LUCK.get();}
        @Override public ItemStack apply(ItemStack stack,LootContext context){
            stack.grow(roll(context.getRandom(),(int)context.getLuck(),0));
            return stack;
        }
    }

    public static int roll(RandomSource random, int levels, int minimum) {
        int total=0;
        for (int i=0; i<levels; ++i) total+=minimum+random.nextInt(2);
        return total;
    }

    @Override public LootItemFunctionType getType() { return TYPE.get(); }
    @Override public ItemStack apply(ItemStack stack, LootContext context) {
        stack.grow(roll(context.getRandom(),context.getLootingModifier(),0));
        return stack;
    }
}
