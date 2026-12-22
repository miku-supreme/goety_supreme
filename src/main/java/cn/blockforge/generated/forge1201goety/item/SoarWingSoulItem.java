package cn.blockforge.generated.goetysupreme.item;

import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.entity.SoarSoulFlight;
import cn.blockforge.generated.goetysupreme.entity.SoarWingServant;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import cn.blockforge.generated.goetysupreme.util.ReviveCooldown;
import cn.blockforge.generated.goetysupreme.util.ServantLimits;
import com.Polarice3.Goety.common.entities.ally.undead.PhantomServant;
import com.Polarice3.Goety.common.items.revive.ReviveServantItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.Comparator;
import java.util.UUID;

/** 振翅之魂：直接选定载体，或长按放出追踪灵魂。 */
@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public class SoarWingSoulItem extends ReviveServantItem {
    private static final String PENDING="goety_supreme:soar_soul_flight";
    private static final int RANGE=32;
    public SoarWingSoulItem(){super(new Item.Properties().stacksTo(1));}
    @Override public int getUseDuration(ItemStack stack){return 25;}
    @Override public UseAnim getUseAnimation(ItemStack stack){return UseAnim.BOW;}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);
        if(player.isSpectator() || !sealed(stack))return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);return InteractionResultHolder.consume(stack);
    }
    private static boolean sealed(ItemStack stack){
        return !stack.isEmpty() && stack.getItem() instanceof SoarWingSoulItem && stack.hasTag()
                && "goety_supreme:soar_wing_servant".equals(stack.getTag().getCompound("entity").getString("entity"));
    }
    public static boolean validHost(Player player,LivingEntity target){
        return !player.isSpectator() && target instanceof PhantomServant phantom && target.isAlive()
                && !target.isRemoved() && target.level()==player.level() && phantom.getMasterOwner()==player;
    }
    private static boolean reserved(ServerPlayer player,LivingEntity target){
        var pending=player.getPersistentData().getCompound(PENDING);
        return pending.hasUUID("host") && pending.getUUID("host").equals(target.getUUID());
    }
    private static boolean allowed(ServerPlayer player,ItemStack stack){
        if(!sealed(stack) || !player.isAlive() || player.isSpectator() || ReviveCooldown.isOnCooldown(player,stack))return false;
        var tag=stack.getTag().getCompound("entity");
        return tag.hasUUID("Owner") && player.getUUID().equals(tag.getUUID("Owner")) && tag.hasUUID("UUID")
                && ServantLimits.hasRoom(player.serverLevel(),player,ModEntityTypes.SOAR_WING_SERVANT.get());
    }
    @Override public ItemStack finishUsingItem(ItemStack stack,Level level,LivingEntity user){
        if(!(user instanceof ServerPlayer player) || player.getPersistentData().contains(PENDING) || !allowed(player,stack))return stack;
        var host=level.getEntitiesOfClass(PhantomServant.class,player.getBoundingBox().inflate(RANGE),
                p->validHost(player,p) && player.distanceToSqr(p)<=RANGE*RANGE).stream()
                .min(Comparator.comparingDouble(p->player.distanceToSqr(p))).orElse(null);
        if(host==null)return stack;
        var flight=ModEntityTypes.SOAR_SOUL_FLIGHT.get().create(level);
        if(flight==null)return stack;
        flight.launch(player,host);
        var pending=new CompoundTag();pending.putUUID("flight",flight.getUUID());pending.putUUID("host",host.getUUID());
        if(!player.getAbilities().instabuild)pending.put("soul",stack.copyWithCount(1).save(new CompoundTag()));
        else pending.put("creative",stack.copyWithCount(1).save(new CompoundTag()));
        if(level.addFreshEntity(flight)){
            player.getPersistentData().put(PENDING,pending);
            if(pending.contains("soul"))stack.shrink(1);
        }
        return stack;
    }
    public static boolean inFlight(Player player,UUID id){
        var pending=player.getPersistentData().getCompound(PENDING);
        return pending.hasUUID("flight") && id.equals(pending.getUUID("flight"));
    }
    public static void refund(ServerPlayer player){
        var pending=player.getPersistentData().getCompound(PENDING);
        player.getPersistentData().remove(PENDING);
        if(!pending.contains("soul"))return;
        ItemStack soul=ItemStack.of(pending.getCompound("soul"));
        if(!player.getInventory().add(soul))player.drop(soul,false,true);
    }
    public static void arrive(ServerPlayer player,LivingEntity host){
        var pending=player.getPersistentData().getCompound(PENDING);
        var stack=ItemStack.of(pending.getCompound(pending.contains("soul")?"soul":"creative"));
        if(reserved(player,host) && revive(player,host,stack))player.getPersistentData().remove(PENDING);
        else refund(player);
    }
    @SubscribeEvent public static void recover(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || !p.isAlive() || !p.getPersistentData().contains(PENDING))return;
        var tag=p.getPersistentData().getCompound(PENDING);
        if(!tag.hasUUID("flight") || !(p.serverLevel().getEntity(tag.getUUID("flight")) instanceof SoarSoulFlight))refund(p);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
        if(e.getEntity() instanceof ServerPlayer p && p.isAlive() && p.getPersistentData().contains(PENDING))refund(p);
    }
    @SubscribeEvent public static void onClone(PlayerEvent.Clone e){
        if(e.getOriginal().getPersistentData().contains(PENDING))
            e.getEntity().getPersistentData().put(PENDING,e.getOriginal().getPersistentData().getCompound(PENDING).copy());
    }
    // 在幻翼自己的仆从交互前处理，失败不吞物品也不切换待命。
    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract event){
        if(!(event.getItemStack().getItem() instanceof SoarWingSoulItem soul) || !(event.getTarget() instanceof PhantomServant phantom))return;
        event.setCanceled(true);
        event.setCancellationResult(soul.interactLivingEntity(event.getItemStack(),event.getEntity(),phantom,event.getHand()));
    }
    @Override public InteractionResult interactLivingEntity(ItemStack stack,Player player,LivingEntity host,InteractionHand hand){
        if(!(host instanceof PhantomServant))return InteractionResult.PASS;
        if(player.level().isClientSide)return InteractionResult.SUCCESS;
        if(!(player instanceof ServerPlayer owner) || reserved(owner,host) || !revive(owner,host,stack))return InteractionResult.FAIL;
        if(!player.getAbilities().instabuild)stack.shrink(1);
        return InteractionResult.CONSUME;
    }
    private static boolean revive(ServerPlayer player,LivingEntity host,ItemStack stack){
        if(!validHost(player,host) || !allowed(player,stack))return false;
        ServerLevel server=player.serverLevel();
        var copy=stack.copy();var tag=copy.getTag().getCompound("entity");
        for(var dimension:server.getServer().getAllLevels())if(dimension.getEntity(tag.getUUID("UUID"))!=null)return false;
        tag.remove("DeathTime");tag.remove("HurtTime");tag.remove("HurtByTimestamp");tag.remove("Motion");tag.remove("Fire");
        if(!(getSummon(copy,server) instanceof SoarWingServant soar) || soar.getTrueOwner()!=player)return false;
        soar.moveTo(host.getX(),host.getY(),host.getZ(),player.getYRot(),0);
        soar.moveToPatrolPoint(host.blockPosition(),0);
        soar.setTrueOwner(player);soar.setHealth(soar.getMaxHealth());soar.setHasLifespan(false);soar.setPersistenceRequired();
        if(!server.addFreshEntity(soar) || soar.isRemoved())return false;
        host.discard();ReviveCooldown.grantAfterRevive(player,stack);return true;
    }
}
