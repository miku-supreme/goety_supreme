package cn.blockforge.generated.goetysupreme.entity;

import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.projectiles.RazorWind;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.Spell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.ShockwaveSpell;
import com.Polarice3.Goety.common.magic.spells.necromancy.IceBouquetSpell;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

final class GreenSmithBorrowExtras {
    static final int WIND=4, GHOST=5, FROST=6;
    private static final int MAX_CRYPT_LEVEL=3;
    private static final ResourceLocation CRYPT=ResourceLocation.fromNamespaceAndPath("goety_supreme","crypt_necromancer_servant");
    private GreenSmithBorrowExtras() {}

    // 固定编号，不因卸载觉醒而把墓穴借力错认成风系。
    static int pick(AbstractGreenSmith smith) {
        boolean awaken=ModList.get().isLoaded("goetyawaken") && Awaken.PLAGUES!=null;
        int base=AbstractGreenSmith.BORROW_SKILLS+(awaken?2:0);
        int choice=smith.getRandom().nextInt(base+(smith.smallBossSoulJarTypes.contains(CRYPT)?1:0));
        return choice==base?FROST:choice;
    }
    private static final class Awaken {
        static final Spell PLAGUES=load();
        static Spell load(){
            try {
                return Class.forName("com.k1sak1.goetyawaken.common.magic.spells.wind.DesertPlaguesSpell")
                        .asSubclass(Spell.class).getConstructor().newInstance();
            } catch(ReflectiveOperationException | LinkageError | ClassCastException ex){
                com.mojang.logging.LogUtils.getLogger().warn("觉醒灾云接口不可用",ex);
                return null;
            }
        }
    }
    static void cast(AbstractGreenSmith s,ServerLevel server,LivingEntity target){
        if(target==null || !target.isAlive())return;
        if(s.borrowedSkill==FROST){
            CryptNecromancerServant.FrostCast.launch(s,server,target,MAX_CRYPT_LEVEL);
        } else if(ModList.get().isLoaded("goetyawaken")) {
            if(s.borrowedSkill==GHOST){
                new IceBouquetSpell().mobSpellResult(s,new ItemStack(ModItems.NAMELESS_STAFF.get()));
            } else if(Awaken.PLAGUES!=null){
                var staff=new ItemStack(ModItems.WIND_STAFF.get());
                staff.enchant(ModEnchantments.RADIUS.get(),2);
                staff.enchant(ModEnchantments.POTENCY.get(),2);
                staff.enchant(ModEnchantments.DURATION.get(),1);
                Awaken.PLAGUES.mobSpellResult(s,staff);
            }
        }
    }
    static void charge(AbstractGreenSmith s,ServerLevel server,Vec3 tip,int count){
        if(s.borrowedSkill==WIND){
            ServerParticleUtil.windParticle(server,ColorUtil.WHITE,0.5F+server.random.nextFloat()*1.5F,0,s.getId(),s.position());
            ServerParticleUtil.windParticle(server,ColorUtil.WHITE,0.5F,0,-1,tip);
        } else {
            boolean ice=s.borrowedSkill==FROST;
            server.sendParticles(ice?ParticleTypes.SNOWFLAKE:ParticleTypes.SOUL_FIRE_FLAME,tip.x,tip.y,tip.z,count,0.16,0.16,0.16,0.02);
            server.sendParticles(ice?new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK,net.minecraft.world.level.block.Blocks.BLUE_ICE.defaultBlockState()):ParticleTypes.SOUL,
                    tip.x,tip.y,tip.z,Math.max(2,count/2),0.18,0.18,0.18,0.02);
        }
    }
    static void cloneCast(AbstractGreenSmith s,ServerLevel server){
        var target=s.getTarget();
        if(s.borrowedSkill==GHOST){
            s.waveDelay=s.cloneSlot*AbstractGreenSmith.TRIDENT_BURST_INTERVAL;
            if(s.waveDelay==0)shock(s,server);
        } else if(target==null || !target.isAlive())s.cloneDismissPending=true;
        else if(s.borrowedSkill==FROST){
            s.borrowedBlizzard=new CryptNecromancerServant.FrostCast();
            s.borrowedBlizzard.start(s,server,target,MAX_CRYPT_LEVEL);
        } else {
            int level=s.effectiveSoulJarUpgrades();
            RazorWind blade=new RazorWind(server,s);
            blade.setPos(s.getX(),s.getEyeY()-0.3,s.getZ());
            blade.shoot(target.getX()-s.getX(),target.getEyeY()-s.getEyeY(),target.getZ()-s.getZ(),1.6F,1);
            blade.setDamage(2*level+(float)s.getAttributeValue(Attributes.ATTACK_DAMAGE));
            blade.setRadius(0.6F+level/2);
            if(server.addFreshEntity(blade)){
                var sound=ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.fromNamespaceAndPath("goetyawaken","parched_shoot"));
                if(sound!=null)s.playSound(sound,1,1);
                s.swing(InteractionHand.MAIN_HAND);
            }
            s.cloneDismissPending=true;
        }
    }
    private static void shock(AbstractGreenSmith s,ServerLevel server){
        new ShockwaveSpell().SpellResult(server,s,ItemStack.EMPTY,new SpellStat(2,2,0,2.0,2,2.0F));
        s.cloneDismissPending=true;
    }
    static boolean tickClone(AbstractGreenSmith s){
        if(!(s.level() instanceof ServerLevel server))return false;
        if(s.waveDelay>0 && --s.waveDelay==0)shock(s,server);
        if(s.borrowedBlizzard!=null && !s.borrowedBlizzard.tick(s,server,MAX_CRYPT_LEVEL)){
            s.borrowedBlizzard=null;
            s.cloneDismissPending=true;
        }
        if(s.cloneDismissPending && !s.isCasting() && s.borrowedSkill>=AbstractGreenSmith.BORROW_SKILLS){
            s.dismissClone();return true;
        }
        return false;
    }
}
