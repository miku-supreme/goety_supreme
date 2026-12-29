package cn.blockforge.generated.goetysupreme.focus;

import java.io.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static cn.blockforge.generated.goetysupreme.focus.FocusProfile.*;

/** 仅分析类资源，不实例化附属实体，也不以试放法术探测效果。一次扫描器用于一次注册表预热。 */
public final class FocusAnalyzer {
    @FunctionalInterface public interface Resources {InputStream open(String file) throws IOException;}
    private static final String GOETY="com/Polarice3/Goety/";
    private static final Set<String> ROOTS=Set.of("SpellResult","touchResult","useSpell","startSpell","stopSpell",
            "onAffect","onAreaStart","onAreaEnd","onChainHit","conditionsMet","summonServants","summonMob",
            "blockResult","onBlockHit","shootProjectile","everCharge","onCast","onRelease","onUseTick",
            "executeSpellEffect","onEnterCastState","onStage","onExitCastState");
    private static final Set<String> HIT=Set.of("onHit","onHitEntity","onHitBlock","tick","m_6532_","m_5790_","m_8060_","m_8119_","onImpact");
    private final Resources input;
    private final Map<String,ClassNode> classes=new HashMap<>();
    private final Set<String> missing=new HashSet<>();
    private final Map<String,FocusProfile> cache=new HashMap<>();
    public FocusAnalyzer(Resources input){this.input=input;}
    private ClassNode read(String id){
        if(id==null || missing.contains(id))return null;
        ClassNode found=classes.get(id);
        if(found!=null)return found;
        try(InputStream stream=input.open(id+".class")){
            if(stream!=null){
                var node=new ClassNode();
                new ClassReader(stream).accept(node,ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
                classes.put(id,node);return node;
            }
        }catch(IOException|RuntimeException|LinkageError ignored){/* 无类资源的附属只用接口和显式规则。 */}
        missing.add(id);return null;
    }
    public FocusProfile analyze(String className){
        return cache.computeIfAbsent(className.replace('.','/'),this::inspect);
    }
    private static class Signals {
        final Set<String> facts=new TreeSet<>(),visited=new HashSet<>();
        final Set<String> spawned=new LinkedHashSet<>();
        void mark(String key){facts.add(key);}
        boolean has(String key){return facts.contains(key);}
    }
    private FocusProfile inspect(String id){
        Signals s=new Signals();
        Set<String> parents=new LinkedHashSet<>();
        Set<String> seenMethods=new HashSet<>();
        for(ClassNode n=read(id);n!=null && parents.add(n.name);n=read(n.superName)){
            if(n.name.equals(GOETY+"common/magic/Spell") || n.name.equals("java/lang/Object"))break;
            family(s,n.name);
            for(String it:n.interfaces)family(s,it);
            if(!n.name.equals(id) && n.name.equals(GOETY+"common/magic/SummonSpell"))break;
            for(MethodNode m:n.methods){
                if(m.name.equals("rightBlock"))s.mark("指定方块");
                if(m.name.equals("allowDimensionSelect"))s.mark("跨维度操作");
                if(ROOTS.contains(m.name) && seenMethods.add(m.name+m.desc))scan(s,n,m,false);
            }
        }
        if(!s.has("召唤接口"))for(String created:s.spawned){
            if(created.startsWith("net/minecraft/world/entity/projectile/")){
                if(Set.of("Arrow","SpectralArrow","ThrownTrident","SmallFireball","LargeFireball","WitherSkull").contains(simple(created)))s.mark("攻击弹体");
                continue;
            }
            if(created.startsWith("net/minecraft/"))continue;
            ClassNode child=read(created);
            if(child==null)continue;
            Set<String> supers=new HashSet<>();
            for(ClassNode c=child;c!=null && !c.name.startsWith("net/minecraft/") && supers.add(c.name);c=read(c.superName)){
                if(c.superName==null)break;
                if(c.superName.startsWith("net/minecraft/world/entity/projectile/") || c.name.contains("/projectiles/"))s.mark("弹体基类");
                if(c.superName.endsWith("/SpellExplosion"))s.mark("法术爆炸");
                for(MethodNode m:c.methods)if(HIT.contains(m.name))scan(s,c,m,true);
            }
        }
        return classify(s);
    }
    private static String simple(String name){return name.substring(name.lastIndexOf('/')+1);}
    private static void family(Signals s,String name){
        if(name.equals(GOETY+"common/magic/SummonSpell")||name.equals(GOETY+"api/magic/ISummonSpell"))s.mark("召唤接口");
        if(name.equals(GOETY+"common/magic/TouchSpell")||name.endsWith("/ITouchSpell"))s.mark("接触");
        if(name.endsWith("/IChargingSpell") || name.equals(GOETY+"common/magic/ChargingSpell"))s.mark("引导");
        if(name.endsWith("/BreathingSpell"))s.mark("吐息");
        if(name.startsWith("com/mc_xiaoming/GoetyLadder/"))switch(simple(name)){
            case "PassiveToggleSpell","IPassiveToggleSpell" -> s.mark("被动开关");
            case "StagedCastSpell","IStagedCastSpell" -> s.mark("多阶段");
            case "AreaSpell","IAreaSpell" -> s.mark("范围接口");
            case "ChainSpell","IChainSpell" -> s.mark("连锁接口");
            case "ConsumableSummonSpell" -> s.mark("材料召唤");
        }
    }
    private static AbstractInsnNode next(AbstractInsnNode n){
        do{n=n.getNext();}while(n!=null && n.getOpcode()<0);
        return n;
    }
    private static AbstractInsnNode prev(AbstractInsnNode n){
        do{n=n.getPrevious();}while(n!=null && n.getOpcode()<0);
        return n;
    }
    private static boolean caster(MethodNode method,AbstractInsnNode insn){
        if(!(insn instanceof VarInsnNode v) || v.getOpcode()!=Opcodes.ALOAD)return false;
        Type[] args=Type.getArgumentTypes(method.desc);
        return (method.access & Opcodes.ACC_STATIC)==0 && args.length>=2 && v.var==2
                && args[1].getDescriptor().equals("Lnet/minecraft/world/entity/LivingEntity;");
    }
    private static boolean returnsImmediately(AbstractInsnNode n){
        return n!=null && (n.getOpcode()==Opcodes.RETURN || (n.getOpcode()==Opcodes.ICONST_0 && next(n)!=null && next(n).getOpcode()==Opcodes.IRETURN));
    }
    private void scan(Signals s,ClassNode n,MethodNode m,boolean downstream){
        if(!s.visited.add(n.name+"."+m.name+m.desc))return;
        boolean condition=m.name.equals("conditionsMet");
        boolean playerBranch=false,work=false;
        for(AbstractInsnNode i:m.instructions){
            if(i instanceof TypeInsnNode t){
                if(t.getOpcode()==Opcodes.NEW && t.desc.endsWith("ExplosionEntity"))s.mark("法术爆炸");
                if(t.getOpcode()==Opcodes.NEW && t.desc.endsWith("TeleportTask"))s.mark("位置改变");
                if(t.getOpcode()==Opcodes.NEW && !downstream && !condition && !t.desc.startsWith("java/")
                        && !t.desc.startsWith("net/minecraft/world/effect/") && !t.desc.contains("/particles/"))s.spawned.add(t.desc);
                if(!downstream && (t.desc.equals("net/minecraft/world/entity/player/Player") || t.desc.equals("net/minecraft/server/level/ServerPlayer")) && caster(m,prev(i))){
                    if(t.getOpcode()==Opcodes.INSTANCEOF && next(i) instanceof JumpInsnNode j){
                        playerBranch=true;s.mark("玩家分支");
                        // stopSpell 常常只为玩家登记冷却，不能据此否认此前的 useSpell/SpellResult。
                        if(!work && !m.name.equals("stopSpell") && ((j.getOpcode()==Opcodes.IFEQ && returnsImmediately(next(j.label))) || (j.getOpcode()==Opcodes.IFNE && returnsImmediately(next(j)))))s.mark("玩家限定");
                    }
                    if(t.getOpcode()==Opcodes.CHECKCAST && !playerBranch)s.mark("玩家强转");
                }
            }
            if(condition)continue;
            if(i instanceof FieldInsnNode field && field.getOpcode()==Opcodes.GETSTATIC && field.owner.contains("Config")
                    && field.name.toLowerCase(Locale.ROOT).endsWith("damage"))s.mark("伤害配置");
            if(i instanceof FieldInsnNode field && field.getOpcode()==Opcodes.GETSTATIC && (field.owner.endsWith("Effects")||field.owner.endsWith("/GLEffect")))s.mark("效果:"+field.name);
            if(i instanceof InvokeDynamicInsnNode dyn){
                for(Object arg:dyn.bsmArgs)if(arg instanceof Handle h && h.getOwner().equals(n.name))helper(s,n,h.getName(),h.getDesc(),downstream);
            }
            if(!(i instanceof MethodInsnNode call))continue;
            if(call.name.equals("<init>") || call.desc.endsWith(")V") && !call.name.startsWith("set"))work=true;
            if(call.owner.equals(n.name))helper(s,n,call.name,call.desc,downstream);
            if(!downstream && !call.owner.equals(n.name) && (call.name.equals("SpellResult")
                    || call.owner.endsWith("Spells") && call.desc.contains("Lnet/minecraft/world/entity/LivingEntity;"))){
                ClassNode delegate=read(call.owner);
                if(delegate!=null)helper(s,delegate,call.name,call.desc,false);
            }
            switch(call.name){
                case "setShields","setShieldTime" -> s.mark("护盾值");
                case "forcePush","forcefulKnockBack" -> s.mark("区域击退");
                case "setGrappling","getGrappling" -> s.mark("位置改变");
                case "m_20334_","setDeltaMovement" -> {if(!downstream && call.owner.endsWith("/LivingEntity"))s.mark("生物位移");}
                case "hasSummonType","hasSummon","getRecallBlockPos","recall","isHarvestable","isTillable","setEffectTool","hasExperience","soulsFull","changeSheepColor","rotate","setBlock","m_7731_","destroyBlock","m_46961_" -> s.mark("界面或地形");
                case "createWaves","summonTridentSurround","summonTridentCross","skyFocusStrike","summonQuadOffensiveTrap","summonCircleTrap" -> s.mark("范围攻击");
                case "startBeam" -> s.mark("引导射线");
                case "setDamage","setBaseDamage","setExtraDamage","setExplosionPower","setAreaDamage","setArrowBonus","m_36781_" -> s.mark("配置弹体伤害");
                case "damageMultiply","amplifyKeySpellDamage" -> s.mark("伤害倍率");
                case "explosionDamage","explodeHurt" -> s.mark("法术爆炸");
                case "spawnFangs","spawnFangLine","spawnSpikes","spawnSpikeLine","setDungeonFangs" -> s.mark("尖刺攻击");
                case "openMenu","m_5893_","openScreen","openGui","openContainer","setBlockAndUpdate","m_46597_" -> s.mark("界面或地形");
                case "setSecondsOnFire","m_20254_" -> s.mark("点燃");
                case "hurt","m_6469_" -> {if(call.desc.contains("DamageSource;"))s.mark(downstream?"下游伤害":"伤害");}
                case "heal","m_5634_" -> s.mark(downstream?"下游治疗":"治疗");
                case "areAllies","isAlliedTo","m_7307_" -> s.mark("阵营");
                case "getTrueOwner" -> s.mark("归属");
                case "addEffect","m_7292_","m_147207_" -> s.mark("施加状态");
                case "setTrueOwner","setOwnerId" -> s.mark("设置归属");
                case "addFreshEntity","m_7967_","addFreshEntityWithPassengers","m_47205_" -> s.mark("生成实体");
                case "shoot","shootFromRotation","m_6686_","m_37251_","setPower" -> s.mark("发射");
                case "getTarget","m_5448_","getLivingTarget","entityResult" -> s.mark("目标");
                case "blockResult" -> s.mark("落点");
                case "rayTrace","clip","m_45547_" -> s.mark("射线");
                case "getEntitiesOfClass","getEntities","m_6443_","m_45976_","m_45933_" -> s.mark("范围搜索");
                case "isShifting","isShiftKeyDown","m_6144_" -> s.mark("潜行分支");
                case "teleportTo","randomTeleport","m_6021_","m_20984_" -> s.mark("位置改变");
                case "getRadius" -> s.mark("读取半径");
                case "getRange" -> s.mark("读取射程");
            }
        }
    }
    private void helper(Signals s,ClassNode n,String name,String desc,boolean downstream){
        if(name.startsWith("<"))return;
        for(MethodNode method:n.methods)if(name.equals(method.name)&&desc.equals(method.desc)){
            scan(s,n,method,downstream);return;
        }
    }
    private static FocusProfile classify(Signals s){
        EnumSet<Role> roles=EnumSet.noneOf(Role.class);
        Shape shape=Shape.UNKNOWN;Target target=Target.UNKNOWN;Mode mode=s.has("引导")?Mode.CHANNEL:Mode.NORMAL;
        String blocked="";
        if(s.has("被动开关")){roles.add(Role.PASSIVE);mode=Mode.TOGGLE;blocked="被动开关";}
        else if(s.has("多阶段")){
            mode=Mode.STAGED;blocked="需要多阶段适配";
            if(s.has("配置弹体伤害") || s.has("伤害配置"))roles.add(Role.DAMAGE);
        }
        else if(s.has("召唤接口") || (s.has("生成实体") && s.has("设置归属") && !s.has("发射") && !s.has("弹体基类") && !s.has("下游伤害") && !s.has("配置弹体伤害") && !s.has("伤害配置"))){
            roles.add(Role.SUMMON);target=Target.GROUND;shape=Shape.GROUND;
        }else if(s.has("治疗") && !s.has("伤害") && !s.has("下游伤害") && !s.has("生成实体")){
            roles.add(Role.HEAL);target=Target.SELF;shape=s.has("范围搜索")?Shape.SELF_AREA:Shape.NONE;
            if(s.has("施加状态"))roles.add(Role.BUFF);
            blocked="须核对治疗目标";
        }else if(s.has("护盾值")){
            roles.add(Role.BUFF);roles.add(Role.SHIELD);target=Target.SELF;shape=Shape.NONE;
        }else if(s.has("跨维度操作") || s.has("位置改变") || s.has("生物位移") && !s.has("目标") && !s.has("范围搜索") && !s.has("生成实体")){
            roles.add(Role.DISPLACEMENT);blocked="需要位移安全判定";
        }else{
            if(s.has("接触"))shape=Shape.TOUCH;
            else if(s.has("吐息"))shape=Shape.CONE;
            else if(s.has("连锁接口"))shape=Shape.CHAIN;
            else if(s.has("攻击弹体") || (s.has("发射")||s.has("弹体基类")) && s.has("生成实体"))shape=Shape.PROJECTILE;
            else if(s.has("射线"))shape=Shape.RAY;
            else if(s.has("目标"))shape=Shape.LOCK;
            else if(s.has("落点"))shape=Shape.GROUND;
            else if(s.has("读取半径") && !s.has("读取射程") && (s.has("法术爆炸") || s.has("范围接口")))shape=Shape.SELF_AREA;
            if(s.has("施加状态") && (s.has("范围搜索")||s.has("范围接口")) && !s.has("下游伤害")
                    && (s.has("效果:f_19613_")||s.has("效果:f_19597_")||s.has("效果:TANGLED")||s.has("效果:WEAKNESS")||s.has("效果:STUNNED"))){
                roles.add(Role.DEBUFF);target=Target.ENEMY;blocked="须核对减益范围";
            }
            boolean offensive=s.has("攻击弹体") || s.has("下游伤害") || s.has("尖刺攻击") || s.has("法术爆炸") || s.has("范围攻击")
                    || s.has("伤害配置") && s.has("引导射线")
                    || s.has("伤害配置") && (s.has("伤害倍率")||s.has("发射")||s.has("生成实体"))
                    || s.has("配置弹体伤害") && (s.has("弹体基类")||s.has("发射")||s.has("生成实体"))
                    || s.has("点燃") && (s.has("接触") || s.has("发射"))
                    || s.has("伤害") && (s.has("目标")||s.has("射线")||s.has("接触")||s.has("连锁接口")||s.has("吐息")||s.has("范围搜索"));
            if(offensive){
                roles.add(Role.DAMAGE);target=Target.ENEMY;
                if(s.has("治疗"))roles.add(Role.DRAIN);
                if(shape==Shape.UNKNOWN)blocked="须核对攻击空间";
            }else if(roles.isEmpty() && (s.has("界面或地形")||s.has("指定方块"))){
                roles.add(Role.UTILITY);target=Target.NONE;
            }else if(roles.isEmpty() && s.has("区域击退") && s.has("范围搜索")){
                roles.add(Role.CONTROL);target=Target.ENEMY;blocked="须核对控制空间";
            }else if(roles.isEmpty() && s.has("施加状态") && !s.has("生成实体") && !s.has("范围搜索") && !s.has("目标")
                    && s.facts.stream().anyMatch(e->e.startsWith("效果:"))){
                roles.add(Role.BUFF);target=Target.SELF;blocked="须核对效果归属";
            }
        }
        if(s.has("玩家限定")||s.has("玩家强转"))blocked="需要玩家身份";
        else if(s.has("材料召唤"))blocked="需要消耗物适配";
        return new FocusProfile(roles,target,shape,mode,blocked,null,null,s.facts,"自动");
    }
}
