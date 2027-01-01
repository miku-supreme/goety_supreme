package cn.blockforge.generated.goetysupreme.spell;

import cn.blockforge.generated.goetysupreme.entity.PrisonDetector;
import cn.blockforge.generated.goetysupreme.util.ModEntityTypes;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.common.magic.spells.VexSpell;
import com.Polarice3.Goety.utils.EffectsUtil;
import com.Polarice3.Goety.utils.WandUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/** 沿用恼鬼的施法配置，不借用其召唤物、限时寿命或清场逻辑。 */
public final class SentrySpell extends VexSpell {
    @Override public SpellType getSpellType() { return SpellType.GEOMANCY; }
    public static final int LIMIT=12;
    @Override public int summonLimit() { return LIMIT; }
    @Override public Predicate<LivingEntity> summonPredicate() {
        return e -> e instanceof PrisonDetector d && d.independent();
    }
    @Override public List<Enchantment> acceptedEnchantments() {
        return new ArrayList<>(List.of(ModEnchantments.POTENCY.get()));
    }
    public static List<PrisonDetector> owned(ServerLevel level, LivingEntity caster) {
        List<PrisonDetector> list = new ArrayList<>();
        for (var e : level.getAllEntities()) {
            if (e instanceof PrisonDetector d && d.independent() && d.isAlive()
                    && caster.getUUID().equals(d.getOwnerId())) list.add(d);
        }
        return list;
    }
    @Override public void commonResult(ServerLevel level, LivingEntity caster) {
        if (!isShifting(caster)) return;
        for (var d : owned(level,caster)) if(!d.built())d.kill();
        for (int i=0; i<level.random.nextInt(35)+10; i++)
            level.sendParticles(ParticleTypes.POOF,caster.getX(),caster.getEyeY(),caster.getZ(),1,0,0,0,0);
        playSound(level,caster,SoundEvents.EVOKER_CAST_SPELL);
    }
    @Override public void SpellResult(ServerLevel level, LivingEntity caster, ItemStack staff, SpellStat stats) {
        if (isShifting(caster)) { commonResult(level,caster); return; }
        boolean formation = RelicStaff.axis(staff);
        int count = Math.min(summonLimit()-owned(level,caster).size(), formation ? 6 : rightStaff(staff) ? 3+level.random.nextInt(2) : 2);
        int potency = stats.getPotency();
        if (WandUtil.enchantedFocus(caster)) potency += WandUtil.getPotencyLevel(caster);
        int placed = 0;
        for (int i=0; i<count; i++) {
            var d = ModEntityTypes.PRISON_DETECTOR.get().create(level);
            if (d == null) continue;
            d.setTrueOwner(caster);
            var origin = caster.blockPosition().above();
            boolean safe = formation && RelicStaff.place(level,caster,d,i,6,true) && caster.hasLineOfSight(d);
            int start = safe ? 0 : level.random.nextInt(25);
            for (int j=0; !safe && j<25; j++) {
                int cell = (start+j)%25;
                var pos = origin.offset(cell%5-2,0,cell/5-2);
                if (!level.hasChunkAt(pos)) continue;
                d.moveTo(pos,0,0);
                if (level.noCollision(d) && caster.hasLineOfSight(d)
                        && level.getEntitiesOfClass(PrisonDetector.class,d.getBoundingBox()).isEmpty()) {
                    safe = true;
                    break;
                }
            }
            if (!safe) break;
            d.finalizeSpawn(level,level.getCurrentDifficultyAt(d.blockPosition()),MobSpawnType.MOB_SUMMONED,null,null);
            d.setPersistenceRequired();
            if (potency > 0) d.addEffect(new MobEffectInstance(GoetyEffects.BUFF.get(),
                    EffectsUtil.infiniteEffect(), potency-1, false, false));
            SummonSap(caster,d);
            setTarget(caster,d);
            if (level.addFreshEntity(d)) {
                placed++;
                summonAdvancement(caster,d);
            }
        }
        if (placed > 0) {
            playSound(level,caster,SoundEvents.EVOKER_CAST_SPELL);
            SummonDown(caster);
        }
    }
}
