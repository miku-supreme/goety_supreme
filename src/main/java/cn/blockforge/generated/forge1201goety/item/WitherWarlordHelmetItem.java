package cn.blockforge.generated.goetysupreme.item;

import java.util.function.Consumer;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import com.Polarice3.Goety.utils.ItemHelper;
import cn.blockforge.generated.goetysupreme.entity.AbstractWitherWarlord;
import cn.blockforge.generated.goetysupreme.util.WitherWarlordArmorMaterial;
import cn.blockforge.generated.goetysupreme.util.WitherWarlordHelmetEffects;
import cn.blockforge.generated.goetysupreme.item.WitherWarlordHelmetItem;
import cn.blockforge.generated.goetysupreme.model.WitherWarlordHelmetModel;
import cn.blockforge.generated.goetysupreme.mixin.CuriosFinderNetherCrownMixin;

public final class WitherWarlordHelmetItem extends ArmorItem implements ICurioItem {

    /**
     * 掉落物不被爆炸、岩浆等环境伤害摧毁。
     *
     * <p>原版 {@code ItemEntity.hurt} 里有一句 {@code if (!stack.getItem().canBeHurtBy(source)) return false;}
     * —— 这是原版留给物品自己的钩子。下界之星靠 {@code ItemEntity} 里的硬编码特判活下来，
     * 我们自己的物品直接覆写这里即可，不需要 Mixin。
     */
    @Override
    public boolean canBeHurtBy(net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }


    public WitherWarlordHelmetItem() {
        super(WitherWarlordArmorMaterial.INSTANCE, ArmorItem.Type.HELMET,
                new Item.Properties().rarity(Rarity.RARE).fireResistant());
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity,
            Consumer<T> onBroken) {
        if (entity instanceof AbstractWitherWarlord) {
            return 0;
        }
        return super.damageItem(stack, amount, entity, onBroken);
    }

    /**
     * 原始 JSON 的逐面 UV 烘焙在方块图集；护甲消费者必须绑定同一图集。
     */
    @Override
    public String getArmorTexture(ItemStack stack, net.minecraft.world.entity.Entity entity,
            EquipmentSlot slot, String type) {
        return "minecraft:textures/atlas/blocks.png";
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        super.initializeClient(consumer);
        consumer.accept(new IClientItemExtensions() {

            private HumanoidModel<?> model;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                    EquipmentSlot slot, HumanoidModel<?> original) {
                if (this.model == null) {
                    this.model = new WitherWarlordHelmetModel(Minecraft.getInstance()
                            .getEntityModels().bakeLayer(WitherWarlordHelmetModel.LAYER));
                }
                this.model.head.visible = slot == EquipmentSlot.HEAD;
                this.model.hat.visible = slot == EquipmentSlot.HEAD;
                this.model.body.visible = false;
                this.model.rightArm.visible = false;
                this.model.leftArm.visible = false;
                this.model.rightLeg.visible = false;
                this.model.leftLeg.visible = false;
                return this.model;
            }
        });
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return stack.copy();
    }

    /**
     * 按住 SHIFT 展开的功能说明（复用 Goety 的 {@code ItemHelper.addOnShift}，
     * 提示语与其它 Goety 物品一致）。
     */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
            TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        ItemHelper.addOnShift(tooltip, () -> {
            tooltip.add(Component.translatable(
                    "item.goety_supreme.wither_warlord_helmet.info1").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(
                    "item.goety_supreme.wither_warlord_helmet.info2").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(
                    "item.goety_supreme.wither_warlord_helmet.info3").withStyle(ChatFormatting.GRAY));
        });
    }
}
