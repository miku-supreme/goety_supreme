package cn.blockforge.generated.goetysupreme.event;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.util.FocusIssued;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID,value=Dist.CLIENT)
public final class FocusIssuedClient {
    private static final ResourceLocation LOCK=ResourceLocation.fromNamespaceAndPath(GeneratedMod.MOD_ID,"textures/gui/sprites/item/locked_storage.png");
    @SubscribeEvent public static void draw(ContainerScreenEvent.Render.Foreground event){
        var menu=event.getContainerScreen().getMenu();
        if(!FocusIssued.managed(menu))return;
        var g=event.getGuiGraphics();g.pose().pushPose();
        try{
            g.pose().translate(0,0,210);g.pose().scale(.5F,.5F,1);
            for(var slot:menu.slots)if(slot.isActive() && FocusIssued.locked(slot.getItem()))
                g.blit(LOCK,2*(slot.x+8),2*(slot.y+8),0,0,16,16,16,16);
        }finally{g.pose().popPose();}
    }
    @SubscribeEvent public static void tip(ItemTooltipEvent event){
        if(!FocusIssued.locked(event.getItemStack()))return;
        event.getToolTip().add(Component.translatable("tooltip.goety_supreme.issued").withStyle(net.minecraft.ChatFormatting.GOLD));
        event.getToolTip().add(Component.translatable("tooltip.goety_supreme.issued_rule").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
