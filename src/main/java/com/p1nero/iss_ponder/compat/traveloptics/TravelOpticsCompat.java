package com.p1nero.iss_ponder.compat.traveloptics;

import com.p1nero.iss_ponder.PreviewArena;
import com.p1nero.iss_ponder.api.SpellPreviewAdapter;
import com.p1nero.iss_ponder.api.SpellPreviewContext;
import com.p1nero.iss_ponder.compat.CompatModule;
import com.p1nero.iss_ponder.compat.support.PreviewActions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;

/**
 * Upstream: Traveloptics spell onCast/recast state, ReversalEffect, EchoOfTheAbyssSpell#checkPreCastConditions.
 * Audited release JARs and exact implementation paths: docs/compatibility/releases.json and SPELL_AUDIT.md.
 */
public final class TravelOpticsCompat extends CompatModule {
    public TravelOpticsCompat() {
        // T.O's 1.21.1 release is deprecated upstream, not an audited latest-Iron's profile.
        super("6.3.0-1.20.1,7.2.0-1.20.1", "unavailable");
        rule("rift_of_the_waning_moon", "com.gametechbc.traveloptics.spells.aqua.RiftOfWaningMoonSpell",
                () -> celestialWeapon("traveloptics:lament_of_the_moon", true));
        rule("descent_of_decay", "com.gametechbc.traveloptics.spells.nature.DescentOfDecaySpell",
                () -> celestialWeapon("traveloptics:reckoning_of_the_eternal_hunger", false));
        // Exact checkPreCastConditions weapon predicates; never replace the addon's validation.
        rule("apex_harvest", "com.gametechbc.traveloptics.spells.eldritch.ApexHarvestSpell",
                () -> PreviewActions.equipment("traveloptics:cursed_wraithblade", net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        rule("skypiercer", "com.gametechbc.traveloptics.spells.aqua.SkypiercerSpell",
                () -> PreviewActions.equipment("traveloptics:trident_of_the_eternal_maelstrom", net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        rule("shear_of_the_stars", "com.gametechbc.traveloptics.spells.ender.ShearOfTheStarsSpell",
                () -> PreviewActions.equipment("traveloptics:stellothorn", net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        rule("supernova", "com.gametechbc.traveloptics.spells.ender.SupernovaSpell",
                () -> chargedWeapon("traveloptics:wand_of_final_light", 250, Setup.WIDE));
        rule("extinction", "com.gametechbc.traveloptics.spells.fire.ExtinctionSpell",
                () -> chargedWeapon("traveloptics:gauntlet_of_extinction", 90, Setup.AIRBORNE_TARGET));
        rule("tectonic_rift", "com.gametechbc.traveloptics.spells.fire.TectonicRiftSpell",
                () -> PreviewActions.equipment("traveloptics:gauntlet_of_extinction", net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        rule("gyro_slash", "com.gametechbc.traveloptics.spells.fire.GyroSlashSpell",
                () -> chargedWeapon("traveloptics:infernal_devastator", 0, Setup.MELEE));
        rule("galena_shatter", "com.gametechbc.traveloptics.spells.lightning.GalenaShatterSpell",
                () -> PreviewActions.equipment("traveloptics:galenic_polarizer", net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        rule("call_forth_the_dead_king", "com.gametechbc.traveloptics.spells.blood.CallForthTheDeadKingSpell",
                () -> PreviewActions.castSource(io.redspace.ironsspellbooks.api.spells.CastSource.SCROLL));
        rule("jet_steam", "com.gametechbc.traveloptics.spells.aqua.JetSteamSpell", () -> PreviewActions.submerged(true));
        rule("blood_howl", "com.gametechbc.traveloptics.spells.blood.BloodHowlSpell", () -> PreviewActions.recasts(6, 12));
        rule("nocturnal_swarm", "com.gametechbc.traveloptics.spells.blood.NocturnalSwarmSpell", () -> PreviewActions.recasts(6, 12));
        rule("psychic_bolt", "com.gametechbc.traveloptics.spells.eldritch.PsychicBoltSpell", () -> PreviewActions.recasts(6, 12));
        rule("coral_barrage", "com.gametechbc.traveloptics.spells.aqua.CoralBarrageSpell", () -> PreviewActions.recasts(6, 12));
        rule("void_eruption", "com.gametechbc.traveloptics.spells.ender.VoidEruptionSpell", () -> PreviewActions.recasts(6, 12));
        rule("annihilation", "com.gametechbc.traveloptics.spells.fire.AnnihilationSpell", () -> PreviewActions.recasts(6, 12));
        rule("nullflare", "com.gametechbc.traveloptics.spells.holy.NullflareSpell", () -> PreviewActions.recasts(6, 12));
        rule("despair", "com.gametechbc.traveloptics.spells.ice.DespairSpell", () -> PreviewActions.recasts(6, 12));
        rule("reversal", "com.gametechbc.traveloptics.spells.eldritch.ReversalSpell", () -> PreviewActions.reversal());
        rule("echo_of_the_abyss", "com.gametechbc.traveloptics.spells.aqua.EchoOfTheAbyssSpell", () -> PreviewActions.submerged());
    }

    private enum Setup { WIDE, AIRBORNE_TARGET, MELEE }

    private static SpellPreviewAdapter chargedWeapon(String item, int followUp, Setup setup) {
        SpellPreviewAdapter weapon = PreviewActions.equipment(item, EquipmentSlot.MAINHAND);
        return new SpellPreviewAdapter() {
            @Override
            public void onSceneReady(SpellPreviewContext context) {
                if (setup != Setup.MELEE) context.caster().addTag(PreviewArena.WIDE_SHOT_TAG);
                if (setup == Setup.AIRBORNE_TARGET && context.primaryTarget() != null) {
                    var target = context.primaryTarget();
                    target.setNoGravity(true);
                    target.setPos(target.position().add(0, 1, 0));
                }
                weapon.beforeCast(context);
                software.bernie.geckolib.animatable.GeoItem.getOrAssignId(context.caster().getMainHandItem(), context.level());
                context.caster().doTick();
            }

            @Override
            public void beforeCast(SpellPreviewContext context) {
                if (setup == Setup.MELEE && context.primaryTarget() != null) {
                    var target = context.primaryTarget();
                    context.caster().setPos(target.getX(), target.getY(), target.getZ() - 2.5);
                }
            }

            @Override
            public Action tickAfterCast(SpellPreviewContext context) {
                return context.ticksSinceLastCast() < followUp ? Action.WAIT : Action.COMPLETE;
            }
        };
    }

    private static SpellPreviewAdapter celestialWeapon(String item, boolean needsLuna) {
        Method setLuna;
        try {
            setLuna = needsLuna ? Class.forName("com.gametechbc.traveloptics.data_manager.ElementalFuelManager")
                    .getMethod("setLuna", ItemStack.class, int.class) : null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
        SpellPreviewAdapter weapon = PreviewActions.equipment(item, EquipmentSlot.MAINHAND);
        return new SpellPreviewAdapter() {
            @Override
            public void beforeCast(SpellPreviewContext context) {
                weapon.beforeCast(context);
                if (setLuna == null) return;
                try {
                    setLuna.invoke(null, context.caster().getMainHandItem(), 100);
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException(failure);
                }
            }

            @Override
            public Action tickAfterCast(SpellPreviewContext context) {
                return context.ticksSinceLastCast() < 100 ? Action.WAIT : Action.COMPLETE;
            }
        };
    }
}
