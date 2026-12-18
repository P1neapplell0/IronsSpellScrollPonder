package com.p1nero.iss_ponder.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.p1nero.iss_ponder.network.ModNetwork;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.util.TooltipsUtils;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.gui.element.BoxElement;
import net.createmod.ponder.enums.PonderGuiTextures;
import net.createmod.ponder.foundation.ui.PonderButton;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SpellPreviewScreen extends Screen {
    private static final long OPEN_DURATION_MS = 320;
    private static final long CLOSE_DURATION_MS = 180;
    private static final int LOOP_RESTART_DELAY_TICKS = 20;
    private static final int TEXT = UIRenderHelper.COLOR_TEXT.getFirst().getRGB();
    private static final int MUTED = UIRenderHelper.COLOR_TEXT_DARKER.getFirst().getRGB();
    private static final int ACCENT = UIRenderHelper.COLOR_TEXT_ACCENT.getFirst().getRGB();
    private static final int LEFT = 21;
    private static final int ICON_TOP = 21;
    private static final int ICON_SIZE = 30;
    private static final Component PONDERING = Component.translatable("ponder.ui.pondering");

    private enum Playback { ONCE, LOOP, PAUSED, STOPPED }

    private PonderButton close;
    private PonderButton playbackButton;
    private final ArrayDeque<Runnable> inFlight = new ArrayDeque<>();
    private List<FormattedCharSequence> titleLines;
    private List<FormattedCharSequence> metadata;
    private List<FormattedCharSequence> description;
    private int streakLength;
    private int statusTop;
    private int statusBottom;
    private boolean detailsVisible = true;
    private List<StatEntry> stats;
    private int statsAge;

    private ResourceLocation spellId;
    private int spellLevel;
    private boolean simulationAllowed;
    private AbstractSpell spell;
    private final long openedAt = Util.getMillis();
    private final SpellSelectionMenu spellMenu;

    private long closingAt = -1;
    private double panelScroll;
    private int panelContentHeight;
    private int panelViewportHeight;
    private int loopRestartTicks = -1;
    private Playback playback = Playback.ONCE;
    private boolean awaitingReplay;
    private long replayRequestedAt;
    private boolean previewComplete;
    private boolean ending;

    public SpellPreviewScreen(ResourceLocation spellId, int spellLevel, boolean simulationAllowed) {
        super(Component.translatable("gui.iss_ponder.title"));
        this.spellId = spellId;
        this.spellLevel = spellLevel;
        this.simulationAllowed = simulationAllowed;
        this.spell = SpellRegistry.getSpell(spellId);
        this.spellMenu = new SpellSelectionMenu(this::requestSpellSwitch);
    }

    @Override
    protected void init() {
        close = new PonderButton(detailsVisible ? width / 2 - 10 : 31, height - 51);
        close.showing(PonderGuiTextures.ICON_PONDER_CLOSE);
        close.withShortcut(minecraft.options.keyInventory);
        close.withCallback(this::onClose);
        close.enableFade(0, 5).fade(1);
        playbackButton = new PonderButton(close.getX() + 26, close.getY());
        playbackButton.withCallback(this::togglePlayback);
        playbackButton.enableFade(0, 5).fade(1);
        titleLines = null;
        stats = null;
    }

    private void selectNeighbor(int direction) {
        if (minecraft.player != null) spellMenu.selectNeighbor(minecraft.player, spellId, direction);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float progress = transitionProgress();
        renderMenuBackground(graphics);
        renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fillGradient(0, 0, width, height, 0x42000000, 0x18000000);
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        int sceneLeft = detailsVisible ? infoRight() + 10 : 0;
        graphics.enableScissor(sceneLeft, 0, width, height);
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(sceneLeft, 0, 0);
            PreviewProjection.render(graphics, width - sceneLeft, height, partialTick);
        } catch (RuntimeException | LinkageError failure) {
            abortPreview(failure);
            return;
        } finally {
            graphics.pose().popPose();
            graphics.disableScissor();
        }
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        RenderSystem.disableDepthTest();
        try {
            if (spellMenu.isVisible()) {
                spellMenu.render(graphics, font, width, height, mouseX, mouseY);
                return;
            }
            boolean iconHovered = overIcon(mouseX, mouseY);
            if (detailsVisible && spell != null && minecraft.player != null) {
                int contentTop = renderTitle(graphics, iconHovered, progress);
                renderInformation(graphics, contentTop, progress, overStatus(mouseX, mouseY));
            }
            close.render(graphics, mouseX, mouseY, partialTick);
            if (simulationAllowed) renderPlayback(graphics, mouseX, mouseY, partialTick);
            renderHint(graphics, mouseX, mouseY, iconHovered);
        } finally {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.enableDepthTest();
        }
    }

    private int infoRight() {
        return Math.min(width / 2 - 30, Mth.clamp(Math.round(width * 0.35F), 176, 239));
    }

    private boolean overIcon(double mouseX, double mouseY) {
        return detailsVisible && contains(mouseX, mouseY, LEFT - 4, ICON_TOP - 4, ICON_SIZE + 8, ICON_SIZE + 8);
    }

    private boolean overStatus(double mouseX, double mouseY) {
        return detailsVisible && simulationAllowed && contains(mouseX, mouseY, LEFT, statusTop,
                infoRight() - LEFT, statusBottom - statusTop);
    }

    private int renderTitle(GuiGraphics graphics, boolean hovered, float opacity) {
        int textLeft = LEFT + ICON_SIZE + 8;
        if (titleLines == null) {
            Component name = spell.getDisplayName(minecraft.player);
            int limit = Math.min(180, infoRight() - textLeft);
            titleLines = font.split(name, limit);
            description = font.split(Component.translatable(spell.getComponentId() + ".guide"), infoRight() - LEFT);
            streakLength = 70 + Math.min(limit, Math.max(font.width(name), font.width(PONDERING)));
            metadata = font.split(Component.empty().append(spell.getSchoolType().getDisplayName()).append("   ")
                    .append(Component.translatable("gui.iss_ponder.level")).append(" " + spellLevel + "   ")
                    .append(spell.getRarity(spellLevel).getDisplayName()), infoRight() - LEFT);
        }
        int titleHeight = 26 + Math.max(1, titleLines.size()) * font.lineHeight;
        UIRenderHelper.streak(graphics, 0, textLeft - 4, 19 + titleHeight / 2, titleHeight, (int) (streakLength * opacity));
        UIRenderHelper.streak(graphics, 180, textLeft - 4, 19 + titleHeight / 2, titleHeight, (int) (30 * opacity));
        new BoxElement().withBackground(PonderUI.BACKGROUND_FLAT)
                .gradientBorder(hovered ? PonderButton.COLOR_HOVER : PonderUI.COLOR_IDLE)
                .at(LEFT, ICON_TOP).withBounds(ICON_SIZE, ICON_SIZE).withAlpha(opacity).render(graphics);
        RenderSystem.enableBlend();
        graphics.blit(spell.getSpellIconResource(), LEFT + 2, ICON_TOP + 2, 26, 26, 0, 0, 16, 16, 16, 16);
        boolean showCaption = font.width(PONDERING) <= infoRight() - textLeft;
        if (showCaption) {
            graphics.drawString(font, PONDERING, textLeft, 25, withOpacity(MUTED, opacity), false);
        }
        int top = showCaption ? 39 : 32;
        for (FormattedCharSequence line : titleLines) {
            graphics.drawString(font, line, textLeft, top, withOpacity(TEXT, opacity), false);
            top += font.lineHeight;
        }
        top += 14;
        for (FormattedCharSequence line : metadata) {
            graphics.drawString(font, line, LEFT, top, withOpacity(TEXT, opacity));
            top += 11;
        }
        return top + 4;
    }

    private void renderInformation(GuiGraphics graphics, int top, float opacity, boolean hover) {
        int right = infoRight();
        int available = right - LEFT;
        MutableComponent status = playback == Playback.PAUSED
                ? Component.translatable("gui.iss_ponder.paused") : ClientPreviewController.getStatus().copy();
        float progress = PreviewProjection.castProgress();
        if (progress >= 0 && !previewComplete) status.append("  " + Math.round(progress * 100) + "%");
        statusTop = top - 3;
        for (FormattedCharSequence line : font.split(status, available)) {
            graphics.drawString(font, line, LEFT, top, withOpacity(hover ? TEXT : ACCENT, opacity));
            top += 11;
        }
        statusBottom = top;
        top += 7;
        int bottom = Math.max(top + 1, height - 21);
        panelViewportHeight = Math.max(1, bottom - top);
        if (stats == null || !previewComplete && playing() && statsAge >= 4) {
            stats = buildStats(minecraft.player);
            statsAge = 0;
        }
        int row = top - (int) panelScroll;
        graphics.enableScissor(LEFT, top, right + 1, bottom);
        try {
            for (FormattedCharSequence line : description) {
                graphics.drawString(font, line, LEFT, row, withOpacity(TEXT, opacity));
                row += 11;
            }
            row += 8;
            for (StatEntry stat : stats) {
                int valueLeft = LEFT + font.width(stat.label()) + 7;
                graphics.drawString(font, stat.label(), LEFT, row, withOpacity(MUTED, opacity));
                if (valueLeft + font.width(stat.value()) <= right) {
                    graphics.drawString(font, stat.value(), valueLeft, row, withOpacity(stat.color(), opacity));
                    row += 12;
                } else {
                    row += 11;
                    for (FormattedCharSequence line : font.split(stat.value(), available - 6)) {
                        graphics.drawString(font, line, LEFT + 6, row, withOpacity(stat.color(), opacity));
                        row += 11;
                    }
                }
            }
        } finally {
            graphics.disableScissor();
        }
        panelContentHeight = row + (int) panelScroll - top;
        clampPanelScroll();
        if (maxPanelScroll() > 0) {
            RenderSystem.enableBlend();
            PonderGuiTextures.ICON_SCROLL.render(graphics, LEFT, bottom + 1);
        }
    }

    private boolean playing() {
        return playback == Playback.ONCE || playback == Playback.LOOP;
    }

    private void renderPlayback(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        playbackButton.render(graphics, mouseX, mouseY, partialTick);
        int left = playbackButton.getX() + 6;
        int top = playbackButton.getY() + 5;
        int tint = playbackButton.isHoveredOrFocused() ? 0xFFFFFFFF : TEXT;
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 430);
        if (playing()) {
            graphics.fill(left, top, left + 3, top + 10, tint);
            graphics.fill(left + 5, top, left + 8, top + 10, tint);
        } else {
            for (int column = 0; column < 8; column++) {
                int inset = (column + 1) / 2;
                graphics.fill(left + column, top + inset, left + column + 1, top + 10 - inset, tint);
            }
        }
        graphics.pose().popPose();
    }

    private void renderHint(GuiGraphics graphics, int mouseX, int mouseY, boolean iconHovered) {
        Component hint;
        if (close.isHoveredOrFocused()) {
            hint = Component.translatable("ponder.ui.close");
        } else if (simulationAllowed && (playbackButton.isHoveredOrFocused() || overStatus(mouseX, mouseY))) {
            hint = Component.translatable(playing() ? "gui.iss_ponder.pause" : "gui.iss_ponder.play_loop")
                    .append(" [P]    ").append(Component.translatable("ponder.ui.replay")).append(" [R]");
        } else if (iconHovered) {
            hint = Component.translatable("gui.iss_ponder.spell_browser").append("    ←  →");
        } else if (!detailsVisible || (mouseX >= LEFT && mouseX <= infoRight() && mouseY <= 55)) {
            hint = Component.translatable("gui.iss_ponder.details").append(" [")
                    .append(minecraft.options.keyDrop.getTranslatedKeyMessage()).append("]");
        } else if (mouseX > infoRight() && mouseY > 0) {
            hint = Component.translatable("gui.iss_ponder.rotate_hint");
        } else {
            return;
        }
        graphics.drawCenteredString(font, hint, width / 2, height - 16, MUTED);
    }


    private List<StatEntry> buildStats(LocalPlayer player) {
        List<StatEntry> stats = new ArrayList<>();

        Component castType = spell.getCastType() == CastType.INSTANT
                ? Component.translatable("ui.irons_spellbooks.cast_instant")
                : TooltipsUtils.getCastTimeComponent(spell.getCastType(),
                Utils.timeFromTicks(spell.getEffectiveCastTime(spellLevel, player), 2));
        stats.add(stat("gui.iss_ponder.cast_type", castType));
        stats.add(stat("gui.iss_ponder.mana", Component.literal(Integer.toString(spell.getManaCost(spellLevel)))));
        stats.add(stat("gui.iss_ponder.cooldown", Component.literal(
                Utils.timeFromTicks(MagicManager.getEffectiveSpellCooldown(spell, player,
                        io.redspace.ironsspellbooks.api.spells.CastSource.SCROLL), 2))));
        stats.add(stat("gui.iss_ponder.spell_power", Component.literal(format(spell.getSpellPower(spellLevel, player)))));
        stats.add(stat("gui.iss_ponder.power_multiplier", Component.literal(
                format(spell.getEntityPowerMultiplier(player)) + "x")));
        stats.add(stat("gui.iss_ponder.observed_damage", Component.literal(format(PreviewProjection.observedDamage()))));

        try {
            for (MutableComponent uniqueLine : spell.getUniqueInfo(spellLevel, player)) {
                stats.add(new StatEntry(Component.literal("+"), uniqueLine, ACCENT));
            }
        } catch (RuntimeException ignored) {
            // Some add-on spells assume a server entity while producing unique tooltip data.
        }
        return stats;
    }

    private StatEntry stat(String key, Component value) {
        return new StatEntry(Component.translatable(key), value, TEXT);
    }

    private String format(float value) {
        return Mth.equal(value, Math.round(value))
                ? Integer.toString(Math.round(value))
                : String.format(Locale.ROOT, "%.2f", value);
    }

    private float transitionProgress() {
        float opening = Mth.clamp((Util.getMillis() - openedAt) / (float) OPEN_DURATION_MS, 0.0F, 1.0F);
        float progress = smoothStep(opening);
        if (closingAt >= 0) {
            float closing = Mth.clamp((Util.getMillis() - closingAt) / (float) CLOSE_DURATION_MS, 0.0F, 1.0F);
            progress *= 1.0F - smoothStep(closing);
        }
        return progress;
    }

    private static float smoothStep(float value) {
        return value * value * (3.0F - 2.0F * value);
    }

    private int maxPanelScroll() {
        return Math.max(0, panelContentHeight - Math.max(1, panelViewportHeight));
    }

    private void clampPanelScroll() {
        panelScroll = Mth.clamp(panelScroll, 0.0, maxPanelScroll());
    }

    private static boolean contains(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private static int withOpacity(int color, float opacity) {
        int alpha = Math.round(((color >>> 24) & 0xFF) * Mth.clamp(opacity, 0.0F, 1.0F));
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        try {
            PreviewProjection.tick();
        } catch (RuntimeException | LinkageError failure) {
            abortPreview(failure);
            return;
        }
        spellMenu.tick();
        statsAge++;
        close.tick();
        playbackButton.tick();
        if (awaitingReplay && Util.getMillis() - replayRequestedAt > 5_000) {
            finishClose();
            return;
        }
        tickPlaybackLoop();
        if (closingAt >= 0 && Util.getMillis() - closingAt >= CLOSE_DURATION_MS) {
            finishClose();
            return;
        }
        if (closingAt >= 0 || spellMenu.isVisible()) {
            return;
        }

        long window = Minecraft.getInstance().getWindow().getWindow();
        if (isDown(window, GLFW.GLFW_KEY_W)) {
            ClientPreviewController.panCamera(0.18, 0.0, 0.0);
        }
        if (isDown(window, GLFW.GLFW_KEY_S)) {
            ClientPreviewController.panCamera(-0.18, 0.0, 0.0);
        }
        if (isDown(window, GLFW.GLFW_KEY_A)) {
            ClientPreviewController.panCamera(0.0, -0.18, 0.0);
        }
        if (isDown(window, GLFW.GLFW_KEY_D)) {
            ClientPreviewController.panCamera(0.0, 0.18, 0.0);
        }
        if (isDown(window, GLFW.GLFW_KEY_SPACE)) {
            ClientPreviewController.panCamera(0.0, 0.0, 0.14);
        }
        if (isDown(window, GLFW.GLFW_KEY_LEFT_SHIFT) || isDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT)) {
            ClientPreviewController.panCamera(0.0, 0.0, -0.14);
        }
    }

    private void tickPlaybackLoop() {
        if (loopRestartTicks < 0) {
            return;
        }
        if (playback != Playback.LOOP || !simulationAllowed || closingAt >= 0) {
            loopRestartTicks = -1;
            return;
        }
        if (spellMenu.isVisible()) {
            return;
        }
        if (loopRestartTicks > 0) {
            loopRestartTicks--;
            return;
        }
        requestReplay();
    }

    private static boolean isDown(long window, int key) {
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (spellMenu.isVisible()) {
            return spellMenu.mouseClicked(mouseX, mouseY, button, width, height);
        }
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT || closingAt >= 0) return false;
        if (overIcon(mouseX, mouseY)) {
            spellMenu.open(spellId);
            return true;
        }
        if (overStatus(mouseX, mouseY)) {
            togglePlayback();
            return true;
        }
        if (simulationAllowed && playbackButton.mouseClicked(mouseX, mouseY, button)) return true;
        if (close.mouseClicked(mouseX, mouseY, button)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (spellMenu.isVisible()) {
            return true;
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && closingAt < 0 && (!detailsVisible || mouseX > infoRight())) {
            ClientPreviewController.moveCamera((float) dragX * 0.35F, (float) dragY * 0.25F);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (spellMenu.isVisible()) {
            return spellMenu.mouseScrolled(scrollY);
        }
        if (detailsVisible && mouseX <= infoRight()) {
            panelScroll -= scrollY * 18.0;
            clampPanelScroll();
            return true;
        }
        ClientPreviewController.zoomCamera(scrollY);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (spellMenu.isVisible()) {
            return spellMenu.keyPressed(keyCode, modifiers);
        }
        if (closingAt >= 0) return true;
        if (minecraft.options.keyDrop.matches(keyCode, scanCode)) {
            detailsVisible = !detailsVisible;
            close.setX(detailsVisible ? width / 2 - 10 : 31);
            playbackButton.setX(close.getX() + 26);
            stats = null;
            return true;
        }
        if (close.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        switch (keyCode) {
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> {
                selectNeighbor(keyCode == GLFW.GLFW_KEY_LEFT ? -1 : 1);
                return true;
            }
            case GLFW.GLFW_KEY_R, GLFW.GLFW_KEY_DOWN -> {
                if (simulationAllowed) requestReplay();
                return true;
            }
            case GLFW.GLFW_KEY_P -> {
                if (simulationAllowed) togglePlayback();
                return true;
            }
            case GLFW.GLFW_KEY_ESCAPE -> {
                onClose();
                return true;
            }
            case GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_S, GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_D,
                    GLFW.GLFW_KEY_SPACE, GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT -> {
                return true;
            }
            default -> {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
        }
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (spellMenu.isVisible()) {
            return spellMenu.charTyped(codePoint);
        }
        return super.charTyped(codePoint, modifiers);
    }

    public void applySpell(ResourceLocation newSpellId, int newSpellLevel, boolean newSimulationAllowed) {
        spellId = newSpellId;
        spellLevel = newSpellLevel;
        simulationAllowed = newSimulationAllowed;
        spell = SpellRegistry.getSpell(newSpellId);
        panelScroll = 0;
        titleLines = null;
        stats = null;
        stopPlayback();
        playback = simulationAllowed ? Playback.ONCE : Playback.STOPPED;
        previewComplete = false;
        spellMenu.closeImmediately();
    }

    void stopPlayback() {
        playback = Playback.STOPPED;
        awaitingReplay = false;
        loopRestartTicks = -1;
        inFlight.clear();
        stats = null;
    }

    void receive(Runnable update) {
        if (ending || closingAt >= 0 || awaitingReplay || previewComplete) return;
        if (playback != Playback.PAUSED) {
            update.run();
        } else if (inFlight.size() < 256) {
            inFlight.addLast(update);
        } else {
            finishClose();
        }
    }

    public void onPreviewComplete() {
        previewComplete = true;
        stats = null;
        if (playback == Playback.LOOP && simulationAllowed && closingAt < 0) {
            loopRestartTicks = LOOP_RESTART_DELAY_TICKS;
        } else {
            stopPlayback();
        }
    }

    void onReplayStarted(double originX, double originY, double originZ) {
        if (!awaitingReplay || ending || closingAt >= 0) return;
        awaitingReplay = false;
        if (playback == Playback.PAUSED) ModNetwork.sendToServer(new ModNetwork.PausePreview(true));
        receive(() -> {
            try {
                PreviewProjection.resetForReplay(originX, originY, originZ);
                stats = null;
            } catch (RuntimeException | LinkageError failure) {
                abortPreview(failure);
            }
        });
    }

    private void togglePlayback() {
        if (!simulationAllowed || closingAt >= 0 || ending || ClientPreviewController.isPending()) return;
        if (playing()) {
            loopRestartTicks = -1;
            if (previewComplete) {
                stopPlayback();
                return;
            }
            playback = Playback.PAUSED;
            PreviewProjection.setPaused(true);
            if (!awaitingReplay) ModNetwork.sendToServer(new ModNetwork.PausePreview(true));
        } else if (playback == Playback.PAUSED) {
            playback = Playback.LOOP;
            if (awaitingReplay) return;
            ModNetwork.sendToServer(new ModNetwork.PausePreview(false));
            PreviewProjection.setPaused(false);
            while (!inFlight.isEmpty()) inFlight.removeFirst().run();
        } else {
            playback = Playback.LOOP;
            requestReplay();
        }
    }

    private void requestReplay() {
        if (awaitingReplay || ending || closingAt >= 0 || ClientPreviewController.isPending()) return;
        if (playback != Playback.LOOP) playback = Playback.ONCE;
        inFlight.clear();
        awaitingReplay = true;
        replayRequestedAt = Util.getMillis();
        previewComplete = false;
        loopRestartTicks = -1;
        PreviewProjection.setPaused(true);
        ModNetwork.sendToServer(new ModNetwork.ReplayPreview());
    }

    private void requestSpellSwitch(ResourceLocation newSpellId) {
        if (ending || closingAt >= 0 || ClientPreviewController.isPending()) return;
        stopPlayback();
        PreviewProjection.setPaused(true);
        ClientPreviewController.switchSpell(newSpellId, spellLevel);
    }

    @Override
    public void onClose() {
        if (closingAt < 0) {
            closingAt = Util.getMillis();
            stopPlayback();
            ClientPreviewController.cancelPending();
        }
    }

    private void abortPreview(Throwable failure) {
        var cause = com.p1nero.iss_ponder.api.AdapterFailures.cause(failure);
        com.p1nero.iss_ponder.ISSPonderMod.LOGGER.warn("Stopped client preview {} ({}): {}", spellId,
                com.p1nero.iss_ponder.api.AdapterFailures.version(spellId.getNamespace()), cause.toString());
        finishClose();
    }

    void serverEnded() {
        ending = true;
        minecraft.setScreen(null);
    }

    private void finishClose() {
        if (!ending) {
            ending = true;
            if (minecraft.getConnection() != null) ModNetwork.sendToServer(new ModNetwork.EndPreview());
        }
        super.onClose();
    }

    @Override
    public void removed() {
        stopPlayback();
        if (!ending) {
            ending = true;
            if (minecraft.getConnection() != null) ModNetwork.sendToServer(new ModNetwork.EndPreview());
        }
        ClientPreviewController.restoreCamera();
        super.removed();
    }

    private record StatEntry(Component label, Component value, int color) {
    }
}
