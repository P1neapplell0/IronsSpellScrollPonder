package com.p1nero.iss_ponder.dev;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.p1nero.iss_ponder.ISSPonderMod;
import com.p1nero.iss_ponder.PreviewArena;
import com.p1nero.iss_ponder.api.AdapterFailures;
import com.p1nero.iss_ponder.api.SpellPreviewAdapters;
import com.p1nero.iss_ponder.server.PreviewSessionManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;
import com.p1nero.iss_ponder.client.ClientPreviewController;
import com.p1nero.iss_ponder.client.PreviewProjection;
import com.p1nero.iss_ponder.client.SpellPreviewScreen;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Development-only real-client smoke runner; excluded from every distributable JAR. Not a visual oracle. */
@EventBusSubscriber(modid = ISSPonderMod.MOD_ID, value = Dist.CLIENT)
public final class CompatPreviewSmoke {
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<Map<String, Object>> RESULTS = new ArrayList<>();
    private static List<Case> cases;
    private static int tick;
    private static int nextAt;
    private static int index;
    private static int startedAt;
    private static int peakEntities;
    private static final boolean DAMAGE = Boolean.getBoolean("issponder.dev.damageProbe");
    private static final boolean AUDIT = Boolean.getBoolean("issponder.dev.effectAudit");
    private static final boolean CONTROL = AUDIT && Boolean.getBoolean("issponder.dev.defaultOnly");
    private static final Map<String, Float> HEALTH = new LinkedHashMap<>();
    private static final java.util.Set<String> EFFECTS = new java.util.TreeSet<>();
    private static float damage;
    private static int hits;
    private static int completedAt;
    private static volatile String adapter;
    private static int switches;
    private static String scene;
    private static float fireballDamage;
    private static boolean createdWorld;
    private static boolean finished;
    private static volatile Case current;
    private static String fixtureIdentity;
    private static final String RUN_ID = Long.toString(System.currentTimeMillis());

    private static final boolean VISUAL = Boolean.getBoolean("issponder.dev.visual");
    private static int firstEffect;
    private static final boolean PERF = Boolean.getBoolean("issponder.dev.perf");
    private static final List<Long> frames = new ArrayList<>();
    private static final List<Long> ticks = java.util.Collections.synchronizedList(new ArrayList<>());
    private static long lastFrame;
    private static long beforeTick;
    private static int begin;

    @SubscribeEvent
    public static void frame(net.neoforged.neoforge.client.event.RenderFrameEvent.Post event) {
        if (!PERF ) return;
        long now = System.nanoTime();
        if (lastFrame != 0) frames.add(now - lastFrame);
        lastFrame = now;
    }

    @SubscribeEvent
    public static void before(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre event) {
        if (PERF ) beforeTick = System.nanoTime();
    }

    @SubscribeEvent
    public static void after(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (PERF  && beforeTick != 0) ticks.add(System.nanoTime() - beforeTick);
    }

    private static String timing(List<Long> times) {
        synchronized (times) {
            times.sort(Long::compareTo);
            int count = times.size();
            String stats = count == 0 ? "-" : count + "/" + times.get(count/2)/1000000.0 + "/" + times.get(count*95/100)/1000000.0;
            times.clear();
            return stats;
        }
    }

    private static void measure(Minecraft minecraft, String phase) throws Exception {
        var runtime = Runtime.getRuntime();
        var cache = net.createmod.catnip.render.SuperByteBufferCache.getInstance();
        var buckets = (Map<?, ?>) field(cache.getClass(), "caches").get(cache);
        var sections = (com.google.common.cache.Cache<?, ?>) buckets.get(net.createmod.ponder.foundation.element.WorldSectionElementImpl.PONDER_WORLD_SECTION);
        var projection = (Map<?, ?>) field(PreviewProjection.class, "ENTITIES").get(null);
        String metrics = "PERF " + phase + " heap=" + (runtime.totalMemory()-runtime.freeMemory())/1048576
                + " frames=" + timing(frames) + " ticks=" + timing(ticks) + " active=" + PreviewProjection.isActive()
                + " projected=" + projection.size() + " buffers=" + (sections == null ? -1 : sections.size()) + " status=" + statusKey();
        var server = minecraft.getSingleplayerServer();
        server.execute(() -> {
            try {
                var sessions = (Map<?, ?>) field(PreviewSessionManager.class, "SESSIONS").get(null);
                var level = server.getLevel(PreviewSessionManager.PREVIEW_LEVEL);
                int simulated = 0;
                int projected = 0;
                for (var session : sessions.values()) {
                    if (field(session.getClass(), "simulatedPlayer").get(session) != null) simulated++;
                    projected += ((Map<?, ?>)field(session.getClass(), "projectionIds").get(session)).size();
                }
                int entities = 0;
                for (var entity : level.getAllEntities()) entities++;
                int ticketed = -1;
                try {
                    var source = level.getChunkSource();
                    var manager = field(source.getClass(), "distanceManager").get(source);
                    ticketed = ((Map<?, ?>) field(net.minecraft.server.level.DistanceManager.class, "tickets").get(manager)).size();
                } catch (ReflectiveOperationException ignored) {}
                int replays = ((Map<?, ?>) field(PreviewSessionManager.class, "REPLAYS").get(null)).size();
                log(metrics + " replays=" + replays + " sessions=" + sessions.size() + " simulated=" + simulated + " ids=" + projected
                        + " entities=" + entities + " players=" + level.players().size() + " chunks=" + level.getChunkSource().getLoadedChunksCount()
                        + " forced=" + level.getForcedChunks().size() + " ticketed=" + ticketed);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException(exception);
            }
        });
    }

