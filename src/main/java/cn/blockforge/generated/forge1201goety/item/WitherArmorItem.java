package cn.blockforge.generated.goetysupreme.item;

import cn.blockforge.generated.goetysupreme.model.WitherSuitModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.function.Consumer;

public final class WitherArmorItem extends ArmorItem {
    public WitherArmorItem(Type type){super(ArmorMaterials.NETHERITE,type,new Item.Properties().fireResistant());}
    @Override public String getArmorTexture(ItemStack stack,Entity entity,EquipmentSlot slot,String type){
        return "goety_supreme:textures/models/armor/wither_suit.png";
    }
    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer){
        consumer.accept(new IClientItemExtensions(){
            private WitherSuitModel model;
            @Override public HumanoidModel<?> getHumanoidArmorModel(LivingEntity wearer,ItemStack stack,EquipmentSlot slot,HumanoidModel<?> original){
                if(model==null)model=new WitherSuitModel(getEquipmentSlot());
                return model;
            }
        });
    }
}
