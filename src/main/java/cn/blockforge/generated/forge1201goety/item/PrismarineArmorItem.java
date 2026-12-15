package cn.blockforge.generated.goetysupreme.item;

import cn.blockforge.generated.goetysupreme.model.PrismarineArmorModel;
import cn.blockforge.generated.goetysupreme.model.PrismarineLeggingsModel;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * 海晶石套装物品：穿戴模型改用玩家提供的 Blockbench 形制（64×64 贴图），
 * 护腿单独一层，其余部位共用上半身模型。
 */
public class PrismarineArmorItem extends ArmorItem {

    public PrismarineArmorItem(ArmorMaterial material, ArmorItem.Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        super.initializeClient(consumer);
        consumer.accept(new IClientItemExtensions() {

            private HumanoidModel<?> armorModel;
            private HumanoidModel<?> leggingsModel;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                    EquipmentSlot slot, HumanoidModel<?> original) {
                var modelSet = Minecraft.getInstance().getEntityModels();
                if (slot == EquipmentSlot.LEGS) {
                    if (this.leggingsModel == null) {
                        this.leggingsModel = new PrismarineLeggingsModel(
                                modelSet.bakeLayer(PrismarineLeggingsModel.LAYER));
                    }
                    return this.leggingsModel;
                }
                if (this.armorModel == null) {
                    this.armorModel = new PrismarineArmorModel(modelSet.bakeLayer(PrismarineArmorModel.LAYER));
                }
                return this.armorModel;
            }
        });
    }
}
