package com.p1nero.iss_ponder.server;

import com.mojang.authlib.GameProfile;
import com.p1nero.iss_ponder.ISSPonderMod;
import com.p1nero.iss_ponder.PreviewArena;
import com.p1nero.iss_ponder.api.AdapterFailures;
import com.p1nero.iss_ponder.api.SafePreviewAdapter;
import com.p1nero.iss_ponder.api.SpellPreviewAdapter;
import com.p1nero.iss_ponder.api.SpellPreviewAdapters;
import com.p1nero.iss_ponder.api.SpellPreviewContext;
import com.p1nero.iss_ponder.mixin.WallOfFireEntityAccessor;
import com.p1nero.iss_ponder.network.ModNetwork;
import com.p1nero.iss_ponder.network.OptionalParticleOptions;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.mobs.dead_king_boss.DeadKingSoulEntity;
import io.redspace.ironsspellbooks.entity.spells.fiery_dagger.FieryDaggerEntity;
import io.redspace.ironsspellbooks.entity.spells.wall_of_fire.WallOfFireEntity;
import io.redspace.ironsspellbooks.network.EntityEventPacket;
import io.redspace.ironsspellbooks.network.particles.AbsorptionParticlesPacket;
import io.redspace.ironsspellbooks.network.particles.BloodSiphonParticlesPacket;
import io.redspace.ironsspellbooks.network.particles.FieryExplosionParticlesPacket;
import io.redspace.ironsspellbooks.network.particles.FortifyAreaParticlesPacket;
import io.redspace.ironsspellbooks.network.particles.FrostStepParticlesPacket;
import io.redspace.ironsspellbooks.network.particles.HealParticlesPacket;
import io.redspace.ironsspellbooks.network.particles.OakskinParticlesPacket;
import io.redspace.ironsspellbooks.network.particles.RegenCloudParticlesPacket;
import io.redspace.ironsspellbooks.network.particles.ShockwaveParticlesPacket;
import io.redspace.ironsspellbooks.network.particles.TeleportParticlesPacket;
import io.redspace.ironsspellbooks.network.spells.GuidingBoltManagerStartTrackingPacket;
import io.redspace.ironsspellbooks.network.spells.GuidingBoltManagerStopTrackingPacket;
import io.redspace.ironsspellbooks.particle.SwirlingParticleOptions;
import io.redspace.ironsspellbooks.particle.TraceParticleOptions;
import io.redspace.ironsspellbooks.particle.ZapParticleOption;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.registration.ChannelAttributes;
import net.neoforged.neoforge.network.registration.NetworkPayloadSetup;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Runs the real spell lifecycle on a server-only FakePlayer and projects its state to one client.
 *
 * <p>Upstream lifecycle references: Iron's Spellbooks
 * {@code AbstractSpell#attemptInitiateCast}, {@code AbstractSpell#castSpell},
 * {@code MagicData}, and {@code MagicManager#tick}. PonderLevel is client-only,
 * so arbitrary spell logic must remain in this real ServerLevel.</p>
 */
@EventBusSubscriber(modid = ISSPonderMod.MOD_ID)
public final class PreviewSessionManager {
    public static final ResourceKey<Level> PREVIEW_LEVEL = ResourceKey.create(
            Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(ISSPonderMod.MOD_ID, "spell_preview"));

    private static final int FLOOR_Y = 64;
    private static final int CAST_DELAY = 30;
    private static final int MAX_TARGET_WAIT_TICKS = 100;
    private static final int MAX_CAST_TICKS = 20 * 20;
    private static final int MAX_PAUSE_TICKS = 20 * 60;
    private static final int EFFECT_TAIL_TICKS = 20;
    private static final Map<UUID, Replay> REPLAYS = new HashMap<>();
    private static final Set<ResourceLocation> WARNED = new HashSet<>();
    private static final Map<UUID, PreviewSession> SESSIONS = new HashMap<>();
    private static final Object FAKE_CONNECTION_LOCK = new Object();

    private PreviewSessionManager() {
    }

    public static void start(ServerPlayer player, ResourceLocation spellId, int requestedLevel) {
        start(player, spellId, requestedLevel, 0);
    }

    public static void start(ServerPlayer player, ResourceLocation spellId, int requestedLevel, int requestId) {
        if (!REPLAYS.containsKey(player.getUUID())) {
            open(player, spellId, requestedLevel, false, requestId);
        }
    }

    public static void replay(ServerPlayer player) {
        Replay replay = REPLAYS.get(player.getUUID());
        if (replay == null) return;
        PreviewSession session = SESSIONS.get(player.getUUID());
        if (session != null && player.server.getTickCount() - replay.lastReplayAt() < 20) {
            session.restartAt = replay.lastReplayAt() + 20;
            return;
        }
        open(player, replay.spellId(), replay.level(), true, 0);
    }

    public static void pause(ServerPlayer player, boolean paused) {
        PreviewSession session = SESSIONS.get(player.getUUID());
        if (session == null || paused == (session.pausedAt >= 0)) return;
        int now = player.server.getTickCount();
        if (paused) {
            session.pausedAt = now;
        } else {
            int delay = now - session.pausedAt;
            session.startAt += delay;
            if (session.lastCastCompletedAt != 0) session.lastCastCompletedAt += delay;
            if (session.releaseAt != 0) session.releaseAt += delay;
            session.pausedAt = -1;
        }
        session.projectionReady = !paused;
    }

    public static boolean hasPausedSession() {
        if (SESSIONS.isEmpty()) return false;
        for (PreviewSession session : SESSIONS.values()) {
            if (session.pausedAt >= 0) return true;
        }
        return false;
    }

    public static boolean isPausedEntity(Entity entity) {
        if (entity.level().dimension() != PREVIEW_LEVEL) return false;
        for (PreviewSession session : SESSIONS.values()) {
            if (session.pausedAt >= 0 && (session.simulatedPlayer == entity
                    || !(entity instanceof ServerPlayer) && session.projectedEntities.contains(entity.getUUID()))) return true;
        }
        return false;
    }

    public static void switchSpell(ServerPlayer player, ResourceLocation spellId, int requestedLevel) {
        switchSpell(player, spellId, requestedLevel, 0);
    }

    public static void switchSpell(ServerPlayer player, ResourceLocation spellId, int requestedLevel, int requestId) {
        if (REPLAYS.containsKey(player.getUUID())) {
            open(player, spellId, requestedLevel, false, requestId);
        }
    }

    private static void open(ServerPlayer player, ResourceLocation spellId, int requestedLevel, boolean replay, int requestId) {
        AbstractSpell spell = SpellRegistry.getSpell(spellId);
        ServerLevel level = player.server.getLevel(PREVIEW_LEVEL);
        if (spell == null || spell == SpellRegistry.none() || level == null || !spell.isEnabled()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("gui.iss_ponder.preview_unavailable"), true);
            end(player);
            return;
        }
        UUID owner = player.getUUID();
        int now = player.server.getTickCount();
        int spellLevel = Math.max(spell.getMinLevel(), Math.min(requestedLevel, spell.getMaxLevel()));
        release(player.server, owner);
        REPLAYS.put(owner, new Replay(spellId, spellLevel, replay ? now : Integer.MIN_VALUE / 2));
        try {
            SpellPreviewAdapter adapter = SpellPreviewAdapters.forSimulation(spellId, spell);
            boolean allowed = adapter.allowsSimulation();
            BlockPos origin = cellOrigin(owner);
            PreviewSession session = new PreviewSession(owner, spell, spellLevel, origin, player.position(), adapter);
            if (allowed) {
                SESSIONS.put(owner, session);
                createSimulatedPlayer(player, level, session);
                rebuildScene(level, session);
                session.startingHealth = session.simulatedPlayer.getHealth();
                session.startAt = now + CAST_DELAY;
            }
            if (replay && allowed) {
                ModNetwork.sendToPlayer(player, new ModNetwork.ProjectionStart(origin.getX(), origin.getY(), origin.getZ()));
            } else {
                ModNetwork.sendToPlayer(player, new ModNetwork.PreviewReady(spellId, spellLevel, allowed,
                        origin.getX(), origin.getY(), origin.getZ(), requestId));
            }
            ModNetwork.sendToPlayer(player, new ModNetwork.PreviewStatus(net.minecraft.network.chat.Component.translatable(
                    allowed ? "gui.iss_ponder.preparing" : "gui.iss_ponder.restricted")));
            if (allowed) {
                session.projectionReady = true;
                syncProjection(player, session, true);
            }
        } catch (RuntimeException | LinkageError failure) {
            warnOnce(spellId, failure);
            end(player);
        }
    }

    private static void warnOnce(ResourceLocation spellId, Throwable failure) {
        Throwable cause = AdapterFailures.cause(failure);
        if (WARNED.add(spellId)) {
            ISSPonderMod.LOGGER.warn("Stopped spell preview {} ({} {}): {}", spellId, spellId.getNamespace(),
                    AdapterFailures.version(spellId.getNamespace()), cause.toString());
        }
    }

    public static void end(ServerPlayer player) {
        if (REPLAYS.remove(player.getUUID()) != null) {
            release(player.server, player.getUUID());
            ModNetwork.sendToPlayer(player, new ModNetwork.ProjectionEnd());
        }
    }

    private static void release(MinecraftServer server, UUID owner) {
        PreviewSession session = SESSIONS.remove(owner);
        if (session == null) return;
        session.projectionReady = false;
        try {
            discardScene(server.getLevel(PREVIEW_LEVEL), session);
        } catch (RuntimeException | LinkageError failure) {
            warnOnce(session.spell.getSpellResource(), failure);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (SESSIONS.isEmpty()) return;
        MinecraftServer server = event.getServer();
        for (PreviewSession session : List.copyOf(SESSIONS.values())) {
            ServerPlayer player = server.getPlayerList().getPlayer(session.playerId);
            if (player == null) {
                REPLAYS.remove(session.playerId);
                release(server, session.playerId);
                continue;
            }
            try {
                tickSession(server, player, session);
            } catch (RuntimeException | LinkageError failure) {
                warnOnce(session.spell.getSpellResource(), failure);
                release(server, session.playerId);
                ModNetwork.sendToPlayer(player, new ModNetwork.PreviewStatus(
                        net.minecraft.network.chat.Component.translatable("gui.iss_ponder.cast_failed")));
            }
        }
    }

    @SubscribeEvent
    public static void onPreviewEntity(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != PREVIEW_LEVEL
                || SESSIONS.isEmpty() || event.getEntity() instanceof ServerPlayer) return;
        Entity entity = event.getEntity();
        for (PreviewSession session : SESSIONS.values()) {
            if (Math.abs(entity.getX() - session.origin.getX()) <= 24
                    && Math.abs(entity.getZ() - session.origin.getZ()) <= 24) {
                session.projectedEntities.add(entity.getUUID());
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            REPLAYS.remove(player.getUUID());
            release(player.server, player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) end(player);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        REPLAYS.clear();
        for (UUID owner : List.copyOf(SESSIONS.keySet())) release(event.getServer(), owner);
        WARNED.clear();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPreviewSoundAtPosition(PlayLevelSoundEvent.AtPosition event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == PREVIEW_LEVEL && event.getSound() != null) {
            forwardSound(level, event.getPosition(), event.getSound(), event.getSource(),
                    event.getNewVolume(), event.getNewPitch());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPreviewSoundAtEntity(PlayLevelSoundEvent.AtEntity event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == PREVIEW_LEVEL && event.getSound() != null) {
            forwardSound(level, event.getEntity().position(), event.getSound(), event.getSource(),
                    event.getNewVolume(), event.getNewPitch());
        }
    }

    public static void forwardParticles(ServerLevel level, ParticleOptions particle, boolean longDistance,
                                        double x, double y, double z, int count,
                                        double xOffset, double yOffset, double zOffset, double speed) {
        if (level.dimension() != PREVIEW_LEVEL || SESSIONS.isEmpty()) {
            return;
        }
        Vec3 serverPosition = new Vec3(x, y, z);
        for (PreviewSession session : List.copyOf(SESSIONS.values())) {
            if (!session.projectionReady || session.simulatedPlayer == null
                    || !sceneBounds(session.origin).contains(serverPosition)) {
                continue;
            }
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(session.playerId);
            if (player == null || player.connection == null) {
                continue;
            }
            Vec3 origin = Vec3.atLowerCornerOf(session.origin);
            Vec3 projected = serverPosition.subtract(origin);
            ParticleOptions projectedParticle = projectParticleOptions(level, particle, origin);
            if (projectedParticle == null) continue;
            ModNetwork.sendToPlayer(player, new ModNetwork.ProjectionParticle(projectedParticle, longDistance,
                    projected.x, projected.y, projected.z, count, (float) xOffset, (float) yOffset,
                    (float) zOffset, (float) speed));
        }
    }

    /**
     * Translates absolute positions stored inside Iron's particle options along with the particle origin.
     *
     * <p>References: Iron's Spellbooks 3.16.2 {@code ZapParticle}, {@code SoulfireRayParticle}, and
     * {@code TraceParticle} use absolute destinations; {@code TintedBubblePopParticle} looks up its cauldron by
     * absolute block position. Vanilla vibration particles can also contain a block position source. Leaving any
     * of these in the isolated server cell either queries the wrong virtual block or creates a multi-million-block
     * path. {@code SwirlingParticleOptions} is recursive, so its nested particle must follow the same rule.</p>
     */
    private static ParticleOptions projectParticleOptions(ServerLevel level, ParticleOptions particle, Vec3 origin) {
        if (particle instanceof ZapParticleOption zap) {
            return new ZapParticleOption(zap.getDestination().subtract(origin));
        }
        if (particle instanceof TraceParticleOptions trace) {
            Vector3f destination = new Vector3f(trace.destination)
                    .sub((float) origin.x, (float) origin.y, (float) origin.z);
            return new TraceParticleOptions(destination, new Vector3f(trace.color));
        }
        ParticleOptions optional = OptionalParticleOptions.project(particle, origin);
        if (optional != particle) {
            return optional;
        }
        if (particle instanceof VibrationParticleOption vibration
                && vibration.getDestination() instanceof BlockPositionSource blockSource) {
            return blockSource.getPosition(level)
                    .map(position -> new VibrationParticleOption(
                            new BlockPositionSource(BlockPos.containing(position.subtract(origin))),
                            vibration.getArrivalInTicks()))
                    .orElse(vibration);
        }
        if (particle instanceof SwirlingParticleOptions swirling) {
            ParticleOptions nested = projectParticleOptions(level, swirling.particleOptions(), origin);
            if (nested == null) return null;
            if (nested != swirling.particleOptions()) {
                return new SwirlingParticleOptions(nested, swirling.normal(), swirling.up(),
                        swirling.heightWidthSpeed(), swirling.deltaHeightWidthSpeed());
            }
        }
        return particle;
    }

    public static void forwardBlock(ServerLevel level, BlockPos position, BlockState state) {
        if (level.dimension() != PREVIEW_LEVEL || SESSIONS.isEmpty()) return;
        for (PreviewSession session : SESSIONS.values()) {
            if (!session.projectionReady) continue;
            BlockPos relative = position.subtract(session.origin);
            if (Math.abs(relative.getX()) > 24 || Math.abs(relative.getZ()) > 24
                    || relative.getY() < -8 || relative.getY() > 24) continue;
            session.changedBlocks.add(relative.immutable());
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(session.playerId);
            if (player != null && player.connection != null) {
                ModNetwork.sendToPlayer(player, new ModNetwork.ProjectionBlock(relative.asLong(), Block.getId(state)));
            }
        }
    }

    public static void forwardEntityEvent(ServerLevel level, Entity entity, byte eventId) {
        if (level.dimension() != PREVIEW_LEVEL || entity == null) {
            return;
        }
        for (PreviewSession session : List.copyOf(SESSIONS.values())) {
            if (!session.projectionReady || session.simulatedPlayer == null) {
                continue;
            }
            AABB bounds = sceneBounds(session.origin);
            if (!bounds.contains(entity.position())) {
                continue;
            }
            Integer projectedId = session.projectionIds.get(entity.getUUID());
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(session.playerId);
            if (projectedId != null && player != null && player.connection != null) {
                ModNetwork.sendToPlayer(player, new ModNetwork.ProjectionEntityEvent(projectedId, eventId));
            }
        }
    }

    private static void forwardSound(ServerLevel level, Vec3 position, Holder<SoundEvent> sound,
                                     SoundSource source, float volume, float pitch) {
        forProjection(level, position, (player, projected) -> player.connection.send(
                new ClientboundSoundPacket(sound, source, projected.x, projected.y, projected.z,
                        volume, pitch, level.random.nextLong())));
    }

    private static void forProjection(ServerLevel level, Vec3 serverPosition,
                                      java.util.function.BiConsumer<ServerPlayer, Vec3> action) {
        if (level.dimension() != PREVIEW_LEVEL || SESSIONS.isEmpty()) {
            return;
        }
        for (PreviewSession session : List.copyOf(SESSIONS.values())) {
            if (!session.projectionReady || session.simulatedPlayer == null) {
                continue;
            }
            AABB bounds = sceneBounds(session.origin);
            if (!bounds.contains(serverPosition)) {
                continue;
            }
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(session.playerId);
            if (player != null && player.connection != null) {
                action.accept(player, session.projectionOrigin.add(serverPosition.subtract(
                        session.origin.getX(), session.origin.getY(), session.origin.getZ())));
            }
        }
    }

    private static void tickSession(MinecraftServer server, ServerPlayer player, PreviewSession session) {
        if (session.restartAt >= 0) {
            if (server.getTickCount() >= session.restartAt) replay(player);
            return;
        }
        if (session.pausedAt >= 0) {
            if (server.getTickCount() - session.pausedAt >= MAX_PAUSE_TICKS) {
                release(server, session.playerId);
                ModNetwork.sendToPlayer(player, new ModNetwork.PreviewStatus(
                        net.minecraft.network.chat.Component.translatable("gui.iss_ponder.paused"), true));
            }
            return;
        }
        if (session.simulatedPlayer == null || !session.simulatedPlayer.isAlive()) {
            end(player);
            return;
        }

        LivingEntity primaryTarget = session.primaryTarget();
        if (primaryTarget != null && primaryTarget.isAlive()) {
            faceTarget(session.simulatedPlayer, primaryTarget);
        }

        int now = server.getTickCount();
        if (session.phase != CastPhase.COMPLETE && now >= session.startAt) {
            if (session.phase == CastPhase.READY && session.completedCasts == 0
                    && primaryTarget != null && primaryTarget.isAlive()
                    && (primaryTarget.tickCount == 0 || session.simulatedPlayer.serverLevel().getEntity(primaryTarget.getUUID()) == null)) {
                if (now - session.startAt < MAX_TARGET_WAIT_TICKS) return;
                throw new IllegalStateException("Preview target did not enter the active entity index");
            }
            tickSpell(session, server);
        }
        if (!session.failed) syncProjection(player, session, false);
        if (session.phase == CastPhase.COMPLETE && (session.failed || now >= session.releaseAt)) {
            var status = session.failed ? net.minecraft.network.chat.Component.translatable("gui.iss_ponder.cast_failed")
                    : effectStatus("gui.iss_ponder.complete", session, primaryTarget);
            release(server, session.playerId);
            ModNetwork.sendToPlayer(player, new ModNetwork.PreviewStatus(status, !session.failed));
        }
    }

    private static net.minecraft.network.chat.Component effectStatus(String key, PreviewSession session, LivingEntity target) {
        var status = net.minecraft.network.chat.Component.translatable(key);
        float health = session.simulatedPlayer.getHealth();
        if (Math.round(health) > Math.round(session.startingHealth)) {
            status.append(" · ♥ " + Math.round(session.startingHealth) + " → " + Math.round(health));
        }
        if (target != null) {
            for (var effect : target.getActiveEffects()) {
                if (effect.showIcon()) {
                    status.append(" · ").append(target.getType().getDescription()).append(": ")
                            .append(net.minecraft.network.chat.Component.translatable(effect.getDescriptionId()));
                    break;
                }
            }
        }
        return status;
    }

    private static void tickSpell(PreviewSession session, MinecraftServer server) {
        ServerPlayer caster = session.simulatedPlayer;
        MagicData magicData = MagicData.getPlayerMagicData(caster);
        int now = server.getTickCount();
        if (now - session.startAt >= MAX_CAST_TICKS) {
            if (magicData.isCasting()) {
                Utils.serverSideCancelCast(caster);
                ModNetwork.sendToPlayer(findRealPlayer(server, session),
                        new ModNetwork.ProjectionCastFinished(session.spell.getSpellId(), true));
            }
            failPreview(session, magicData);
            return;
        }

        if (session.phase == CastPhase.READY) {
            beginCast(server, session, magicData);
        } else if (session.phase == CastPhase.CASTING) {
            tickActiveCast(server, session, magicData);
        } else if (session.phase == CastPhase.FOLLOW_UP) {
            tickSimulatedPlayer(server, session, magicData);
            if (session.phase == CastPhase.COMPLETE) {
                return;
            }
            SpellPreviewContext context = context(session, now);
            try {
                SpellPreviewAdapter.Action action = session.adapter.tickAfterCast(context);
                if (action == SpellPreviewAdapter.Action.RECAST) {
                    ISSPonderMod.LOGGER.debug("Recasting spell preview {} after cast {}", session.spell.getSpellId(),
                            session.completedCasts);
                    session.adapter.beforeRecast(context);
                    session.phase = CastPhase.READY;
                    beginCast(server, session, magicData);
                } else if (action == SpellPreviewAdapter.Action.COMPLETE) {
                    completePreview(server, session);
                }
            } catch (RuntimeException | LinkageError exception) {
                warnOnce(session.spell.getSpellResource(), exception);
                failPreview(session, magicData);
            }
        }
    }

    private static void beginCast(MinecraftServer server, PreviewSession session, MagicData magicData) {
        magicData.resetCastingState();
        // MagicData#setMana clamps to MAX_MANA; setting mana alone leaves a new FakePlayer at 100.
        // Book-only validation consumes mana, unlike the normal COMMAND preview path.
        var maximumMana = session.simulatedPlayer.getAttribute(
                io.redspace.ironsspellbooks.api.registry.AttributeRegistry.MAX_MANA);
        if (maximumMana != null) maximumMana.setBaseValue(1_000_000);
        magicData.setMana(1_000_000);
        magicData.getSyncedData().learnSpell(session.spell, false);
        // Reference: AbstractSpell#attemptInitiateCast can call castSpell immediately for INSTANT casts.
        // Mirror ClientSpellCastHelper's start-before-cast ordering on the projected client.
        ModNetwork.sendToPlayer(findRealPlayer(server, session),
                new ModNetwork.ProjectionCastStarted(session.spell.getSpellId(), session.spellLevel));
        boolean started;
        try {
            session.adapter.beforeCast(context(session, server.getTickCount()));
            CastSource source = session.adapter.castSource();
            started = !(session.adapter instanceof SafePreviewAdapter guarded && guarded.failed())
                    && session.spell.attemptInitiateCast(net.minecraft.world.item.ItemStack.EMPTY,
                        session.spellLevel, session.simulatedPlayer.level(), session.simulatedPlayer, source, false, "iss_ponder");
        } catch (RuntimeException | LinkageError exception) {
            warnOnce(session.spell.getSpellResource(), exception);
            started = false;
        }
        if (!started) {
            ModNetwork.sendToPlayer(findRealPlayer(server, session),
                    new ModNetwork.ProjectionCastFinished(session.spell.getSpellId(), true));
            failPreview(session, magicData);
            return;
        }
        session.phase = CastPhase.CASTING;
        if (session.spell.getCastType() != CastType.INSTANT) {
            ModNetwork.sendToPlayer(findRealPlayer(server, session),
                    new ModNetwork.ProjectionCastProgress(magicData.getCastCompletionPercent()));
        }
        ModNetwork.sendToPlayer(findRealPlayer(server, session), new ModNetwork.PreviewStatus(
                net.minecraft.network.chat.Component.translatable("gui.iss_ponder.casting")));
    }

    private static void tickActiveCast(MinecraftServer server, PreviewSession session, MagicData magicData) {
        tickSimulatedPlayer(server, session, magicData);
        if (session.phase == CastPhase.COMPLETE) {
            return;
        }
        if (magicData.isCasting() && session.spell.getCastType() != CastType.INSTANT) {
            ModNetwork.sendToPlayer(findRealPlayer(server, session),
                    new ModNetwork.ProjectionCastProgress(magicData.getCastCompletionPercent()));
        }
        if (!magicData.isCasting()) {
            ModNetwork.sendToPlayer(findRealPlayer(server, session),
                    new ModNetwork.ProjectionCastFinished(session.spell.getSpellId(), false));
            session.completedCasts++;
            session.lastCastCompletedAt = server.getTickCount();
            session.phase = CastPhase.FOLLOW_UP;
            try {
                session.adapter.onCastCompleted(context(session, server.getTickCount()));
            } catch (RuntimeException | LinkageError exception) {
                warnOnce(session.spell.getSpellResource(), exception);
                failPreview(session, magicData);
                return;
            }
            ModNetwork.sendToPlayer(findRealPlayer(server, session), new ModNetwork.PreviewStatus(
                    effectStatus("gui.iss_ponder.follow_up", session, session.primaryTarget())));
        }
    }

    private static void tickSimulatedPlayer(MinecraftServer server, PreviewSession session, MagicData magicData) {
        try {
            // Reference: NeoForge FakePlayer#tick is intentionally empty. ServerPlayer#doTick reaches the normal
            // player lifecycle used by Iron's MagicManager/MagicData while the dummy connection absorbs packets.
            session.simulatedPlayer.doTick();
        } catch (RuntimeException | LinkageError exception) {
            warnOnce(session.spell.getSpellResource(), exception);
            failPreview(session, magicData);
        }
    }

    private static void failPreview(PreviewSession session, MagicData magicData) {
        magicData.resetCastingState();
        session.failed = true;
        session.phase = CastPhase.COMPLETE;
    }

    private static void completePreview(MinecraftServer server, PreviewSession session) {
        session.phase = CastPhase.COMPLETE;
        session.releaseAt = server.getTickCount() + (session.emerging ? 90 : EFFECT_TAIL_TICKS);
    }

    private static SpellPreviewContext context(PreviewSession session, int now) {
        int sinceLastCast = session.lastCastCompletedAt == 0 ? 0 : now - session.lastCastCompletedAt;
        return new SpellPreviewContext(session.simulatedPlayer.serverLevel(), session.simulatedPlayer, session.primaryTarget(),
                session.spell, session.spellLevel, session.completedCasts, sinceLastCast);
    }

    private static ServerPlayer findRealPlayer(MinecraftServer server, PreviewSession session) {
        return server.getPlayerList().getPlayer(session.playerId);
    }

    /**
     * Called after {@code AbstractSpell#castSpell}, the same point at which Iron's sends
     * {@code OnClientCastPacket}; this preserves additional {@code ICastData} for client effects.
     */
    public static void onSimulatedCast(AbstractSpell spell, Level level, int spellLevel,
                                       ServerPlayer caster, CastSource castSource) {
        if (level.dimension() != PREVIEW_LEVEL || SESSIONS.isEmpty()) return;
        for (PreviewSession session : List.copyOf(SESSIONS.values())) {
            if (session.simulatedPlayer != caster || !session.projectionReady) {
                continue;
            }
            ServerPlayer player = caster.server.getPlayerList().getPlayer(session.playerId);
            if (player == null) {
                continue;
            }
            ModNetwork.sendToPlayer(player, new ModNetwork.ProjectionCastEffect(spell.getSpellId(), spellLevel,
                    castSource, MagicData.getPlayerMagicData(caster).getAdditionalCastData()));
        }
    }

    public static void forwardPlayerVisualPacket(ServerPlayer fakePlayer, CustomPacketPayload packet) {
        // Tracking payloads are captured by the corresponding PacketDistributor hook and must not be replayed twice.
        if (fakePlayer.level().dimension() != PREVIEW_LEVEL || SESSIONS.isEmpty() || isTrackingVisualPacket(packet)) {
            return;
        }
        ModNetwork.ProjectionIronPacket projectedPacket = encodeVisualPacket(packet);
        if (projectedPacket == null) {
            return;
        }
        for (PreviewSession session : List.copyOf(SESSIONS.values())) {
            if (session.simulatedPlayer != fakePlayer || !session.projectionReady) {
                continue;
            }
            ServerPlayer player = fakePlayer.server.getPlayerList().getPlayer(session.playerId);
            if (player == null) {
                continue;
            }
            if (session.forwardedPacketTypes.add(projectedPacket.index())) {
                ISSPonderMod.LOGGER.debug("Forwarding Iron preview visual {} for {}", projectedPacket.index(),
                        session.spell.getSpellId());
            }
            ModNetwork.sendToPlayer(player, projectedPacket);
        }
    }

    public static void forwardTrackingVisualPacket(Entity trackedEntity, CustomPacketPayload message) {
        if (!(trackedEntity.level() instanceof ServerLevel level) || level.dimension() != PREVIEW_LEVEL) {
            return;
        }
        ModNetwork.ProjectionIronPacket projectedPacket = encodeVisualPacket(message);
        if (projectedPacket == null) {
            return;
        }
        forProjection(level, trackedEntity.position(), (player, ignored) ->
                ModNetwork.sendToPlayer(player, projectedPacket));
    }

    private static ModNetwork.ProjectionIronPacket encodeVisualPacket(CustomPacketPayload message) {
        int discriminator;
        java.util.function.Consumer<net.minecraft.network.FriendlyByteBuf> encoder;
        if (message instanceof TeleportParticlesPacket packet) {
            discriminator = 16;
            encoder = packet::write;
        } else if (message instanceof FrostStepParticlesPacket packet) {
            discriminator = 17;
            encoder = packet::write;
        } else if (message instanceof HealParticlesPacket packet) {
            discriminator = 21;
            encoder = packet::write;
        } else if (message instanceof BloodSiphonParticlesPacket packet) {
            discriminator = 22;
            encoder = packet::write;
        } else if (message instanceof RegenCloudParticlesPacket packet) {
            discriminator = 23;
            encoder = packet::write;
        } else if (message instanceof AbsorptionParticlesPacket packet) {
            discriminator = 26;
            encoder = packet::write;
        } else if (message instanceof FortifyAreaParticlesPacket packet) {
            discriminator = 27;
            encoder = packet::write;
        } else if (message instanceof OakskinParticlesPacket packet) {
            discriminator = 31;
            encoder = packet::write;
        } else if (message instanceof FieryExplosionParticlesPacket packet) {
            discriminator = 39;
            encoder = packet::write;
        } else if (message instanceof EntityEventPacket<?> packet) {
            discriminator = 40;
            encoder = packet::write;
        } else if (message instanceof GuidingBoltManagerStartTrackingPacket packet) {
            discriminator = 41;
            encoder = packet::write;
        } else if (message instanceof GuidingBoltManagerStopTrackingPacket packet) {
            discriminator = 42;
            encoder = packet::write;
        } else if (message instanceof ShockwaveParticlesPacket packet) {
            discriminator = 43;
            encoder = packet::write;
        } else {
            return null;
        }

        net.minecraft.network.FriendlyByteBuf buffer =
                new net.minecraft.network.FriendlyByteBuf(Unpooled.buffer());
        try {
            encoder.accept(buffer);
            byte[] payload = new byte[buffer.readableBytes()];
            buffer.readBytes(payload);
            return new ModNetwork.ProjectionIronPacket(discriminator, payload);
        } finally {
            buffer.release();
        }
    }

    /** Messages handled by the tracking hook must not also be replayed by the FakePlayer self-send hook. */
    private static boolean isTrackingVisualPacket(CustomPacketPayload message) {
        return message instanceof FieryExplosionParticlesPacket
                || message instanceof EntityEventPacket<?>
                || message instanceof GuidingBoltManagerStartTrackingPacket
                || message instanceof GuidingBoltManagerStopTrackingPacket;
    }

    private static void createSimulatedPlayer(ServerPlayer realPlayer, ServerLevel level, PreviewSession session) {
        GameProfile profile = new GameProfile(UUID.nameUUIDFromBytes(
                ("iss_ponder:" + realPlayer.getUUID()).getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                "Spell Preview");
        BlockPos origin = session.origin;
        FakePlayer fake = new FakePlayer(level, profile) {
            @Override
            public void teleportTo(double x, double y, double z) {
                if (Math.abs(x - origin.getX()) <= 24 && Math.abs(z - origin.getZ()) <= 24
                        && y >= FLOOR_Y - 8 && y <= FLOOR_Y + 24) {
                    moveTo(x, y, z, getYRot(), getXRot());
                }
            }
        };
        initializeFakeConnection(fake);
        fake.moveTo(session.origin.getX() + 0.5, FLOOR_Y + 1.0, session.origin.getZ() - 2.0, 0, 0);
        fake.setNoGravity(true);
        fake.setInvulnerable(true);
        // ServerPlayerGameMode#setGameModeForPlayer broadcasts a player-info update. Fake players are not in the
        // real client's tab list, so that update only produces "unknown player" warnings; command casts do not
        // require creative mode, and the explicit abilities below are sufficient for the stationary simulation.
        fake.getAbilities().mayfly = true;
        fake.getAbilities().flying = true;
        session.simulatedPlayer = fake;
        level.addFreshEntity(fake);
    }

    private static void initializeFakeConnection(FakePlayer fakePlayer) {
        Connection connection = fakePlayer.connection.getConnection();
        if (connection.channel() != null) {
            return;
        }
        synchronized (FAKE_CONNECTION_LOCK) {
            if (connection.channel() != null) {
                return;
            }
            // Reference: NeoForge 21.1.234 FakePlayer$FakeConnection is shared by every FakePlayer but never
            // receives channelActive, leaving Connection#channel null. Optional-payload checks in mods such as
            // AppleSkin and Music And Melody call ICommonPacketListener#hasChannel during player ticks and crash
            // before FakePlayerNetHandler can discard the packet. An active embedded channel supplies the normal
            // channel attributes while keeping all traffic local and preserving the upstream no-op listener.
            EmbeddedChannel fakeConnectionChannel = new EmbeddedChannel(connection);
            if (connection.channel() == null) {
                fakeConnectionChannel.close();
                throw new IllegalStateException("Could not initialize the spell preview FakePlayer connection");
            }
            ChannelAttributes.setConnectionType(connection, ConnectionType.OTHER);
            ChannelAttributes.setPayloadSetup(connection, NetworkPayloadSetup.empty());
        }
    }

    private static void rebuildScene(ServerLevel level, PreviewSession session) {
        BlockPos origin = session.origin;
        // Remove the wider floor used by earlier preview layouts from persisted preview dimensions.
        for (int x = -9; x <= 9; x++) {
            for (int z = -8; z <= 11; z++) {
                if (Math.abs(x) > PreviewArena.HALF_WIDTH || Math.abs(z) > PreviewArena.HALF_DEPTH) {
                    level.setBlockAndUpdate(origin.offset(x, 0, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (int x = -PreviewArena.HALF_WIDTH; x <= PreviewArena.HALF_WIDTH; x++) {
            for (int z = -PreviewArena.HALF_DEPTH; z <= PreviewArena.HALF_DEPTH; z++) {
                BlockPos floor = origin.offset(x, 0, z);
                level.setBlockAndUpdate(floor, PreviewArena.floor(x, z));
                for (int y = 1; y <= 8; y++) {
                    level.setBlockAndUpdate(floor.above(y), Blocks.AIR.defaultBlockState());
                }
            }
        }

        spawnTarget(level, session, 0.5, session.adapter.primaryTargetType());
        if (session.adapter.needsSecondaryTargets()) {
            spawnTarget(level, session, -1.5, EntityType.ZOMBIE);
            spawnTarget(level, session, 2.5, EntityType.ZOMBIE);
        }
        SpellPreviewContext context = context(session, session.simulatedPlayer.server.getTickCount());
        try {
            installInitialBlocks(level, session, session.adapter.initialBlocks(context));
        } catch (RuntimeException exception) {
            ISSPonderMod.LOGGER.error("Spell preview initial blocks failed for {}", session.spell.getSpellId(), exception);
        }
        try {
            session.adapter.onSceneReady(context);
        } catch (RuntimeException exception) {
            ISSPonderMod.LOGGER.error("Spell preview scene hook failed for {}", session.spell.getSpellId(), exception);
        }
    }

    private static void spawnTarget(ServerLevel level, PreviewSession session, double relativeX,
                                    EntityType<? extends LivingEntity> targetType) {
        BlockPos origin = session.origin;
        LivingEntity target = targetType.create(level);
        if (target == null) {
            target = new Zombie(level);
        }
        target.moveTo(origin.getX() + relativeX, origin.getY() + 1.0,
                origin.getZ() + 3.0, 180, 0);
        if (target instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setPersistenceRequired();
        }
        target.addTag(PreviewArena.TARGET_TAG);
        var maximumHealth = target.getAttribute(Attributes.MAX_HEALTH);
        if (maximumHealth != null) {
            maximumHealth.setBaseValue(1_024.0);
        }
        target.setHealth(target.getMaxHealth());
        faceTowards(target, session.simulatedPlayer);
        if (!level.addFreshEntity(target)) throw new IllegalStateException("Could not add preview target");
        session.targets.add(target);
    }

    private static void installInitialBlocks(ServerLevel level, PreviewSession session,
                                             Map<BlockPos, BlockState> initialBlocks) {
        AABB bounds = sceneBounds(session.origin);
        for (Map.Entry<BlockPos, BlockState> entry : initialBlocks.entrySet()) {
            BlockPos relative = entry.getKey();
            BlockState state = entry.getValue();
            if (relative == null || state == null) {
                continue;
            }
            BlockPos serverPosition = session.origin.offset(relative);
            if (!bounds.contains(Vec3.atCenterOf(serverPosition))) {
                ISSPonderMod.LOGGER.warn("Ignored out-of-bounds initial preview block {} for {}",
                        relative, session.spell.getSpellId());
                continue;
            }
            BlockPos immutableRelative = relative.immutable();
            session.initialBlocks.put(immutableRelative, state);
            level.setBlockAndUpdate(serverPosition, state);
        }
    }

    private static AABB sceneBounds(BlockPos origin) {
        return new AABB(Vec3.atLowerCornerOf(origin.offset(-24, -8, -24)),
                Vec3.atLowerCornerOf(origin.offset(25, 24, 25)));
    }

    private static void discardEntity(PreviewSession session, Entity entity) {
        try {
            entity.discard();
        } catch (RuntimeException | LinkageError failure) {
            warnOnce(session.spell.getSpellResource(), failure);
        }
    }

    private static void discardScene(ServerLevel level, PreviewSession session) {
        if (level == null) {
            return;
        }
        if (session.simulatedPlayer != null) {
            try {
                session.adapter.onSessionClosed(context(session, session.simulatedPlayer.server.getTickCount()));
            } catch (RuntimeException | LinkageError exception) {
                warnOnce(session.spell.getSpellResource(), exception);
            }
        }
        FakePlayer simulatedPlayer = session.simulatedPlayer;
        if (simulatedPlayer != null) {
            // ServerLevel player entities are registered through a specialized path and can be absent from a
            // generic entity query before their first normal tick. Always dispose the session-owned reference.
            discardEntity(session, simulatedPlayer);
        }
        session.changedBlocks.addAll(session.initialBlocks.keySet());
        for (BlockPos relative : session.changedBlocks) {
            try {
                boolean floor = relative.getY() == 0 && Math.abs(relative.getX()) <= PreviewArena.HALF_WIDTH
                        && Math.abs(relative.getZ()) <= PreviewArena.HALF_DEPTH;
                level.setBlockAndUpdate(session.origin.offset(relative), floor
                        ? PreviewArena.floor(relative.getX(), relative.getZ()) : Blocks.AIR.defaultBlockState());
            } catch (RuntimeException | LinkageError failure) {
                warnOnce(session.spell.getSpellResource(), failure);
            }
        }
        session.initialBlocks.clear();
        for (LivingEntity target : session.targets) {
            if (!target.isRemoved()) discardEntity(session, target);
        }
        session.targets.clear();
        AABB bounds = sceneBounds(session.origin);
        for (UUID id : session.projectedEntities) {
            Entity entity = level.getEntity(id);
            if (entity != null && !(entity instanceof ServerPlayer)) discardEntity(session, entity);
        }
        for (Entity entity : level.getEntities((Entity) null, bounds, entity -> !(entity instanceof ServerPlayer))) {
            discardEntity(session, entity);
        }
        session.simulatedPlayer = null;
    }

    private static void faceTarget(ServerPlayer player, LivingEntity target) {
        faceTowards(player, target);
    }

    private static void faceTowards(LivingEntity entity, Entity target) {
        Vec3 delta = target.getEyePosition().subtract(entity.getEyePosition());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float yaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        entity.setYRot(yaw);
        entity.setXRot(pitch);
        entity.setYHeadRot(yaw);
        entity.yBodyRot = yaw;
    }

    private static void syncProjection(ServerPlayer player, PreviewSession session, boolean forceSpawn) {
        if (player.connection == null || session.simulatedPlayer == null) {
            return;
        }
        ServerLevel level = session.simulatedPlayer.serverLevel();
        AABB bounds = sceneBounds(session.origin);
        Vec3 projectionOrigin = Vec3.atLowerCornerOf(session.origin);
        if (forceSpawn) {
            session.initialBlocks.forEach((position, state) -> ModNetwork.sendToPlayer(player,
                    new ModNetwork.ProjectionBlock(position.asLong(), Block.getId(state))));
        }
        List<Entity> entities = new ArrayList<>();
        // ServerLevel manages players separately from ordinary entities. A newly added FakePlayer may not be
        // returned by getEntities until doTick() runs, but cast-start packets are sent before that first tick.
        // Project the session-owned caster explicitly and first so client animation events cannot overtake it.
        if (session.simulatedPlayer.isAlive() && bounds.contains(session.simulatedPlayer.position())) {
            entities.add(session.simulatedPlayer);
        }
        for (Entity entity : level.getEntities((Entity) null, bounds,
                entity -> entity != null && entity != session.simulatedPlayer
                        && (entity.isAlive() || entity.getTags().contains(PreviewArena.TARGET_TAG)))) {
            entities.add(entity);
        }
        if (session.phase == CastPhase.READY && session.completedCasts == 0) {
            for (LivingEntity target : session.targets) {
                if (target.isAlive() && bounds.contains(target.position()) && !entities.contains(target)) entities.add(target);
            }
        }
        Set<UUID> current = new HashSet<>();
        for (Entity entity : entities) {
            current.add(entity.getUUID());
            session.projectedEntities.add(entity.getUUID());
            if (entity.getPose() == net.minecraft.world.entity.Pose.EMERGING) {
                session.emerging = true;
            }
            // Keep the server entity id. PonderLevel is isolated, and projectile NBT
            // references owners/targets by this id.
            int id = session.projectionIds.computeIfAbsent(entity.getUUID(), ignored -> entity.getId());
            Vec3 position = entity.position().subtract(projectionOrigin);
            String typeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
            String name = entity instanceof ServerPlayer serverPlayer ? serverPlayer.getGameProfile().getName() : "";
            float health = entity instanceof LivingEntity living ? living.getHealth() : -1.0F;
            int hurtTime = entity instanceof LivingEntity living ? living.hurtTime : 0;
            boolean swinging = entity instanceof LivingEntity living && living.swinging;
            CompoundTag data = null;
            byte[] spawnData = new byte[0];
            if (session.sentEntityData.add(entity.getUUID())) {
                try {
                    data = entity.saveWithoutId(new CompoundTag());
                    ListTag pos = new ListTag();
                    pos.add(DoubleTag.valueOf(position.x));
                    pos.add(DoubleTag.valueOf(position.y));
                    pos.add(DoubleTag.valueOf(position.z));
                    data.put("Pos", pos);
                } catch (RuntimeException exception) {
                    ISSPonderMod.LOGGER.debug("Could not serialize preview entity {}", typeId, exception);
                }
                if (entity instanceof IEntityWithComplexSpawn additionalSpawnData) {
                    // Reference: NeoForge AdvancedAddEntityPayload appends this mod-defined payload. It remains
                    // separate from NBT and is required by effects such as RayOfFrostVisualEntity#distance.
                    RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(
                            Unpooled.buffer(), level.registryAccess());
                    try {
                        writeProjectedSpawnData(entity, additionalSpawnData, buffer,
                                projectionOrigin);
                        spawnData = new byte[buffer.readableBytes()];
                        buffer.readBytes(spawnData);
                    } catch (RuntimeException exception) {
                        ISSPonderMod.LOGGER.debug("Could not serialize preview spawn data for {}", typeId, exception);
                    } finally {
                        buffer.release();
                    }
                }
            }
            ModNetwork.sendToPlayer(player, new ModNetwork.ProjectionEntity(id, false, entity.getUUID(), typeId, name,
                    position.x, position.y, position.z, entity.getYRot(), entity.getXRot(), health,
                    hurtTime, swinging, data, spawnData,
                    projectSyncedEntityData(entity, projectionOrigin)));
        }
        for (Map.Entry<UUID, Integer> entry : new ArrayList<>(session.projectionIds.entrySet())) {
            if (!current.contains(entry.getKey())) {
                ModNetwork.sendToPlayer(player, new ModNetwork.ProjectionEntity(entry.getValue(), true,
                        entry.getKey(), "minecraft:zombie", "", 0, 0, 0, 0, 0, 0,
                        0, false, null, new byte[0], java.util.List.of()));
                session.projectionIds.remove(entry.getKey());
                session.sentEntityData.remove(entry.getKey());
            }
        }
    }

    private static BlockPos cellOrigin(UUID uuid) {
        int xCell = (int) (Math.floorMod(uuid.getMostSignificantBits(), 300_000L) - 150_000L);
        int zCell = (int) (Math.floorMod(uuid.getLeastSignificantBits(), 300_000L) - 150_000L);
        return new BlockPos(xCell * 128, FLOOR_Y, zCell * 128);
    }

    /** Translates the one reviewed Iron entity data vector that represents an absolute world position. */
    private static List<SynchedEntityData.DataValue<?>> projectSyncedEntityData(Entity entity, Vec3 origin) {
        List<SynchedEntityData.DataValue<?>> values = java.util.Objects.requireNonNullElseGet(
                entity.getEntityData().getNonDefaultValues(), List::of);
        if (!(entity instanceof DeadKingSoulEntity)) {
            return values;
        }
        return values.stream().map(value -> {
            if (value.serializer() == EntityDataSerializers.VECTOR3 && value.value() instanceof Vector3f position) {
                Vector3f projected = new Vector3f(position)
                        .sub((float) origin.x, (float) origin.y, (float) origin.z);
                return new SynchedEntityData.DataValue<>(value.id(), EntityDataSerializers.VECTOR3, projected);
            }
            return value;
        }).toList();
    }

    /**
     * Applies the origin translation to absolute positions embedded in Iron's additional spawn payloads.
     * Reference: Iron's 3.16.2 {@code WallOfFireEntity#writeSpawnData} writes absolute anchors as floats, while
     * {@code FieryDaggerEntity#writeSpawnData} writes its absolute owner tracking point as doubles.
     */
    private static void writeProjectedSpawnData(Entity entity, IEntityWithComplexSpawn spawnData,
                                                RegistryFriendlyByteBuf buffer, Vec3 origin) {
        Vec3 daggerOwnerTrack = null;
        List<Vec3> wallAnchors = null;
        try {
            if (entity instanceof FieryDaggerEntity dagger && dagger.ownerTrack != null) {
                daggerOwnerTrack = dagger.ownerTrack;
                dagger.ownerTrack = daggerOwnerTrack.subtract(origin);
            }
            if (entity instanceof WallOfFireEntity) {
                WallOfFireEntityAccessor wall = (WallOfFireEntityAccessor) entity;
                wallAnchors = wall.issPonder$getAnchorPoints();
                if (wallAnchors != null) {
                    wall.issPonder$setAnchorPoints(wallAnchors.stream()
                            .map(position -> position.subtract(origin))
                            .toList());
                }
            }
            spawnData.writeSpawnData(buffer);
        } finally {
            if (daggerOwnerTrack != null) {
                ((FieryDaggerEntity) entity).ownerTrack = daggerOwnerTrack;
            }
            if (wallAnchors != null) {
                ((WallOfFireEntityAccessor) entity).issPonder$setAnchorPoints(wallAnchors);
            }
        }
    }

    private record Replay(ResourceLocation spellId, int level, int lastReplayAt) {
    }

    private static final class PreviewSession {
        private final UUID playerId;
        private final AbstractSpell spell;
        private final int spellLevel;
        private final BlockPos origin;
        private final Vec3 projectionOrigin;
        private final Set<UUID> projectedEntities = new HashSet<>();
        private final SpellPreviewAdapter adapter;
        private final Map<UUID, Integer> projectionIds = new HashMap<>();
        private final Set<UUID> sentEntityData = new HashSet<>();
        private final List<LivingEntity> targets = new ArrayList<>(3);
        private FakePlayer simulatedPlayer;
        private float startingHealth;
        private int pausedAt = -1;
        private int restartAt = -1;
        private int startAt;
        private int releaseAt;
        private boolean emerging;
        private boolean failed;
        private final Set<Integer> forwardedPacketTypes = new HashSet<>();
        private final Set<BlockPos> changedBlocks = new HashSet<>();
        private final Map<BlockPos, BlockState> initialBlocks = new HashMap<>();
        private int lastCastCompletedAt;
        private int completedCasts;
        private CastPhase phase = CastPhase.READY;
        private boolean projectionReady;

        private LivingEntity primaryTarget() {
            return targets.isEmpty() || targets.get(0).isRemoved() ? null : targets.get(0);
        }

        private PreviewSession(UUID playerId, AbstractSpell spell, int spellLevel, BlockPos origin,
                               Vec3 projectionOrigin, SpellPreviewAdapter adapter) {
            this.playerId = playerId;
            this.spell = spell;
            this.spellLevel = spellLevel;
            this.origin = origin;
            this.projectionOrigin = projectionOrigin;
            this.adapter = adapter;
        }
    }

    private enum CastPhase {
        READY,
        CASTING,
        FOLLOW_UP,
        COMPLETE
    }
}
