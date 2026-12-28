package cn.blockforge.generated.goetysupreme.data;

import cn.blockforge.generated.goetysupreme.mixin.SerponCombatLogAccessor;
import cn.blockforge.generated.goetysupreme.util.ServantFaction;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;
import static net.minecraft.commands.Commands.*;

@Mod.EventBusSubscriber(modid="goety_supreme")
public final class SerponEvents {
    public static boolean member(Entity entity){
        if(!(entity instanceof LivingEntity))return false;
        var id=ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return id!=null && (id.getNamespace().equals("jerotesvillage") || id.getNamespace().equals("goety_supreme"))
                && (id.getPath().equals("serpon") || SerponRules.summon(id.getPath())>0);
    }
    private static Entity actor(Entity source){return source instanceof Projectile projectile?projectile.getOwner():source;}
    // 用原版当前战斗的实际受伤记录，不开全局伤害表。蛇龙不能同时冒充自己的主人贡献第二份伤害。
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void sharedKill(LivingDeathEvent event){
        var victim=event.getEntity();
        if(!(victim.level() instanceof ServerLevel world) || victim instanceof Player || member(victim)
                || !ModList.get().isLoaded("jerotesvillage"))return;
        Entity last=actor(event.getSource().getEntity());
        if(!(last instanceof LivingEntity))return;
        boolean lastSerpon=member(last);
        UUID finisher=lastSerpon?null:ServantFaction.ownerId(last);
        if(!lastSerpon && (finisher==null||world.getServer().getPlayerList().getPlayer(finisher)==null))return;
        Set<UUID> players=new HashSet<>();Set<LivingEntity> serpons=new HashSet<>();
        if(lastSerpon)serpons.add((LivingEntity)last);else players.add(finisher);
        for(var hit:((SerponCombatLogAccessor)(Object)victim.getCombatTracker()).supreme$serponEntries()){
            if(hit.damage()<=0)continue;
            Entity source=actor(hit.source().getEntity());if(!(source instanceof LivingEntity living) || living==victim)continue;
            if(member(living))serpons.add(living);
            else if(lastSerpon){UUID id=ServantFaction.ownerId(living);if(id!=null)players.add(id);}
        }
        if(serpons.isEmpty())return;
        for(UUID id:players){
            ServerPlayer p=world.getServer().getPlayerList().getPlayer(id);
            if(p==null || p.isSpectator() || p.level()!=world || p.isAlliedTo(victim) || id.equals(ServantFaction.ownerId(victim)))continue;
            if(serpons.stream().anyMatch(s->!s.isAlliedTo(victim) && (!(s instanceof Mob m)||m.getTarget()!=p)))SerponRelations.add(p,1);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST) public static void commands(RegisterCommandsEvent e){
        if(!ModList.get().isLoaded("jerotesvillage"))return;
        var address=argument("player",EntityArgument.player());
        for(String op:List.of("get","add","set")){
            var leaf=literal("serpon");
            com.mojang.brigadier.Command<net.minecraft.commands.CommandSourceStack> run=ctx->{
                var player=EntityArgument.getPlayer(ctx,"player");
                if(!op.equals("get")){
                    int points=IntegerArgumentType.getInteger(ctx,"number");
                    if(op.equals("set"))SerponRelations.set(player,points);else SerponRelations.add(player,points);
                }
                int result=SerponRelations.get(player);
                ctx.getSource().sendSuccess(()->Component.literal(Integer.toString(result)).withStyle(net.minecraft.ChatFormatting.GOLD),false);
                return result;
            };
            if(op.equals("get"))leaf.executes(run);else leaf.then(argument("number",IntegerArgumentType.integer(op.equals("add")?-2000:-1000)).executes(run));
            address.then(literal(op).then(leaf));
        }
        e.getDispatcher().register(literal("jerotes").requires(s->s.hasPermission(4)).then(literal("relationship").then(address)));
    }
}
