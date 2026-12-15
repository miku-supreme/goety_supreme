package cn.blockforge.generated.goetysupreme.item;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * 海晶石巨像头骨物品 —— 照 Goety 的 {@code RedstoneGolemSkullItem} 1:1 复制，
 * NBT 键名（{@code owner} / {@code owner_name} / {@code mod_custom_name}）与红石版完全一致，
 * 所以两者之间只有方块不同，泡在召唤阵里各出各的傀儡。
 */
public class PrismarineGolemSkullItem extends StandingAndWallBlockItem {

    public PrismarineGolemSkullItem(Properties properties) {
        super(GeneratedMod.PRISMARINE_GOLEM_SKULL_BLOCK.get(),
                GeneratedMod.WALL_PRISMARINE_GOLEM_SKULL_BLOCK.get(), properties, Direction.DOWN);
    }

    /**
     * 物品也走我们自己的 3D 渲染器 —— Goety 的 {@code ModISTER} 只认它自己的方块，
     * 不改这里的话方块是新贴图、拿在手里还是红石头的。
     */
    @Override
    public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            private cn.blockforge.generated.goetysupreme.renderer.PrismarineGolemSkullItemRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
                    this.renderer = new cn.blockforge.generated.goetysupreme.renderer.PrismarineGolemSkullItemRenderer(
                            minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
                }
                return this.renderer;
            }
        });
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return getOwnerID(stack) != null;
    }

    public static void setOwner(@Nullable LivingEntity entity, ItemStack stack) {
        CompoundTag entityTag = stack.getOrCreateTag();
        if (entity != null) {
            entityTag.putUUID("owner", entity.getUUID());
            entityTag.putString("owner_name", entity.getDisplayName().getString());
        }
    }

    public static void setOwnerData(ItemStack stack, @Nullable UUID owner, String ownerName) {
        if (owner != null) {
            CompoundTag tag = stack.getOrCreateTag();
            tag.putUUID("owner", owner);
            if (ownerName != null && !ownerName.isEmpty()) tag.putString("owner_name", ownerName);
        }
    }

    public static String getOwnerName(ItemStack stack) {
        return stack.getTag() == null ? "" : stack.getTag().getString("owner_name");
    }

    public static void setCustomName(String string, ItemStack stack) {
        stack.getOrCreateTag().putString("mod_custom_name", string);
    }

    @Nullable
    public static String getCustomName(ItemStack stack) {
        CompoundTag entityTag = stack.getTag();
        if (entityTag != null && entityTag.contains("mod_custom_name")) {
            return entityTag.getString("mod_custom_name");
        }
        return null;
    }

    @Nullable
    public static UUID getOwnerID(ItemStack stack) {
        CompoundTag entityTag = stack.getTag();
        if (entityTag != null && entityTag.hasUUID("owner")) {
            return entityTag.getUUID("owner");
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        if (stack.getTag() != null) {
            if (stack.getTag().contains("owner_name")) {
                tooltip.add(Component.translatable("tooltip.goety.arcaPlayer")
                        .setStyle(Style.EMPTY.applyFormat(ChatFormatting.GRAY))
                        .append(Component.literal("" + stack.getTag().getString("owner_name"))
                                .setStyle(Style.EMPTY.applyFormat(ChatFormatting.GRAY))));
            }
            if (stack.getTag().contains("mod_custom_name")) {
                tooltip.add(Component.translatable("tooltip.goety.customName")
                        .setStyle(Style.EMPTY.applyFormat(ChatFormatting.GRAY))
                        .append(Component.literal("" + stack.getTag().getString("mod_custom_name"))
                                .setStyle(Style.EMPTY.applyFormat(ChatFormatting.GRAY))));
            }
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