    private static float heldProgress;
    private static int heldTick;
    private static int roundsPlayed;
    private static boolean lastComplete;

    private static void playback(Minecraft minecraft, int elapsed) throws Exception {
        if (elapsed > 770) throw new IllegalStateException("Playback timeout");
        if (elapsed == 679 || elapsed == 746) {
            if (PreviewProjection.isActive() || minecraft.screen instanceof SpellPreviewScreen) {
                throw new IllegalStateException("Projection not released");
            }
            measure(minecraft, "closed" + elapsed);
            if (elapsed == 679) ClientPreviewController.request(current.spell(), current.level());
            else complete(minecraft, "RENDERED_COMPLETE");
            return;
        }
        if (!(minecraft.screen instanceof SpellPreviewScreen screen)) return;
        var button = (net.createmod.ponder.foundation.ui.PonderButton) field(SpellPreviewScreen.class, "playbackButton").get(screen);
        var mode = field(SpellPreviewScreen.class, "playback").get(screen).toString();
        int clock = field(PreviewProjection.class, "sceneTicks").getInt(null);
        boolean done = field(SpellPreviewScreen.class, "previewComplete").getBoolean(screen);
        peakEntities = Math.max(peakEntities, ((Map<?, ?>) field(PreviewProjection.class, "ENTITIES").get(null)).size());
        if (done && !lastComplete) {
            if (mode.equals("LOOP")) roundsPlayed++;
            log("PLAYBACK completed t=" + elapsed + " mode=" + mode + " rounds=" + roundsPlayed
                    + " damage=" + PreviewProjection.observedDamage());
        }
        lastComplete = done;
        if (elapsed == 20) {
            field(minecraft.mouseHandler.getClass(), "xpos").setDouble(minecraft.mouseHandler,
                    (button.getX() + 10.0) * minecraft.getWindow().getScreenWidth() / screen.width);
            field(minecraft.mouseHandler.getClass(), "ypos").setDouble(minecraft.mouseHandler,
                    (button.getY() + 10.0) * minecraft.getWindow().getScreenHeight() / screen.height);
        }
        if (elapsed == 48 || elapsed == 130 || elapsed == 400 || elapsed == 410 || elapsed == 453
                || elapsed == 472 || elapsed == 547 || elapsed == 620 || elapsed == 701) {
            log("PLAYBACK t=" + elapsed + " mode=" + mode + " clock=" + clock + " progress="
                    + PreviewProjection.castProgress() + " world=" + minecraft.level.getGameTime());
            screenshot(minecraft, elapsed);
        }
        if (elapsed == 48 || elapsed == 530 || elapsed == 701) {
            if (!mode.equals("ONCE") || done || screen.isPauseScreen()) throw new IllegalStateException("Expected single play");
        }
        if (elapsed == 130 || elapsed == 620) {
            if (!mode.equals("STOPPED") || !done || PreviewProjection.observedDamage() <= 0) {
                throw new IllegalStateException("Did not stop naturally");
            }
            measure(minecraft, "natural" + elapsed);
        }
        if (elapsed == 132 || elapsed == 400 || elapsed == 622) {
            if (!screen.mouseClicked(button.getX() + 10, button.getY() + 10, 0)) throw new IllegalStateException("Missed button");
        }
        if (elapsed == 400) {
            heldProgress = PreviewProjection.castProgress();
            heldTick = clock;
            if (!mode.equals("LOOP") || roundsPlayed < 2 || heldProgress <= 0 || heldProgress >= 1) {
                throw new IllegalStateException("Expected charging after two loops: " + roundsPlayed + " / " + heldProgress);
            }
        }
        if (elapsed > 400 && elapsed <= 455) {
            if (!mode.equals("PAUSED") || clock != heldTick || heldProgress != PreviewProjection.castProgress()
                    || PreviewProjection.observedDamage() != 0) throw new IllegalStateException("Projection advanced");
            if (elapsed == 410 || elapsed == 453) {
                var server = minecraft.getSingleplayerServer();
                server.execute(() -> {
                    for (var entity : server.getLevel(PreviewSessionManager.PREVIEW_LEVEL).getAllEntities()) {
                        log("PAUSE server=" + server.getTickCount() + " entity=" + entity.getId() + " age=" + entity.tickCount
                                + " paused=" + PreviewSessionManager.isPausedEntity(entity)
                                + (entity instanceof net.minecraft.server.level.ServerPlayer caster
                                ? " remaining=" + io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(caster).getCastDurationRemaining() : ""));
                    }
                });
            }
            if (elapsed == 455) screen.keyPressed(GLFW.GLFW_KEY_P, 0, 0);
        }
        if (elapsed == 472 && PreviewProjection.castProgress() <= heldProgress) {
            throw new IllegalStateException("Server charge advanced during pause or did not resume");
        }
        if (elapsed == 490) {
            if (!mode.equals("LOOP") || PreviewProjection.observedDamage() <= 0) throw new IllegalStateException("Resume failed");
            screen.mouseClicked(36, 36, 0);
        }
        if (elapsed == 502) for (char character : "冰霜射线".toCharArray()) screen.charTyped(character, 0);
        if (elapsed == 507) screen.mouseClicked(screen.width / 2.0, (screen.height - Math.min(236, screen.height - 20)) / 2 + 86, 0);
        if (elapsed == 514) screen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
        if (elapsed == 530 && !field(SpellPreviewScreen.class, "spellId").get(screen).toString().endsWith(":ray_of_frost")) {
            throw new IllegalStateException("Switch failed");
        }
        if (elapsed == 647) {
            if (!mode.equals("LOOP")) throw new IllegalStateException("Not looping at close");
            screen.keyPressed(GLFW.GLFW_KEY_R, 0, 0);
            screen.onClose();
        }
        if (elapsed == 714) screen.mouseClicked(32, field(SpellPreviewScreen.class, "statusTop").getInt(screen) + 5, 0);
        if (elapsed == 720) {
            if (!mode.equals("PAUSED")) throw new IllegalStateException("Status did not pause");
            screen.onClose();
        }
    }

