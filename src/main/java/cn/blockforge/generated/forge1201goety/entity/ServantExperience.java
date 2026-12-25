package cn.blockforge.generated.goetysupreme.entity;

import cn.blockforge.generated.goetysupreme.util.ProjectionGuard;
import cn.blockforge.generated.goetysupreme.mixin.ExperienceOrbCountAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

/** 只存经验点；不以等级交换，也不以附魔、死亡后可能过时的 totalExperience 作为可用余额。 */
public final class ServantExperience {
    private final PlayerMobServant mob;
    private int points;
    ServantExperience(PlayerMobServant mob){this.mob=mob;}
    public int balance(){return ProjectionGuard.is(mob)?0:points;}
    public boolean eligible(){return mob.isAlive() && !mob.isRemoved() && mob.getOwnerId()!=null && !ProjectionGuard.is(mob) && points<Integer.MAX_VALUE;}
    public void save(CompoundTag tag){if(!ProjectionGuard.is(mob))tag.putInt("SupremeExperience",points);}
    public void load(CompoundTag tag){points=ProjectionGuard.is(mob)?0:Math.max(0,tag.getInt("SupremeExperience"));}
    private static long base(int level){
        long n=level;
        if(n>Integer.MAX_VALUE/9L)return Long.MAX_VALUE;
        return n<=16?n*(n+6):n<=31?(5*n*n-81*n+720)/2:(9*n*n-325*n+4440)/2;
    }
    public static int levelFor(int xp){
        int lo=0,hi=1;
        while(base(hi)<=xp)hi*=2;
        while(lo+1<hi){int mid=(lo+hi)>>>1;if(base(mid)<=xp)lo=mid;else hi=mid;}
        return lo;
    }
    public static int available(Player p){
        long before=base(Math.max(0,p.experienceLevel));
        if(before>Integer.MAX_VALUE)return -1;
        int next=p.getXpNeededForNextLevel();
        long total=before+Math.max(0,Math.min(next-1,Math.round(p.experienceProgress*next)));
        return total>Integer.MAX_VALUE?-1:(int)total;
    }
    private static void setBalance(ServerPlayer player,int xp){
        int level=levelFor(xp);
        player.setExperienceLevels(level);
        player.setExperiencePoints((int)(xp-base(level)));
        player.totalExperience=xp;
    }
    public static final String LOCAL_RETAIN="SupremeKeepExperience";
    public boolean retain(Player owner){
        var local=mob.getPersistentData();
        if(local.contains(LOCAL_RETAIN))return local.getBoolean(LOCAL_RETAIN);
        return PickupPolicy.bit(PickupPolicy.effective(mob,owner,true),PickupPolicy.RETAIN);
    }
    public boolean transfer(ServerPlayer player,int amount,boolean deposit,boolean all){
        if(!player.isAlive() || player.isSpectator() || !mob.isAlive() || mob.isRemoved() || mob.level()!=player.level()
                || !player.getUUID().equals(mob.getOwnerId()) || ProjectionGuard.is(mob))return false;
        int wallet=available(player);if(wallet<0)return false;
        int from=deposit?wallet:points,to=deposit?points:wallet;
        if(all)amount=Math.min(from,Integer.MAX_VALUE-to);
        if(amount<=0 || amount>from || amount>Integer.MAX_VALUE-to)return false;
        if(deposit){
            // 存入只开启该仆从的经验保留，不冻结其余继承中的拾取设置。
            mob.getPersistentData().putBoolean(LOCAL_RETAIN,true);
            setBalance(player,wallet-amount);points+=amount;
        }else{setBalance(player,wallet+amount);points-=amount;}
        return true;
    }
    private void repair(ItemStack item){
        if(points<=0 || item.isEmpty() || !item.isDamaged() || item.getEnchantmentLevel(Enchantments.MENDING)<=0 || ProjectionGuard.copy(item))return;
        double rate=item.getXpRepairRatio();
        if(!(rate>0) || !Double.isFinite(rate))return;
        int before=item.getDamageValue();int units=Math.min(before,(int)Math.floor(points*rate));
        if(units<=0)return;
        item.setDamageValue(before-units);
        int actual=before-item.getDamageValue();
        if(actual>0)points-=Math.min(points,(int)Math.ceil(actual/rate));
    }
    private void settle(){
        if(points==0 || !mob.isAlive() || mob.isRemoved() || ProjectionGuard.is(mob))return;
        for(EquipmentSlot slot:EquipmentSlot.values())repair(mob.getItemBySlot(slot));
        for(int i=0;i<mob.getActiveStorageSize() && points>0;i++)repair(mob.getServantStorage().getItem(i));
        if(points==0 || !(mob.experienceOwner() instanceof ServerPlayer owner))return;
        double range=mob.getAttributeValue(Attributes.FOLLOW_RANGE);
        if(mob.distanceToSqr(owner)<=range*range && !retain(owner)){
            int wallet=available(owner);if(wallet<0)return;
            int amount=Math.min(points,Integer.MAX_VALUE-wallet);
            if(amount>0){setBalance(owner,wallet+amount);points-=amount;}
        }
    }
    void tick(){if(points>0 && (mob.tickCount+mob.getId())%20==0)settle();}
    boolean collect(int value){
        if(!eligible() || value<=0 || value>Integer.MAX_VALUE-points)return false;
        points+=value;settle();return true;
    }
    public void release(){
        if(!(mob.level() instanceof ServerLevel level) || ProjectionGuard.is(mob))return;
        // 按原版面值合并同值球，避免大余额一次创建成千上万颗实体。
        while(points>0){
            int value=ExperienceOrb.getExperienceValue(points),count=points/value;
            var orb=new ExperienceOrb(level,mob.getX(),mob.getY(),mob.getZ(),value);
            ((ExperienceOrbCountAccessor)orb).goetySupreme$setCount(count);
            if(!level.addFreshEntity(orb))break;
            points-=count*value;
        }
    }
    void sealed(){points=0;}
}
