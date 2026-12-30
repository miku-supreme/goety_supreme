package cn.blockforge.generated.goetysupreme.entity;
import cn.blockforge.generated.goetysupreme.GeneratedMod;
import cn.blockforge.generated.goetysupreme.ai.*;
import com.google.gson.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.server.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

@Mod.EventBusSubscriber(modid=GeneratedMod.MOD_ID)
public final class BattleTrace {
 private static final Gson JSON=new GsonBuilder().disableHtmlEscaping().serializeSpecialFloatingPointValues().create();
 private static final Map<UUID,Track> tracks=new HashMap<>();
 private static final Map<UUID,String> kite=new HashMap<>();
 private static long tick=-1;
 private static volatile Sink sink;
 private static final class Track {
  int age,frames,combat,idle,orbit,guard,crouch,hits,attacks,blocks,jumps,misses,waves,tries,turns,stuck,nohit,segment,air;
  double damage,taken; String name="",gear="",goals="",mode="",foe="",lastKit="";Vec3 pos,launch,prev; long start;
  Map<String,Object> data=new LinkedHashMap<>();Map<String,Integer> flags=new TreeMap<>(),time=new TreeMap<>();
 }
 private record Row(String key,String text){}
 private static final class Sink implements Runnable {
  final Path dir;final ArrayBlockingQueue<Row> q=new ArrayBlockingQueue<>(8192);final Thread worker;
  volatile boolean done,full;int lost;long bytes;final Map<String,BufferedWriter> files=new HashMap<>();
  Sink(Path dir){this.dir=dir;worker=new Thread(this,"Supreme-Combat-Log");worker.setDaemon(true);worker.start();}
  void add(String k,String s){if(!full&&!q.offer(new Row(k,s)))lost++;}
  void flush() throws IOException{for(var w:files.values())w.flush();}
  void closeFiles() throws IOException{for(var w:files.values())w.close();files.clear();}
  public void run(){try{long last=System.nanoTime();int part=1;long chunk=0;
   while(!done||!q.isEmpty()){
    Row r=q.poll(250,TimeUnit.MILLISECONDS);
    if(r!=null){long n=r.text.getBytes(java.nio.charset.StandardCharsets.UTF_8).length+1;
     if(bytes+n>512L*1024*1024){full=true;break;}
     if(chunk>=32L*1024*1024){closeFiles();part++;chunk=0;}
     BufferedWriter w=files.get(r.key);if(w==null){if(files.size()>=64)closeFiles();w=Files.newBufferedWriter(dir.resolve(r.key+(r.key.endsWith(".txt")?"":"-"+part+".jsonl")),StandardOpenOption.CREATE,StandardOpenOption.APPEND);files.put(r.key,w);}
     w.write(r.text);w.newLine();chunk+=n;bytes+=n;
    }
    if(System.nanoTime()-last>=1000000000L){flush();last=System.nanoTime();}
   }
  }catch(Exception ex){full=true;com.mojang.logging.LogUtils.getLogger().warn("战斗诊断写入失败",ex);}finally{try{closeFiles();Files.writeString(dir.resolve("记录状态.txt"),"已写字节="+bytes+" 队列丢弃="+lost+" 达到容量上限或写入异常="+full);}catch(Exception ignored){}}}
 }
 @SubscribeEvent public static void start(ServerStartedEvent e){try{
  tracks.clear();kite.clear();tick=-1;
   boolean probe=BattleTrace.class.getResource("/assets/goety_supreme/wand-test.marker")!=null;
   if(!probe && !cn.blockforge.generated.goetysupreme.config.PlayerMobServantConfig.BATTLE_DIAGNOSTICS.get())return;
  var root=net.minecraftforge.fml.loading.FMLPaths.GAMEDIR.get().resolve("logs/goety_supreme_diagnostics");Files.createDirectories(root);
  Path dir=Files.createTempDirectory(root,LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-")));
  sink=new Sink(dir);sink.add("测试环境.txt","战斗诊断启动："+OffsetDateTime.now()+"\n每刻采样；事件含实体ID、游戏刻和毫秒时间。每32MiB分段，单次512MiB上限。异常仅供排查。\n"+net.minecraftforge.fml.ModList.get().getMods().stream().map(m->m.getModId()+"="+m.getVersion()).sorted().toList());
  sink.add("字段说明.txt","每行：[游戏刻,系统毫秒,实体ID,UUID,事件或状态,参数]；负一代表未取得。\n战术：主目标/临时目标/队伍Boss/追击者/有支援/人数/序号/前排/清杂/主攻ID/绕圈中/撤退/归队/受击次数/上次受击刻/举盾截止/上次危险级。\n画像：敌人年龄/近战/射击/上次射击/范围/闪现/召唤/切目标/滞空开始/抗箭/控制/持续射击/近战。\n攻击几何：中心距/碰撞箱间距/攻击距离/部件ID/碰撞箱/视线/保护。\n导航：完成/终点/节点数/索引/可达/下一节点/有移动请求/目标XYZ/横向与前进输入。\n时间分布按刻计。同一分段的阶段累计是快照，不要累加。伤害为Forge事件观察值，异常标签不等于故障。\n朝向误差为头身、头对敌、身体对敌的带符号角度；连跳为组次、模式、余跳、预计落地刻；法师后撤为威胁、间距、阈值、疾跑、方向。日志自动分段，退出世界后再压缩。 ");
   com.mojang.logging.LogUtils.getLogger().info("仆从自动诊断已启动：{}，魔杖停步测试={}",dir,probe);
 }catch(Exception ex){com.mojang.logging.LogUtils.getLogger().warn("无法启动诊断",ex);}}
 @SubscribeEvent public static void stop(ServerStoppedEvent e){var s=sink;if(s==null)return;tracks.forEach((id,t)->summary(t,id,"退出世界"));sink=null;s.done=true;try{s.worker.join(5000);}catch(InterruptedException interrupted){Thread.currentThread().interrupt();}tracks.clear();kite.clear();}
 static void summary(Track t,UUID id,String why){if(sink==null||t.frames==0)return;sink.add("战斗总结.txt",why+" | "+t.name+" "+id+" 分段="+t.segment+" 目标="+t.foe+" 起始刻="+t.start+" 采样刻="+t.frames+" 有目标刻="+t.combat+" 状态刻数="+t.time+" 攻击尝试="+t.attacks+" 成功="+t.hits+" 未命中="+t.misses+" 剑气尝试="+t.tries+" 释放="+t.waves+" 格挡判定="+t.blocks+" 举盾刻="+t.guard+" 蹲盾刻="+t.crouch+" 起跳="+t.jumps+" 造成伤害="+t.damage+" 承受伤害="+t.taken+" 异常候选="+t.flags);}
 private static Track get(PlayerMobServant m){return tracks.computeIfAbsent(m.getUUID(),id->new Track());}
 public static boolean enabled(Entity m){return sink!=null&&!sink.full && m!=null&&!m.level().isClientSide && m.getServer()!=null && m.getServer().isSameThread();}
 private static void log(PlayerMobServant m,String file,String key,Object... values){if(!enabled(m))return;try{sink.add(file,JSON.toJson(new Object[]{m.level().getGameTime(),System.currentTimeMillis(),m.getId(),m.getUUID(),key,values}));}catch(RuntimeException ignored){}}
 public static void note(Entity entity,String key,Object... values){if(entity instanceof PlayerMobServant m && enabled(m))get(m).data.put(key,values);}
 public static void event(Entity entity,String key,Object... values){if(entity instanceof PlayerMobServant m && enabled(m))log(m,"战斗事件",key,values);}
 public static void flag(PlayerMobServant m,String key,Object... values){if(!enabled(m))return;var t=get(m);int n=t.flags.merge(key,1,Integer::sum);if(n==1 || n%20==0)log(m,"异常候选",key,values);}
 public static int id(Entity e){return e==null?-1:e.getId();}
 public static String caller(){var a=Thread.currentThread().getStackTrace();return a.length>3?a[3].toString():"-";}
 public static void wave(PlayerMobServant m,String s,double range,LivingEntity target){if(!enabled(m))return;Track t=get(m);t.tries++;if(s.equals("释放"))t.waves++;else{if(s.equals("碰撞箱超距") && range>0 && PlayerMobMeleeAttackGoal.gapDistanceSqr(m.getBoundingBox(),target.getBoundingBox())<=range*range)flag(m,"RANGE_CONFLICT",range,m.distanceTo(target));}note(m,"技能",s,range,id(target));if(!s.equals("释放"))flag(m,"SKILL_REJECTED",s);else event(m,"剑气释放",id(target),range);}
 public static void hit(PlayerMobServant m,Entity target,boolean ok){if(!enabled(m))return;Track t=get(m);t.attacks++;if(ok){t.hits++;t.nohit=0;}else{t.misses++;flag(m,"ATTACK_NO_DAMAGE",id(target));}event(m,"近战结算",id(target),ok);}
 public static void jump(PlayerMobServant m,boolean sprint,Vec3 before){if(!enabled(m))return;Track t=get(m);t.launch=m.position();t.air=m.tickCount;t.jumps++;event(m,"实际起跳",sprint,before.toString(),m.getDeltaMovement().toString(),m.stridePower(),m.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_GRAVITY.get()));if(!sprint&&t.data.containsKey("跑跳请求"))flag(m,"JUMP_WITHOUT_SPRINT");}
 public static void block(PlayerMobServant m,boolean ok){if(enabled(m)&&ok)get(m).blocks++;}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void hurt(LivingDamageEvent e){if(!enabled(e.getEntity()))return;var src=e.getSource();if(src.getEntity() instanceof PlayerMobServant m){get(m).damage+=e.getAmount();get(m).nohit=0;event(m,"伤害输出",id(e.getEntity()),src.getMsgId(),id(src.getDirectEntity()),e.getAmount());}if(e.getEntity() instanceof PlayerMobServant m){get(m).taken+=e.getAmount();event(m,"受到伤害",id(src.getEntity()),src.getMsgId(),e.getAmount(),m.isBlocking());}}
 @SubscribeEvent public static void leave(net.minecraftforge.event.entity.EntityLeaveLevelEvent e){if(e.getEntity() instanceof PlayerMobServant m&&enabled(m)){var t=tracks.remove(m.getUUID());if(t!=null)summary(t,m.getUUID(),"实体离场");event(m,"离场",String.valueOf(m.getRemovalReason()));}}
 private static String stack(net.minecraft.world.item.ItemStack s){return s.isEmpty()?"-":net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem())+"*"+s.getCount()+"@"+s.getDamageValue()+s.getEnchantmentTags().toString();}
 public static void frame(PlayerMobServant m){if(!enabled(m))return;try{
  Track t=get(m);long now=m.level().getGameTime();if(tick!=now){tick=now;kite.clear();}LivingEntity e=m.getTarget();String foe=e==null?"":e.getType()+"#"+id(e);
  if(!foe.equals(t.foe)){summary(t,m.getUUID(),"目标切换");event(m,"目标切换",t.foe,foe);Track old=t;t=new Track();t.segment=old.segment+1;t.start=now;t.foe=foe;t.data=old.data;t.launch=old.launch;t.air=old.air;tracks.put(m.getUUID(),t);}
  if(t.frames==0)t.start=now;t.name=m.getDisplayName().getString();t.frames++;if(e!=null)t.combat++;var d=t.data;
  Vec3 pos=m.position(),v=m.getDeltaMovement();double move=t.pos==null?0:pos.distanceTo(t.pos);t.pos=pos;
  if(t.launch!=null&&m.onGround()&&m.tickCount>t.air){event(m,"落地",pos.toString(),m.tickCount-t.air,pos.subtract(t.launch).horizontalDistance());t.launch=null;}
  var nav=m.getNavigation();var path=nav.getPath();var mc=m.getMoveControl();var o=m.getTrueOwner();
  d.put("位置速度朝向",new Object[]{pos.x,pos.y,pos.z,v.x,v.y,v.z,m.getYRot(),m.yHeadRot,m.yBodyRot,m.getXRot(),move});
  d.put("环境",new Object[]{m.level().dimension().location().toString(),m.onGround(),m.isInWater(),m.isInLava(),m.isOnFire(),m.horizontalCollision,m.verticalCollision,m.isSprinting(),m.isShiftKeyDown(),m.isStaying(),m.isCommanded(),m.isPatrolling(),m.isWandering()});
  d.put("生存",new Object[]{m.getHealth(),m.getMaxHealth(),m.getAbsorptionAmount(),m.getGuiFoodLevel(),m.getActiveEffects().toString(),m.getTicksUsingItem(),m.isBlocking(),m.swinging,m.isCastingWand(),m.getUsedItemHand().name()});
  d.put("主人",new Object[]{id(o),o==null?-1:m.distanceTo(o),o==null?"":o.getDeltaMovement().toString()});
  d.put("导航",new Object[]{nav.isDone(),path==null?"":path.getTarget().toShortString(),path==null?0:path.getNodeCount(),path==null?0:path.getNextNodeIndex(),path!=null&&path.canReach(),path==null||path.isDone()?"":path.getNextEntityPos(m).toString(),mc.hasWanted(),mc.getWantedX(),mc.getWantedY(),mc.getWantedZ(),m.xxa,m.zza});
  String goals=m.goalSelector.getRunningGoals().map(g->g.getPriority()+":"+g.getGoal().getClass().getSimpleName()+g.getFlags()).toList().toString();d.put("运行目标",goals);
  if(!goals.equals(t.goals)){event(m,"任务变化",t.goals,goals);t.goals=goals;}
  StringBuilder gear=new StringBuilder();for(var slot:EquipmentSlot.values())gear.append(slot).append('=').append(stack(m.getItemBySlot(slot))).append(';');String kit=gear.toString();if(!kit.equals(t.gear)){event(m,"装备",kit);t.gear=kit;}
  d.put("主手",stack(m.getMainHandItem()));d.put("副手",stack(m.getOffhandItem()));
  if(t.frames==1 || t.frames%20==0){
   var slots=new java.util.ArrayList<String>();
   for(int i=0;i<m.getActiveStorageSize();i++){
    var item=m.getServantStorage().getItem(i);
    if(item.getItem() instanceof com.Polarice3.Goety.api.items.magic.IFocus focus){
     String key=String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item.getItem()));
     try{var p=cn.blockforge.generated.goetysupreme.focus.FocusProfiles.get(key,focus.getSpell());
      slots.add(i+":"+key+" "+p.roles()+" "+p.shape()+" "+p.reason()+" 冷却="+m.isWandFocusOnCooldown(key));
     }catch(RuntimeException|LinkageError ex){slots.add(i+":"+key+" "+ex);}
    }
   }
   event(m,"聚晶背包",slots,goals,m.xxa,m.zza,nav.isDone(),move);
  }
  String mode=e==null?"非战斗":m.tactics.onCircuit()?"牵制":m.tactics.retreating()?"撤离":m.isCrouchGuarding()?"蹲盾":m.isUsingShield()?"举盾":m.isCastingWand()?"施法":m.swinging?"挥击":move<.001?"静止":"移动";
  t.time.merge(mode,1,Integer::sum);if(m.isUsingShield())t.guard++;if(m.isCrouchGuarding())t.crouch++;
  if(e!=null){float yaw=(float)Math.toDegrees(Math.atan2(e.getZ()-m.getZ(),e.getX()-m.getX()))-90F;
   d.put("朝向误差",new float[]{net.minecraft.util.Mth.wrapDegrees(m.yHeadRot-m.yBodyRot),net.minecraft.util.Mth.wrapDegrees(m.yHeadRot-yaw),net.minecraft.util.Mth.wrapDegrees(m.yBodyRot-yaw)});
   var box=e.getBoundingBox();var hit=PlayerMobMeleeAttackGoal.nearest(m,e);double gap=PlayerMobMeleeAttackGoal.gapDistanceSqr(m.getBoundingBox(),hit.getBoundingBox());
   d.put("敌人",new Object[]{foe,e.getHealth(),e.position().toString(),e.getDeltaMovement().toString(),box.toString(),e.getBbWidth(),e.getBbHeight(),id(e instanceof Mob a?a.getTarget():null),e.invulnerableTime,e.isInvulnerable(),e.swinging,e.getYRot(),e.getXRot(),e.getPose().name()});
   d.put("攻击几何",new Object[]{m.distanceTo(e),Math.sqrt(gap),Math.sqrt(m.meleeAttackReachSqr()),id(hit),hit.getBoundingBox().toString(),m.hasLineOfSight(e),PlayerMobAttackValue.protection(e)});
   if(e instanceof net.minecraft.world.entity.boss.wither.WitherBoss w)d.put("副头",new int[]{w.getAlternativeTarget(1),w.getAlternativeTarget(2)});
   if(m.tactics.onCircuit()){String prior=kite.put(e.getUUID(),t.name);if(prior!=null)flag(m,"MULTIPLE_KITERS",prior);}
   if(move<.001&&!m.swinging&&!m.isCastingWand()){t.idle++;if(t.idle==20||t.idle%100==0)event(m,"停步",t.idle,goals);if(t.idle>=20)flag(m,m.isCrouchGuarding()?"GUARD_STALL":nav.isDone()?"IDLE_WITH_TARGET":"MOVE_NO_PROGRESS",t.idle);}else t.idle=0;
   if(++t.nohit>=40&&move>.01)flag(m,"ORBIT_NO_OUTPUT",t.nohit,goals);
   if(t.prev!=null&&v.horizontalDistanceSqr()>.001&&v.multiply(1,0,1).dot(t.prev)<0){if(++t.turns>1)flag(m,"PATH_OSCILLATION",t.turns);}else if(m.tickCount%20==0)t.turns=0;t.prev=v.multiply(1,0,1);
  }
  if(t.frames==1)event(m,"身份",t.name,m.level().dimension().location().toString());
  if(t.frames%200==0)summary(t,m.getUUID(),"阶段累计");log(m,"仆从-"+m.getUUID(),mode,d);d.clear();
 }catch(RuntimeException ex){get(m).data.clear();event(m,"采集异常",ex.toString());}}
}