    private static void perf(Minecraft minecraft) throws Exception {
        if (begin == 0) begin = tick;
        int elapsed = tick - begin;
        if (elapsed == 70 || elapsed == 590) System.gc();
        if (elapsed == 90 || elapsed == 241 || elapsed == 603) {
            timing(frames);
            timing(ticks);
        }
        if (elapsed == 151) measure(minecraft, "idle");
        if (elapsed == 152 || elapsed >= 330 && elapsed <= 498 && (elapsed-330)%42 == 0) {
            ClientPreviewController.request(ResourceLocation.parse("irons_spellbooks:fireball"), 5);
        }
        if (elapsed == 218) measure(minecraft, "playing");
        if (elapsed == 304) measure(minecraft, "finished");
        if (elapsed == 305 || elapsed >= 354 && elapsed <= 522 && (elapsed-354)%42 == 0) minecraft.setScreen(null);
        if (elapsed == 327) measure(minecraft, "closed");
        if (elapsed == 560) measure(minecraft, "cycles");
        if (elapsed == 665) measure(minecraft, "settled");
        if (elapsed < 677) return;
        int rounds = Integer.getInteger("issponder.dev.warmRounds", 0);
        if (rounds <= 0) {
            minecraft.stop();
            return;
        }
        int round = (elapsed - 677) / 180;
        int step = (elapsed - 677) % 180;
        if (step == 0) {
            timing(frames);
            timing(ticks);
            ClientPreviewController.request(ResourceLocation.parse("irons_spellbooks:fireball"), 5);
        }
        if (round == rounds) {
            if (step == 30) measure(minecraft, "beforeDisconnect");
            if (step == 33) {
                minecraft.level.disconnect();
                minecraft.disconnect();
                var cache = net.createmod.catnip.render.SuperByteBufferCache.getInstance();
                var buckets = (Map<?, ?>) field(cache.getClass(), "caches").get(cache);
                var sections = (com.google.common.cache.Cache<?, ?>) buckets.get(net.createmod.ponder.foundation.element.WorldSectionElementImpl.PONDER_WORLD_SECTION);
                log("DISCONNECTED active=" + PreviewProjection.isActive()
                        + " projected=" + ((Map<?, ?>) field(PreviewProjection.class, "ENTITIES").get(null)).size()
                        + " buffers=" + (sections == null ? -1 : sections.size())
                        + " sessions=" + ((Map<?, ?>) field(PreviewSessionManager.class, "SESSIONS").get(null)).size()
                        + " replays=" + ((Map<?, ?>) field(PreviewSessionManager.class, "REPLAYS").get(null)).size());
                minecraft.stop();
            }
            return;
        }
        if (step == 66) measure(minecraft, "playing" + round);
        if (step == 89) {
            timing(frames);
            timing(ticks);
        }
        if (step == 152) measure(minecraft, "finished" + round);
        if (step == 153) minecraft.setScreen(null);
        if (step == 175) measure(minecraft, "closed" + round);
    }

