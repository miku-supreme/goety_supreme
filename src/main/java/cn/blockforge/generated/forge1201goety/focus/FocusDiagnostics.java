package cn.blockforge.generated.goetysupreme.focus;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.PlayerMobServant;
import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.ISpell;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** 只读诊断：不修复旧魔杖、不取出物品、不触发施法。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class FocusDiagnostics {
    private FocusDiagnostics(){}
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){
        e.getDispatcher().register(Commands.literal("goety_supreme").requires(src->src.hasPermission(2))
                .then(Commands.literal("focus")
                    .then(Commands.literal("inspect").executes(c->inspect(c.getSource(),false,null)))
                    .then(Commands.literal("inspectwand").executes(c->inspect(c.getSource(),true,null))
                        .then(Commands.argument("servant",EntityArgument.entity()).executes(c->{
                            if(EntityArgument.getEntity(c,"servant") instanceof PlayerMobServant mob)return inspect(c.getSource(),true,mob);
                            c.getSource().sendFailure(Component.literal("请选择玩家生物仆从"));return 0;
                        })))
                    .then(Commands.literal("report").executes(c->report(c.getSource())))));
    }
    private static void collect(ItemStack stack,Map<String,ItemStack> entries,int depth){
        if(stack.isEmpty())return;
        if(stack.getItem() instanceof IFocus)entries.putIfAbsent(String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem())),stack);
        if(depth<=0)return;
        if(stack.getItem() instanceof IWand)collect(IWand.getFocus(stack.copy()),entries,0);
        stack.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(h->{
            for(int i=0;i<h.getSlots();i++)collect(h.getStackInSlot(i),entries,depth-1);
        });
    }
    private static int inspect(CommandSourceStack src,boolean all,PlayerMobServant mob)throws CommandSyntaxException{
        Map<String,ItemStack> entries=new LinkedHashMap<>();
        if(mob!=null){
            collect(mob.getMainHandItem(),entries,2);collect(mob.getOffhandItem(),entries,2);
            for(int i=0;i<mob.getActiveStorageSize();i++)collect(mob.getServantStorage().getItem(i),entries,2);
        }else{
            var player=src.getPlayerOrException();
            if(all){var inv=player.getInventory();for(int i=0;i<inv.getContainerSize();i++)collect(inv.getItem(i),entries,2);}
            else collect(player.getMainHandItem(),entries,0);
        }
        if(entries.isEmpty())src.sendFailure(Component.literal("未找到有效聚晶物品"));
        entries.forEach((id,stack)->{
            try{
                ISpell spell=((IFocus)stack.getItem()).getSpell();
                if(spell==null){src.sendFailure(Component.literal(id+"：没有法术"));return;}
                var p=FocusProfiles.get(id,spell);
                String state=mob!=null && mob.isWandFocusOnCooldown(id)?"冷却中":p.reason();
                src.sendSuccess(()->Component.literal(id+" "+p.roles()+" / "+p.target()+" / "+p.shape()+" / "+p.mode()+" · "+state+" · "+p.source()),false);
                if(!all){
                    var stats=spell.defaultStats();
                    src.sendSuccess(()->Component.literal(spell.getClass().getName()+" 基础射程/半径："+stats.getRange()+"/"+stats.getRadius()+" 规则覆盖："+Objects.toString(p.range(),"无")+"/"+Objects.toString(p.radius(),"无")+" 证据："+p.evidence()),false);
                }
            }catch(RuntimeException|LinkageError ex){src.sendFailure(Component.literal(id+"：无法读取 "+ex.getClass().getSimpleName()));}
        });
        return entries.size();
    }
    private static int report(CommandSourceStack src){
        var rows=new ArrayList<String>();int usable=0,unknown=0,errors=0;
        for(var item:ForgeRegistries.ITEMS.getValues())if(item instanceof IFocus focus){
            String id=String.valueOf(ForgeRegistries.ITEMS.getKey(item));
            try{
                var spell=focus.getSpell();if(spell==null)continue;
                var raw=FocusProfiles.automatic(spell);var p=FocusProfiles.get(id,spell);
                if(p.usable())usable++;
                if(raw.roles().isEmpty())unknown++;
                rows.add(String.join("\t",id,spell.getClass().getName(),raw.roles().toString(),raw.reason(),p.roles().toString(),p.target().name(),p.shape().name(),p.mode().name(),p.reason(),p.source(),p.evidence().toString()));
            }catch(RuntimeException|LinkageError ex){errors++;rows.add(id+"\t异常："+ex.getClass().getSimpleName());}
        }
        Collections.sort(rows);int total=rows.size()-errors;
        rows.add(0,"物品\t实现类\t自动标签\t自动状态\t最终标签\t目标\t空间\t模式\t最终状态\t来源\t证据");
        try{
            var path=src.getServer().getFile("logs/goety_supreme-focus.tsv").toPath();
            Files.createDirectories(path.getParent());Files.write(path,rows);
            String text="已导出 logs/goety_supreme-focus.tsv，实际聚晶 "+total+"，自动标签缺失 "+unknown+"，可参与判断 "+usable+"，异常 "+errors+"。覆盖数不代表准确率。";
            src.sendSuccess(()->Component.literal(text),false);return total;
        }catch(IOException ex){src.sendFailure(Component.literal("导出失败："+ex.getMessage()));return 0;}
    }
}
