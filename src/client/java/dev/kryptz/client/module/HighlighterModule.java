package dev.kryptz.client.module;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class HighlighterModule {
    private static final String TEAM_NAME = "kryptz_hl";
    private static final ChatFormatting[] COLORS = {
            ChatFormatting.AQUA,
            ChatFormatting.LIGHT_PURPLE,
            ChatFormatting.GOLD,
            ChatFormatting.GREEN,
            ChatFormatting.WHITE
    };

    private final Map<UUID, AbstractClientPlayer> trackedPlayers = new HashMap<>();
    private final Map<UUID, Boolean> originalGlow = new HashMap<>();
    private final Map<String, PlayerTeam> originalTeams = new HashMap<>();

    private boolean enabled;
    private int colorIndex;
    private Scoreboard activeScoreboard;
    private PlayerTeam highlightTeam;

    public boolean isEnabled() {
        return enabled;
    }

    public int getColorIndex() {
        return colorIndex;
    }

    public ChatFormatting getColor() {
        return COLORS[colorIndex];
    }

    public void cycleColor() {
        colorIndex = (colorIndex + 1) % COLORS.length;
        if (highlightTeam != null) {
            highlightTeam.setColor(getColor());
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (!enabled) {
            restore();
        }
    }

    public void tick(Minecraft client) {
        if (!enabled || client.level == null || client.player == null) return;

        ClientLevel level = client.level;
        Scoreboard scoreboard = level.getScoreboard();
        if (activeScoreboard != null && activeScoreboard != scoreboard) {
            restore();
        }
        activeScoreboard = scoreboard;

        if (highlightTeam == null) {
            highlightTeam = scoreboard.getPlayerTeam(TEAM_NAME);
            if (highlightTeam == null) {
                highlightTeam = scoreboard.addPlayerTeam(TEAM_NAME);
            }
            highlightTeam.setColor(getColor());
        }

        for (AbstractClientPlayer player : level.players()) {
            if (player == client.player) continue;

            UUID id = player.getUUID();
            String name = player.getScoreboardName();
            if (!originalGlow.containsKey(id)) {
                trackedPlayers.put(id, player);
                originalGlow.put(id, player.isCurrentlyGlowing());
                originalTeams.put(name, scoreboard.getPlayersTeam(name));
            }

            player.setGlowingTag(true);
            PlayerTeam currentTeam = scoreboard.getPlayersTeam(name);
            if (currentTeam != highlightTeam) {
                if (currentTeam != null) scoreboard.removePlayerFromTeam(name);
                scoreboard.addPlayerToTeam(name, highlightTeam);
            }
        }
    }

    private void restore() {
        if (activeScoreboard != null) {
            for (Map.Entry<String, PlayerTeam> entry : originalTeams.entrySet()) {
                String name = entry.getKey();
                scoreboardClear(name);
                PlayerTeam previous = entry.getValue();
                if (previous != null) activeScoreboard.addPlayerToTeam(name, previous);
            }
            if (highlightTeam != null && TEAM_NAME.equals(highlightTeam.getName())) {
                activeScoreboard.removePlayerTeam(highlightTeam);
            }
        }

        for (Map.Entry<UUID, AbstractClientPlayer> entry : trackedPlayers.entrySet()) {
            AbstractClientPlayer player = entry.getValue();
            player.setGlowingTag(originalGlow.getOrDefault(entry.getKey(), false));
        }

        trackedPlayers.clear();
        originalGlow.clear();
        originalTeams.clear();
        activeScoreboard = null;
        highlightTeam = null;
    }

    private void scoreboardClear(String name) {
        if (activeScoreboard.getPlayersTeam(name) != null) {
            activeScoreboard.removePlayerFromTeam(name);
        }
    }
}