    private CompatPreviewSmoke() {
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("issponder.dev.smoke")) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        tick++;
        try {
            if (minecraft.level == null || minecraft.player == null) {
                if (!createdWorld && Boolean.getBoolean("issponder.dev.autoWorld")
                        && minecraft.screen instanceof TitleScreen && tick > 60) {
                    createdWorld = true;
                    if (Boolean.getBoolean("issponder.dev.checkHidden")) {
                        long window = minecraft.getWindow().getWindow();
                        float volume = minecraft.options.getSoundSourceVolume(net.minecraft.sounds.SoundSource.MASTER);
                        int visible = org.lwjgl.glfw.GLFW.glfwGetWindowAttrib(window, org.lwjgl.glfw.GLFW.GLFW_VISIBLE);
                        int focused = org.lwjgl.glfw.GLFW.glfwGetWindowAttrib(window, org.lwjgl.glfw.GLFW.GLFW_FOCUSED);
                        log("ISOLATION master=" + volume + " visible=" + visible + " focused=" + focused);
                        if (volume != 0 || visible != 0 || focused != 0) {
                            minecraft.stop();
                            return;
                        }
                    }
                    createWorld(minecraft);
                }
                return;
            }
            // Never send automated previews to an unrelated remote server.
            if (!minecraft.hasSingleplayerServer()) {
                return;
            }
            if (PERF && createdWorld) {
                perf(minecraft);
                return;
            }
            if (cases == null) {
                if (Boolean.getBoolean("issponder.dev.adapterProbe")) {
                    AdapterIsolationProbe.verify();
                    log("PASS adapter isolation");
                }
                cases = loadCases(minecraft);
                nextAt = tick + 60;
                log("BEGIN " + cases.size() + " cases; rendered smoke checks, NOT visual certification");
                writeReport(minecraft);
            }
            if (finished) {
                if (Boolean.getBoolean("issponder.dev.exit") && tick >= nextAt) {
                    minecraft.stop();
                }
                return;
            }
            if (current == null && tick >= nextAt) {
                if (index == cases.size()) {
                    finished = true;
                    nextAt = tick + 60;
                    log("FINISHED " + RESULTS.size() + " cases; screenshots need manual inspection");
                    writeReport(minecraft);
                    return;
                }
                current = cases.get(index++);
                peakEntities = 0;
                firstEffect = 0;
                HEALTH.clear();
                EFFECTS.clear();
                damage = 0;
                hits = 0;
                completedAt = 0;
                switches = 0;
                scene = null;
                adapter = "UNKNOWN";
                startedAt = tick;
                var spell = SpellRegistry.getSpell(current.spell());
                if (spell == SpellRegistry.none() || !spell.isEnabled()) {
                    complete(minecraft, "MISSING_OR_DISABLED_SPELL");
                    return;
                }
                ClientPreviewController.setStatus(Component.empty());
                ClientPreviewController.request(current.spell(), current.level());
                log("START " + current.spell() + " level=" + current.level());
                writeReport(minecraft);
            }
            if (current == null) {
                return;
            }
            if (Boolean.getBoolean("issponder.dev.playbackProbe")) {
                playback(minecraft, tick - startedAt);
                return;
            }
            if (minecraft.screen instanceof SpellPreviewScreen screen) {
                if (adapter.equals("UNKNOWN")) {
                    adapter = "CHECKING";
                    var server = minecraft.getSingleplayerServer();
                    var playerId = minecraft.player.getUUID();
                    Case requested = current;
                    server.execute(() -> {
                        try {
                            var sessions = (Map<?, ?>) field(PreviewSessionManager.class, "SESSIONS").get(null);
                            var session = sessions.get(playerId);
                            if (session != null && current == requested) {
                                var actual = field(session.getClass(), "adapter").get(session);
                                adapter = actual == field(SpellPreviewAdapters.class, "DEFAULT").get(null)
                                        ? "DEFAULT" : actual.getClass().getName();
                                log("ADAPTER " + requested.spell() + " " + adapter);
                            }
                        } catch (ReflectiveOperationException exception) {
                            throw new IllegalStateException(exception);
                        }
                    });
                }
                boolean checkLayout = index == 1 && Boolean.getBoolean("issponder.dev.uiProbe");
                peakEntities = Math.max(peakEntities, ((Map<?, ?>) field(PreviewProjection.class, "ENTITIES").get(null)).size());
                int elapsed = tick - startedAt;
                if (VISUAL) visual(minecraft, elapsed);
                if (DAMAGE || AUDIT || VISUAL) {
                    sample(minecraft, screen, elapsed);
                    if (DAMAGE && index == 1 && elapsed < 220) return;
                }
                if (checkLayout) {
                    if (elapsed == 13 || elapsed == 21) {
                        if (!screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_Q, 0, 0)
                                || field(SpellPreviewScreen.class, "detailsVisible").getBoolean(screen) != (elapsed == 21)) {
                            throw new IllegalStateException("Details panel did not toggle");
                        }
                    } else if (elapsed == 19 || elapsed == 25 || elapsed == 51) {
                        screenshot(minecraft, elapsed);
                    } else if (elapsed == 26 || elapsed == 29) {
                        int statusTop = field(SpellPreviewScreen.class, "statusTop").getInt(screen);
                        if (!screen.mouseClicked(32, statusTop + 5, 0)
                                || !field(SpellPreviewScreen.class, "playback").get(screen).toString().equals(elapsed == 29 ? "LOOP" : "PAUSED")) {
                            throw new IllegalStateException("Status did not toggle playback");
                        }
                    } else if (elapsed == 31) {
                        if (!screen.mouseClicked(36, 36, 0) || !screen.charTyped('f', 0)) {
                            throw new IllegalStateException("Spell search did not open");
                        }
                    } else if (elapsed == 41) {
                        screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE, 0, 0);
                    } else if (elapsed == 47 || elapsed == 53) {
                        screen.mouseScrolled(50, 100, 0, elapsed == 47 ? -12 : 12);
                        if (elapsed == 53) {
                            log("UI probe scale=" + minecraft.getWindow().getGuiScale()
                                    + " size=" + screen.width + "x" + screen.height);
                        }
                    }
                }
                if (!VISUAL && (elapsed == 10 || elapsed == 40 || elapsed == 58 || elapsed == 80 || elapsed == 120)) {
                    screenshot(minecraft, elapsed);
                }
                String status = statusKey();
                if (status.equals("gui.iss_ponder.cast_failed")) {
                    complete(minecraft, "CAST_FAILED");
                } else if (status.equals("gui.iss_ponder.restricted") && elapsed >= 10) {
                    complete(minecraft, "SKIPPED_BY_SAFETY_POLICY");
                } else if (status.equals("gui.iss_ponder.complete") && (AUDIT || elapsed >= 45)) {
                    if (completedAt == 0) completedAt = tick;
                    if (tick - completedAt >= (DAMAGE || AUDIT ? 15 : 0)) {
                        if (DAMAGE && (current.spell().getPath().equals("flaming_barrage") && hits < 2
                                || current.spell().getPath().equals("chain_lightning") && hits < 3)) {
                            throw new IllegalStateException("Expected multiple target health drops");
                        }
                        if (DAMAGE && index == 1 && (switches != 2 || hits < 1 || fireballDamage <= 0)) {
                            throw new IllegalStateException("Missing hit, replay or switch");
                        }
                        complete(minecraft, peakEntities >= 2 ? "RENDERED_COMPLETE" : "NO_PROJECTED_TARGETS");
                    }
                }
            }
            if (current != null && tick - startedAt > 500) {
                complete(minecraft, "TIMEOUT_OR_SCREEN_NOT_OPENED");
            }
        } catch (Exception | LinkageError exception) {
            ISSPonderMod.LOGGER.error("[ISS-COMPAT-TEST] Runner failed", exception);
            if (current != null) {
                complete(minecraft, "RUNNER_ERROR: " + exception);
            } else {
                finished = true;
            }
        }
    }

    private static void visual(Minecraft minecraft, int elapsed) throws Exception {
        if (firstEffect == 0 && statusKey().endsWith("follow_up")) firstEffect = elapsed;
        int since = elapsed - firstEffect;
        if (!(elapsed == 20 || elapsed == 37 || elapsed == 56 || elapsed == 76 || elapsed == 105 || elapsed == 130
                || firstEffect > 0 && (since == 3 || since == 10 || since == 17 || since == 28 || since == 35 || since == 48 || since == 64
                || since == 66 || since == 68 || since == 70 || since == 75 || since == 80 || since == 86 || since == 100 || since == 120 || since == 140 || since == 160
                || since == 190 || since == 210 || since == 216 || since == 225 || since == 245))) return;
        var level = (net.createmod.ponder.api.level.PonderLevel) field(PreviewProjection.class, "level").get(null);
        if (level == null) return;
        var particles = field(net.createmod.ponder.api.level.PonderLevel.class, "particles").get(level);
        var byType = (Map<?, ?>) field(particles.getClass(), "byType").get(particles);
        var types = new java.util.TreeMap<String, Integer>();
        for (var group : byType.values()) {
            for (var particle : (java.util.Collection<?>) group) types.merge(particle.getClass().getSimpleName(), 1, Integer::sum);
        }
        var visible = new java.util.TreeMap<String, Integer>();
        for (var actor : level.getEntityList()) {
            if (minecraft.getEntityRenderDispatcher().getRenderer(actor) != null) {
                visible.merge(BuiltInRegistries.ENTITY_TYPE.getKey(actor.getType()).toString(), 1, Integer::sum);
            }
        }
        var caster = (LivingEntity) field(PreviewProjection.class, "caster").get(null);
        String observation = "VISUAL " + current.spell() + " t=" + elapsed + " particles=" + types + " renderers=" + visible
                + " caster=" + (caster == null ? "missing" : caster.position()) + " damage=" + PreviewProjection.observedDamage()
                + " clientRide=" + (caster != null && caster.isPassenger() ? BuiltInRegistries.ENTITY_TYPE.getKey(caster.getVehicle().getType()) : "-");
        var server = minecraft.getSingleplayerServer();
        var owner = minecraft.player.getUUID();
        server.execute(() -> {
            try {
                var session = ((Map<?, ?>) field(PreviewSessionManager.class, "SESSIONS").get(null)).get(owner);
                if (session == null) {
                    log(observation + " released");
                    return;
                }
                var player = (LivingEntity) field(session.getClass(), "simulatedPlayer").get(session);
                var actors = new ArrayList<String>();
                for (var actor : server.getLevel(PreviewSessionManager.PREVIEW_LEVEL).getAllEntities()) {
                    if (actor == player || actor instanceof net.minecraft.world.entity.projectile.ThrownPotion) continue;
                    if (actors.size() >= 6 && !actor.getTags().contains(PreviewArena.TARGET_TAG)) continue;
                    actors.add(BuiltInRegistries.ENTITY_TYPE.getKey(actor.getType()) + "@" + actor.position().subtract(player.position())
                            + (actor instanceof LivingEntity living ? " hp=" + living.getHealth() + " using=" + living.isUsingItem() + " swinging=" + living.swinging + " effects=" + living.getActiveEffects() : ""));
                }
                log(observation + " ride=" + (player.isPassenger() ? BuiltInRegistries.ENTITY_TYPE.getKey(player.getVehicle().getType()) : "-")
                        + " actors=" + actors + " casts=" + field(session.getClass(), "completedCasts").get(session)
                        + " hp=" + player.getHealth() + " buffs=" + player.getActiveEffects());
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException(exception);
            }
        });
        screenshot(minecraft, elapsed);
    }

    private static void sample(Minecraft minecraft, SpellPreviewScreen screen, int elapsed) throws Exception {
        var entities = (Map<?, ?>) field(PreviewProjection.class, "ENTITIES").get(null);
        String spell = field(SpellPreviewScreen.class, "spellId").get(screen).toString();
        var targets = new ArrayList<String>();
        for (Object value : entities.values()) {
            if (value instanceof LivingEntity living && living.getTags().contains(PreviewArena.TARGET_TAG)) {
                targets.add(living.getStringUUID());
            } else if (value instanceof Entity entity && !(entity instanceof net.minecraft.world.entity.player.Player)) {
                EFFECTS.add(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
            }
        }
        if (targets.isEmpty()) return;
        targets.sort(String::compareTo);
        String signature = spell + targets;
        if (DAMAGE && !signature.equals(scene)) {
            if (scene != null) switches++;
            scene = signature;
            if (PreviewProjection.observedDamage() != 0 || targets.size() != (spell.endsWith(":chain_lightning") ? 3 : 1)) {
                throw new IllegalStateException("Wrong initial damage or target count " + signature);
            }
            HEALTH.clear();
            hits = 0;
            damage = 0;
            log("RESET " + elapsed + " " + signature + " damage=0");
        }
        float previousDamage = damage;
        for (Object value : entities.values()) {
            if (value instanceof LivingEntity living && targets.contains(living.getStringUUID())) {
                Float previous = HEALTH.put(living.getStringUUID(), living.getHealth());
                if (previous != null && previous > living.getHealth()) {
                    damage += previous - living.getHealth();
                    hits++;
                }
            }
        }
        if (DAMAGE) {
            if (Math.abs(damage - PreviewProjection.observedDamage()) > 0.01F) {
                throw new IllegalStateException("Damage mismatch: " + HEALTH + " / " + PreviewProjection.observedDamage());
            }
            if (elapsed == 10 || elapsed == 58 || previousDamage != damage || elapsed == 100 || elapsed == 194) {
                log("MEASURE " + elapsed + " " + spell + " " + HEALTH + " total=" + damage + " hits=" + hits);
                var server = minecraft.getSingleplayerServer();
                server.execute(() -> {
                    for (String uuid : targets) {
                        var level = server.getLevel(PreviewSessionManager.PREVIEW_LEVEL);
                        if (level.getEntity(java.util.UUID.fromString(uuid)) instanceof LivingEntity living) {
                            log("SERVER " + elapsed + " " + uuid + " hp=" + living.getHealth() + " max=" + living.getMaxHealth());
                        }
                    }
                });
            }
            if (index == 1) {
                if (elapsed == 58 && damage != 0) throw new IllegalStateException("Premature damage");
                if (elapsed == 88) {
                    fireballDamage = damage;
                    screen.keyPressed(GLFW.GLFW_KEY_R, 0, 0);
                }
                if (elapsed == 100 && (switches != 1 || damage != 0)) throw new IllegalStateException("Replay failed");
                if (elapsed == 170) {
                    if (damage <= 0) throw new IllegalStateException("Missing replay hit");
                    screen.mouseClicked(36, 36, 0);
                }
                if (elapsed == 182) for (char character : "冰霜射线".toCharArray()) screen.charTyped(character, 0);
                if (elapsed == 187) screen.mouseClicked(screen.width / 2.0, (screen.height - Math.min(236, screen.height - 20)) / 2 + 86, 0);
                if (elapsed == 194) screen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
                if (elapsed == 203 && (!spell.equals("irons_spellbooks:ray_of_frost") || damage != 0)) {
                    throw new IllegalStateException("Switch failed: " + signature);
                }
                if (elapsed == 58 || elapsed == 77 || elapsed == 82 || elapsed == 100 || elapsed == 180 || elapsed == 192
                        || elapsed == 203 || elapsed == 217 || elapsed == 230 || elapsed == 237) screenshot(minecraft, elapsed);
            }
        }
    }

    private static void createWorld(Minecraft minecraft) {
        // A fresh flat world, only in the isolated profile directory. No existing save or EULA is touched.
        String name = "iss-compat-" + System.currentTimeMillis();
        LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.NORMAL,
                true, new GameRules(), WorldDataConfiguration.DEFAULT);
        minecraft.createWorldOpenFlows().createFreshLevel(name, settings, new WorldOptions(0L, false, false),
                registry -> registry.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                        .value().createWorldDimensions(), minecraft.screen);
    }

    private static List<Case> loadCases(Minecraft minecraft) throws Exception {
        Path file = minecraft.gameDirectory.toPath().resolve("compat-cases.json");
        List<String> ids = JSON.fromJson(Files.readString(file), new TypeToken<List<String>>() {}.getType());
        var fixture = JSON.fromJson(Files.readString(minecraft.gameDirectory.toPath().resolve("compat-fixtures.json")),
                com.google.gson.JsonObject.class);
        fixtureIdentity = JSON.toJson(fixture);
        if (fixture.has("scope") && fixture.get("scope").getAsString().equals("all")) {
            // Discover inherited/helper-registered spells from the real registry, not just the static audit.
            List<String> namespaces = new ArrayList<>();
            for (var mod : fixture.getAsJsonArray("fixtures")) {
                namespaces.add(mod.getAsJsonObject().get("modId").getAsString());
            }
            var discovered = new java.util.TreeSet<String>();
            List<String> disabled = new ArrayList<>();
            for (var spell : SpellRegistry.REGISTRY) {
                if (spell != null && spell != SpellRegistry.none()
                        && namespaces.contains(spell.getSpellResource().getNamespace())) {
                    if (spell.isEnabled()) {
                        discovered.add(spell.getSpellResource().toString());
                    } else {
                        disabled.add(spell.getSpellResource().toString());
                    }
                }
            }
            List<String> unavailable = new ArrayList<>(ids);
            unavailable.removeAll(discovered);
            Files.writeString(minecraft.gameDirectory.toPath().resolve("compat-audit-unavailable.json"), JSON.toJson(unavailable));
            Files.writeString(minecraft.gameDirectory.toPath().resolve("compat-disabled-spells.json"), JSON.toJson(disabled));
            ids = new ArrayList<>(discovered);
        }
        if (AUDIT) {
            if (!createdWorld || !Boolean.getBoolean("issponder.dev.exit")) {
                throw new IllegalStateException("Default-path audit requires a disposable world and client auto-exit");
            }
            if (CONTROL && !"off".equals(fixture.get("mode").getAsString())) {
                throw new IllegalStateException("Audit needs off profile");
            }
            if (CONTROL) {
                var registrations = (Map<?, ?>) field(SpellPreviewAdapters.class, "ADAPTERS").get(null);
                var restricted = List.of("irons_spellbooks:pocket_dimension", "irons_spellbooks:portal", "irons_spellbooks:recall");
                registrations.keySet().removeIf(key -> !restricted.contains(key.toString()));
            }
            var registry = new java.util.TreeMap<String, Object>();
            for (var spell : SpellRegistry.REGISTRY) {
                if (spell == null || spell == SpellRegistry.none()) continue;
                var resource = spell.getSpellResource();
                registry.put(resource.toString(), Map.of("name", spell.getDisplayName(minecraft.player).getString(),
                        "enabled", spell.isEnabled(), "version", AdapterFailures.version(resource.getNamespace()),
                        "implementation", spell.getClass().getName(), "level", spell.getMaxLevel()));
            }
            Files.writeString(minecraft.gameDirectory.toPath().resolve("compat-registry.json"), JSON.toJson(registry));
            ids = new ArrayList<>(registry.keySet());
        }
        String selected = System.getProperty("issponder.dev.spells", "");
        if (!selected.isBlank()) {
            ids = Arrays.asList(selected.split(","));
        }
        if (DAMAGE && (AUDIT || Boolean.getBoolean("issponder.dev.uiProbe") || ids.isEmpty()
                || !ids.get(0).equals("irons_spellbooks:fireball") || !minecraft.getLanguageManager().getSelected().equals("zh_cn"))) {
            throw new IllegalStateException("Damage probe needs zh_cn, Fireball first, without other UI/effect probes");
        }
        Files.writeString(minecraft.gameDirectory.toPath().resolve("compat-runtime-cases.json"), JSON.toJson(ids));
        List<Case> result = new ArrayList<>();
        for (String id : ids) {
            ResourceLocation resource = ResourceLocation.parse(id.trim());
            var spell = SpellRegistry.getSpell(resource);
            for (String level : System.getProperty("issponder.dev.levels", "max").split(",")) {
                int requested = level.trim().equals("min") ? spell.getMinLevel()
                        : level.trim().equals("max") ? spell.getMaxLevel() : Integer.parseInt(level.trim());
                result.add(new Case(resource, Math.max(spell.getMinLevel(), Math.min(spell.getMaxLevel(), requested))));
            }
        }
        Path reportPath = minecraft.gameDirectory.toPath().resolve("compat-test-results.json");
        if (!AUDIT && !DAMAGE && Boolean.getBoolean("issponder.dev.resume") && Files.isRegularFile(reportPath)) {
            var previous = JSON.fromJson(Files.readString(reportPath), com.google.gson.JsonObject.class);
            if (previous.has("fixtureIdentity") && fixtureIdentity.equals(previous.get("fixtureIdentity").getAsString())) {
                List<Map<String, Object>> rows = JSON.fromJson(previous.get("results"),
                        new TypeToken<List<Map<String, Object>>>() {}.getType());
                for (var row : rows) {
                    if ("RENDERED_COMPLETE".equals(row.get("result"))) {
                        boolean matched = result.removeIf(test -> test.spell().toString().equals(row.get("spell"))
                                && test.level() == ((Number) row.get("level")).intValue());
                        if (matched) RESULTS.add(row);
                    }
                }
                log("RESUMED " + RESULTS.size() + " prior completed cases with identical fixtures; failures will rerun");
            }
        }
        return result;
    }

    private static void complete(Minecraft minecraft, String result) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("spell", current.spell().toString());
        row.put("level", current.level());
        row.put("result", result);
        row.put("ticks", tick - startedAt);
        row.put("peakProjectedEntities", peakEntities);
        row.put("status", statusKey());
        if (AUDIT || DAMAGE || VISUAL) {
            row.put("adapter", adapter);
            if (DAMAGE && index == 1 && switches == 2) row.put("finalSpell", "irons_spellbooks:ray_of_frost");
            row.put("observedDamage", PreviewProjection.observedDamage());
            row.put("drops", hits);
            row.put("effects", List.copyOf(EFFECTS));
            if (DAMAGE && index == 1) row.put("fireballBeforeReplay", fireballDamage);
        }
        row.put("visualReview", "PENDING: inspect screenshots; completion alone does not prove correct effect");
        RESULTS.add(row);
        if (minecraft.screen instanceof SpellPreviewScreen) {
            screenshot(minecraft, tick - startedAt);
            minecraft.setScreen(null);
        }
        log("RESULT " + JSON.toJson(row));
        writeReport(minecraft);
        current = null;
        nextAt = tick + (VISUAL ? 10 : 40);
    }

    private static void screenshot(Minecraft minecraft, int elapsed) {
        if (AUDIT) return;
        String name = String.format("compat-" + RUN_ID + "-%02d-%s-l%d-t%d.png", index,
                current.spell().toString().replace(':', '_'), current.level(), elapsed);
        Screenshot.grab(minecraft.gameDirectory, name, minecraft.getMainRenderTarget(), message -> log(message.getString()));
    }

    private static String statusKey() {
        var content = ClientPreviewController.getStatus().getContents();
        return content instanceof TranslatableContents translated ? translated.getKey() : content.toString();
    }

    private static void writeReport(Minecraft minecraft) {
        try {
            Map<String, Object> report = new LinkedHashMap<>();
            report.put("updatedAt", Instant.now().toString());
            report.put("finished", finished);
            report.put("runId", RUN_ID);
            report.put("defaultOnly", CONTROL);
            report.put("fixtureIdentity", fixtureIdentity);
            report.put("currentSpell", current == null ? null : current.spell().toString());
            report.put("scope", "Real integrated-server casting and real Ponder screen rendering; NOT dedicated-server or visual certification");
            report.put("results", RESULTS);
            Files.writeString(minecraft.gameDirectory.toPath().resolve("compat-test-results.json"), JSON.toJson(report));
        } catch (Exception exception) {
            ISSPonderMod.LOGGER.error("Could not write development smoke report", exception);
        }
    }

    private static Field field(Class<?> owner, String name) throws ReflectiveOperationException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static void log(String message) {
        ISSPonderMod.LOGGER.info("[ISS-COMPAT-TEST] {}", message);
    }

    private record Case(ResourceLocation spell, int level) {
    }
}
