package cn.blockforge.generated.goetysupreme.data;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** 所属玩家、队伍和队长分别保存。复活沿用原 UUID，不需要遍历或强加载队员。 */
public final class SquadBook extends SavedData {
    public static final class Team {
        public final UUID id,owner;
        public final UUID captain;
        public String name;
        private final Set<UUID> members=new HashSet<>();
        Team(UUID id,UUID owner,UUID captain,String name){this.id=id;this.owner=owner;this.captain=captain;this.name=name;}
        public int size(){return members.size();}
        private long revision;
        public long revision(){return revision;}
        public List<UUID> roster(){return members.stream().sorted().toList();}
    }
    private final Map<UUID,Team> leaders=new HashMap<>(),followers=new HashMap<>();
    public static SquadBook get(ServerLevel level){return level.getServer().overworld().getDataStorage()
            .computeIfAbsent(SquadBook::load,SquadBook::new,"goety_supreme_squads");}
    public Team leading(UUID id){return leaders.get(id);}
    public Team assigned(UUID id){return followers.get(id);}
    public Team promote(UUID owner,UUID captain,String name){
        Team current=leading(captain);
        if(current!=null && !current.owner.equals(owner)){disband(captain);current=null;}
        leave(captain);
        if(current==null){current=new Team(UUID.randomUUID(),owner,captain,name);leaders.put(captain,current);setDirty();}
        if(!name.equals(current.name)){current.name=name;setDirty();}
        return current;
    }
    public boolean join(UUID owner,UUID captain,UUID member){
        Team team=leading(captain);
        if(team==null || !team.owner.equals(owner) || leaders.containsKey(member))return false;
        if(assigned(member)==team)return true;
        leave(member);team.members.add(member);team.revision++;followers.put(member,team);setDirty();return true;
    }
    public boolean leave(UUID member){
        Team previous=followers.remove(member);if(previous==null)return false;
        previous.members.remove(member);previous.revision++;setDirty();return true;
    }
    public void disband(UUID captain){
        Team old=leaders.remove(captain);if(old==null)return;
        old.members.forEach(followers::remove);setDirty();
    }
    public static SquadBook load(CompoundTag data){
        SquadBook book=new SquadBook();ListTag list=data.getList("Teams",10);
        for(int i=0;i<list.size();i++){
            var tag=list.getCompound(i);
            if(!tag.hasUUID("Id") || !tag.hasUUID("Owner") || !tag.hasUUID("Captain"))continue;
            var team=new Team(tag.getUUID("Id"),tag.getUUID("Owner"),tag.getUUID("Captain"),tag.getString("Name"));
            book.leaders.put(team.captain,team);
        }
        for(int i=0;i<list.size();i++){
            var tag=list.getCompound(i);if(!tag.hasUUID("Captain"))continue;
            var team=book.leading(tag.getUUID("Captain"));if(team==null)continue;
            var members=tag.getList("Members",10);
            for(int j=0;j<members.size();j++)if(members.getCompound(j).hasUUID("Id"))book.join(team.owner,team.captain,members.getCompound(j).getUUID("Id"));
        }
        book.setDirty(false);return book;
    }
    @Override public CompoundTag save(CompoundTag data){
        ListTag list=new ListTag();
        for(var team:leaders.values()){
            var tag=new CompoundTag();tag.putUUID("Id",team.id);tag.putUUID("Owner",team.owner);tag.putUUID("Captain",team.captain);tag.putString("Name",team.name);
            var members=new ListTag();for(UUID id:team.members){var entry=new CompoundTag();entry.putUUID("Id",id);members.add(entry);}
            tag.put("Members",members);list.add(tag);
        }
        data.put("Teams",list);return data;
    }
}
