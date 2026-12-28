package cn.blockforge.generated.goetysupreme.client;

import cn.blockforge.generated.goetysupreme.data.SerponMenuData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="goety_supreme",value=Dist.CLIENT)
public final class SerponContactDisplay {
    private static final ResourceLocation ICON=ResourceLocation.fromNamespaceAndPath("jerotesvillage","textures/gui/sprites/faction/serpon_combat_team.png");
    @SubscribeEvent public static void render(ScreenEvent.Render.Post event){
        if(!(event.getScreen() instanceof AbstractContainerScreen<?> ui) || !(ui.getMenu() instanceof SerponMenuData data)
                || !data.supreme$knowsSerpon())return;
        var g=event.getGuiGraphics();var font=Minecraft.getInstance().font;
        int x=ui.getGuiLeft(),y=ui.getGuiTop()+22, n=data.supreme$serponScore();
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(ICON,x+12,y+8,0,0,16,16,16,16);
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        g.drawString(font,(n>=0?"+":"")+n,x+43,y+12,n>500?1965824:n< -500?8519680:16764928,false);
        if(event.getMouseX()>=x+11 && event.getMouseX()<=x+80 && event.getMouseY()>=y+7 && event.getMouseY()<=y+25)
            g.renderTooltip(font,Component.translatable("message.goety_supreme.serpon_faction").withStyle(ChatFormatting.GOLD),event.getMouseX(),event.getMouseY());
    }
}
