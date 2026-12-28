package cn.blockforge.generated.goetysupreme.data;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

/** 关系值唯一读写入口。日后接入 J 村原生存储时，在此统一迁移，不向铜刻字段写入。 */
public final class SerponRelations extends SavedData {
    private static final String TRUST="goety_supreme:serpon_trust";
    private final CompoundTag players;
    private SerponRelations(CompoundTag root){players=root;}
    private static SerponRelations ledger(ServerLevel world){
        return world.getServer().overworld().getDataStorage().computeIfAbsent(SerponRelations::new,
                ()->new SerponRelations(new CompoundTag()),"goety_supreme_serpon");
    }
    @Override public CompoundTag save(CompoundTag out){return out.merge(players);}
    private CompoundTag entry(UUID id){return players.getCompound(id.toString());}
    public static int get(ServerLevel world,UUID id){return id==null?0:ledger(world).entry(id).getInt("Score");}
    public static int get(Player p){return p.level() instanceof ServerLevel w?get(w,p.getUUID()):0;}
    public static boolean known(Player p){return p.level() instanceof ServerLevel w && ledger(w).entry(p.getUUID()).contains("Score");}
    public static void set(Player p,long value){
        if(!(p.level() instanceof ServerLevel w))return;
        var d=ledger(w);var row=d.entry(p.getUUID());row.putInt("Score",(int)Math.max(-1000,Math.min(1000,value)));
        d.players.put(p.getStringUUID(),row);d.setDirty();
    }
    public static void add(Player p,int delta){if(delta!=0)set(p,(long)get(p)+delta);}
    public static final String BATTLE="goety_supreme:serpon_battle";
    public static void started(Player player,LivingEntity boss){
        if(!(player.level() instanceof ServerLevel w))return;
        var d=ledger(w);var row=d.entry(player.getUUID());
        if(!row.hasUUID("FirstBattle")){
            row.putUUID("FirstBattle",boss.getUUID());d.players.put(player.getStringUUID(),row);d.setDirty();
        }
        boss.getPersistentData().putUUID(BATTLE,boss.getUUID());
    }
    public static boolean firstBattle(Player p,LivingEntity victim){
        if(!(p.level() instanceof ServerLevel w)||!victim.getPersistentData().hasUUID(BATTLE))return false;
        var row=ledger(w).entry(p.getUUID());
        return row.hasUUID("FirstBattle")&&row.getUUID("FirstBattle").equals(victim.getPersistentData().getUUID(BATTLE));
    }
    public static void focus(Player p,String id){
        int reward=SerponRules.focus(id);
        if(reward==0 || !(p.level() instanceof ServerLevel w))return;
        var d=ledger(w);String key="Crafted_"+id;
        if(d.entry(p.getUUID()).getBoolean(key))return;
        add(p,reward);d.entry(p.getUUID()).putBoolean(key,true);d.setDirty();
    }
    public interface SummonTrust { boolean trustsSummoner(UUID playerId); }
    public static boolean trusts(LivingEntity e,Player p){
        return e instanceof SummonTrust summoned && summoned.trustsSummoner(p.getUUID())
                || e.getPersistentData().getCompound(TRUST).getBoolean(p.getStringUUID());
    }
    public static boolean trust(LivingEntity e,Player p){
        if(e.level().isClientSide || trusts(e,p))return false;
        var tag=e.getPersistentData().getCompound(TRUST);tag.putBoolean(p.getStringUUID(),true);
        e.getPersistentData().put(TRUST,tag);return true;
    }
}
