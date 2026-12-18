package com.p1nero.iss_ponder.compat.cataclysm;

import com.p1nero.iss_ponder.api.SpellPreviewAdapter;
import com.p1nero.iss_ponder.api.SpellPreviewContext;
import com.p1nero.iss_ponder.compat.CompatModule;
import com.p1nero.iss_ponder.compat.support.PreviewActions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.Villager;

/**
 * Upstream: Cataclysm Spellbooks spell onCast/recast state; RewireSpell requires an IMagicSummon target.
 * Audited release JARs and exact implementation paths: docs/compatibility/releases.json and SPELL_AUDIT.md.
 */
public final class CataclysmCompat extends CompatModule {
    public CataclysmCompat() {
        // Runtime mod versions include the MC suffix (Forge resolves ${file.jarVersion} from the manifest).
        super("1.2.9-1.20.1", "1.1.14-1.21,1.1.15-1.21");
        // Forge ThothsWitnessSpell#canBeCastedBy requires at least one Pharaoh armor piece.
        rule("thoths_witness", "net.acetheeldritchking.cataclysm_spellbooks.spells.holy.ThothsWitnessSpell",
                () -> PreviewActions.equipment("cataclysm_spellbooks:pharaoh_helmet", net.minecraft.world.entity.EquipmentSlot.HEAD));
        rule("final_rend", "net.acetheeldritchking.cataclysm_spellbooks.spells.blood.FinalRendSpell", () -> PreviewActions.recasts(6, 12));
        rule("quick_strike", "net.acetheeldritchking.cataclysm_spellbooks.spells.blood.QuickStrikeSpell", () -> PreviewActions.recasts(6, 12));
        rule("abyss_fireball", "net.acetheeldritchking.cataclysm_spellbooks.spells.fire.AbyssFireballSpell", () -> PreviewActions.recasts(6, 12));
        rule("piercing_bone", "net.acetheeldritchking.cataclysm_spellbooks.spells.fire.BonePierceSpell", () -> PreviewActions.recasts(6, 12));
        rule("meteor_spew", "net.acetheeldritchking.cataclysm_spellbooks.spells.fire.MeteorSpewSpell", () -> PreviewActions.recasts(6, 12));
        rule("cryopiercer", "net.acetheeldritchking.cataclysm_spellbooks.spells.ice.CryopiercerSpell", () -> PreviewActions.recasts(6, 12));
        rule("phantasmal_blade", "net.acetheeldritchking.cataclysm_spellbooks.spells.ice.PhantasmalBladeSpell", () -> PreviewActions.recasts(6, 12));
        rule("amethyst_puncture", "net.acetheeldritchking.cataclysm_spellbooks.spells.nature.AmethystPunctureSpell", () -> PreviewActions.recasts(6, 12));
        rule("disabling_swipe", "net.acetheeldritchking.cataclysm_spellbooks.spells.technomancy.DisablingSwipeSpell", () -> PreviewActions.recasts(6, 12));
        rule("laserbolt", "net.acetheeldritchking.cataclysm_spellbooks.spells.technomancy.LaserboltSpell", () -> PreviewActions.recasts(6, 12));
        rule("missile_launch", "net.acetheeldritchking.cataclysm_spellbooks.spells.technomancy.MissileLaunchSpell", () -> PreviewActions.recasts(6, 12));
        rule("shutdown", "net.acetheeldritchking.cataclysm_spellbooks.spells.technomancy.ShutdownSpell", CataclysmCompat::interruptedAttack);
        rule("rewire", "net.acetheeldritchking.cataclysm_spellbooks.spells.technomancy.RewireSpell", () -> PreviewActions.friendlySummon("cataclysm_spellbooks:summoned_watcher"));
    }

    private static SpellPreviewAdapter interruptedAttack() {
        return new SpellPreviewAdapter() {
            @Override
            public void onCastCompleted(SpellPreviewContext context) {
                var target = context.primaryTarget();
                if (target == null) return;
                Villager witness = EntityType.VILLAGER.create(context.level());
                if (witness == null) return;
                witness.setNoAi(true);
                witness.moveTo(target.getX() + 1.5, target.getY(), target.getZ(), 90, 0);
                context.level().addFreshEntity(witness);
            }

            @Override
            public Action tickAfterCast(SpellPreviewContext context) {
                if (context.ticksSinceLastCast() == 8 && context.primaryTarget() instanceof Mob attacker) {
                    for (Villager witness : context.level().getEntitiesOfClass(Villager.class, attacker.getBoundingBox().inflate(2))) {
                        attacker.lookAt(witness, 180, 90);
                        attacker.swing(InteractionHand.MAIN_HAND, true);
                        attacker.doHurtTarget(witness);
                        com.p1nero.iss_ponder.ISSPonderMod.LOGGER.debug("Shutdown preview: attacker HP={}, villager HP={}",
                                attacker.getHealth(), witness.getHealth());
                        break;
                    }
                }
                return context.ticksSinceLastCast() < 16 ? Action.WAIT : Action.COMPLETE;
            }
        };
    }
}
